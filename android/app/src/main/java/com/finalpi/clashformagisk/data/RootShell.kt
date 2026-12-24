package com.finalpi.clashformagisk.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

object RootShell {

    suspend fun hasRoot(): Boolean = withContext(Dispatchers.IO) {
        val result = exec("id -u")
        result.isSuccess && result.stdout.trim() == "0"
    }

    suspend fun exec(
        command: String,
        fallbackError: String = "Unable to execute Root command"
    ): ShellResult = withContext(Dispatchers.IO) {
        try {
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
