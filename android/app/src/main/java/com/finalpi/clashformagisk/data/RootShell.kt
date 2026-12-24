package com.finalpi.clashformagisk.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.util.UUID

/**
 * High-performance Root shell executor:
 * - [exec] reuses a persistent interactive `su` session serialized via [Mutex], running each
 *   command inside a subshell `( eval ... )` so `exit`/`trap` never terminate the master shell
 *   while avoiding ~60-100ms KernelSU/Magisk `su` fork overhead per call.
 * - [execIsolated] & [execStream] spawn a dedicated `su -c` process so long-running downloads
 *   or restarts never block fast UI root reads on the persistent session.
 */
object RootShell {

    private class PersistentSession(
        val process: Process,
        val writer: BufferedWriter,
        val reader: BufferedReader
    ) {
        val isAlive: Boolean
            get() = runCatching { process.isAlive }.getOrDefault(false)

        fun closeQuietly() {
            runCatching {
                writer.write("exit\n")
                writer.flush()
            }
            runCatching { writer.close() }
            runCatching { reader.close() }
            runCatching { process.destroy() }
        }
    }

    private val sessionMutex = Mutex()
    @Volatile
    private var session: PersistentSession? = null

    suspend fun hasRoot(): Boolean {
        val result = exec("id -u")
        return result.isSuccess && result.stdout.trim() == "0"
    }

    /**
     * Executes a fast root command over the persistent `su` session with exact stdout/stderr
     * separation and automatic one-shot recovery if the session died.
     */
    suspend fun exec(
        command: String,
        fallbackError: String = "Unable to execute Root command"
    ): ShellResult = withContext(Dispatchers.IO) {
        sessionMutex.withLock {
            runInPersistentSessionLocked(command) ?: run {
                closeSessionLocked()
                // Retry once with a fresh persistent session before falling back to one-shot
                runInPersistentSessionLocked(command) ?: execOneShotBlocking(command, fallbackError)
            }
        }
    }

    /**
     * Executes a potentially slow command (e.g. curl download, service restart) in an isolated
     * `su -c` process so it never blocks fast UI reads waiting on [sessionMutex].
     */
    suspend fun execIsolated(
        command: String,
        fallbackError: String = "Unable to execute Root command"
    ): ShellResult = withContext(Dispatchers.IO) {
        execOneShotBlocking(command, fallbackError)
    }

    suspend fun closeSession() = withContext(Dispatchers.IO) {
        sessionMutex.withLock {
            closeSessionLocked()
        }
    }

    fun closeSessionAsync() {
        val current = session
        session = null
        if (current != null) {
            Thread { current.closeQuietly() }.start()
        }
    }

    private fun ensureSessionLocked(): PersistentSession? {
        val existing = session
        if (existing != null && existing.isAlive) return existing
        closeSessionLocked()
        return try {
            val proc = ProcessBuilder("su")
                .redirectErrorStream(true)
                .start()
            val writer = BufferedWriter(OutputStreamWriter(proc.outputStream, StandardCharsets.UTF_8))
            val reader = BufferedReader(InputStreamReader(proc.inputStream, StandardCharsets.UTF_8))
            // Define compact base64 decoder helper & verify shell readiness
            val initId = UUID.randomUUID().toString().replace("-", "").take(10)
            val initSentinel = "__CFM_INIT_${initId}__"
            writer.write(
                "__cfm_b64() { if command -v busybox >/dev/null 2>&1; then busybox base64 -d; else base64 -d; fi; }\n" +
                    "printf '%s\\n' '$initSentinel'\n"
            )
            writer.flush()
            var ready = false
            while (true) {
                val line = reader.readLine() ?: break
                if (line.endsWith(initSentinel)) {
                    ready = true
                    break
                }
            }
            if (!ready || !proc.isAlive) {
                runCatching { proc.destroy() }
                null
            } else {
                PersistentSession(proc, writer, reader).also { session = it }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun closeSessionLocked() {
        session?.closeQuietly()
        session = null
    }

    private fun runInPersistentSessionLocked(command: String): ShellResult? {
        val s = ensureSessionLocked() ?: return null
        val token = UUID.randomUUID().toString().replace("-", "").take(12)
        val stderrMarker = "__CFM_ERR_${token}__"
        val endPrefix = "__CFM_END_${token}_"
        val cmdB64 = encodeBase64(command)

        val script = buildString {
            append("__cfm_ef=\"/data/local/tmp/.cfm_e_").append(token).append("\"\n")
            append("__cfm_c=\"\$(printf '%s' '").append(cmdB64).append("' | __cfm_b64)\"\n")
            append("( eval \"\$__cfm_c\" ) 2>\"\$__cfm_ef\"\n")
            append("__cfm_rc=\$?\n")
            append("printf '%s\\n' '").append(stderrMarker).append("'\n")
            append("cat \"\$__cfm_ef\" 2>/dev/null\n")
            append("rm -f \"\$__cfm_ef\"\n")
            append("printf '%s%d__\\n' '").append(endPrefix).append("' \"\$__cfm_rc\"\n")
        }

        return try {
            s.writer.write(script)
            s.writer.flush()

            val stdoutBuilder = StringBuilder()
            val stderrBuilder = StringBuilder()
            var readingStderr = false
            var exitCode: Int? = null

            while (true) {
                val line = s.reader.readLine() ?: return null
                if (!readingStderr) {
                    if (line.endsWith(stderrMarker)) {
                        val prefix = line.removeSuffix(stderrMarker)
                        if (prefix.isNotEmpty()) {
                            if (stdoutBuilder.isNotEmpty()) stdoutBuilder.append('\n')
                            stdoutBuilder.append(prefix)
                        }
                        readingStderr = true
                    } else {
                        if (stdoutBuilder.isNotEmpty()) stdoutBuilder.append('\n')
                        stdoutBuilder.append(line)
                    }
                } else {
                    val markerIdx = line.lastIndexOf(endPrefix)
                    if (markerIdx >= 0 && line.endsWith("__")) {
                        val prefix = line.substring(0, markerIdx)
                        if (prefix.isNotEmpty()) {
                            if (stderrBuilder.isNotEmpty()) stderrBuilder.append('\n')
                            stderrBuilder.append(prefix)
                        }
                        val rcPart = line.substring(markerIdx + endPrefix.length, line.length - 2)
                        exitCode = rcPart.toIntOrNull() ?: -1
                        break
                    } else {
                        if (stderrBuilder.isNotEmpty()) stderrBuilder.append('\n')
                        stderrBuilder.append(line)
                    }
                }
            }

            ShellResult(
                exitCode = exitCode ?: -1,
                stdout = stdoutBuilder.toString(),
                stderr = stderrBuilder.toString()
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun execOneShotBlocking(command: String, fallbackError: String): ShellResult {
        return try {
            val process = ProcessBuilder("su", "-c", command).start()
            val stdoutBuilder = StringBuilder()
            val stderrBuilder = StringBuilder()

            val outThread = Thread {
                BufferedReader(InputStreamReader(process.inputStream, StandardCharsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        if (stdoutBuilder.isNotEmpty()) stdoutBuilder.append('\n')
                        stdoutBuilder.append(line)
                        line = reader.readLine()
                    }
                }
            }
            val errThread = Thread {
                BufferedReader(InputStreamReader(process.errorStream, StandardCharsets.UTF_8)).use { reader ->
                    var line = reader.readLine()
                    while (line != null) {
                        if (stderrBuilder.isNotEmpty()) stderrBuilder.append('\n')
                        stderrBuilder.append(line)
                        line = reader.readLine()
                    }
                }
            }
            outThread.start()
            errThread.start()
            val exitCode = process.waitFor()
            outThread.join()
            errThread.join()

            ShellResult(
                exitCode = exitCode,
                stdout = stdoutBuilder.toString(),
                stderr = stderrBuilder.toString()
            )
        } catch (e: Exception) {
            ShellResult(
                exitCode = -1,
                stdout = "",
                stderr = e.message ?: fallbackError
            )
        }
    }

    suspend fun execStream(
        command: String,
        onLine: (String) -> Unit,
        fallbackError: String = "Unable to execute Root command"
    ): ShellResult = withContext(Dispatchers.IO) {
        try {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(true)
                .start()
            val outputBuilder = StringBuilder()
            BufferedReader(InputStreamReader(process.inputStream, StandardCharsets.UTF_8)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    if (outputBuilder.isNotEmpty()) outputBuilder.append('\n')
                    outputBuilder.append(line)
                    onLine(line)
                    line = reader.readLine()
                }
            }
            val exitCode = process.waitFor()
            ShellResult(
                exitCode = exitCode,
                stdout = outputBuilder.toString(),
                stderr = ""
            )
        } catch (e: Exception) {
            val msg = e.message ?: fallbackError
            onLine(msg)
            ShellResult(exitCode = -1, stdout = "", stderr = msg)
        }
    }

    fun encodeBase64(value: String): String {
        return Base64.encodeToString(value.toByteArray(StandardCharsets.UTF_8), Base64.NO_WRAP)
    }

    fun decodeBase64(value: String): String {
        if (value.isBlank()) return ""
        return try {
            String(Base64.decode(value.trim(), Base64.DEFAULT), StandardCharsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    fun parseBase64Pairs(output: String): Map<String, String> {
        val result = LinkedHashMap<String, String>()
        output.lineSequence().forEach { line ->
            val sep = line.indexOf('=')
            if (sep > 0) {
                val key = line.substring(0, sep).trim()
                val rawValue = line.substring(sep + 1).trim()
                result[key] = decodeBase64(rawValue)
            }
        }
        return result
    }
}
