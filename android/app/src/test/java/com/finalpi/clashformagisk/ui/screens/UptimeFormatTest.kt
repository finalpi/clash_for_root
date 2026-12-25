package com.finalpi.clashformagisk.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UptimeFormatTest {
    @Test
    fun formatsBusyboxHoursAndDaysMonotonically() {
        val (mmssText, mmssSec) = formatUptimeDisplay("59:59")
        assertEquals("59:59", mmssText)
        assertEquals(3599.0, mmssSec!!, 0.001)

        val (hrText, hrSec) = formatUptimeDisplay("1h00")
        assertEquals("1h 00m", hrText)
        assertEquals(3600.0, hrSec!!, 0.001)
        assertTrue(hrSec > mmssSec)

        val (eightHrText, eightHrSec) = formatUptimeDisplay("8h12")
        assertEquals("8h 12m", eightHrText)
        assertEquals(8 * 3600.0 + 12 * 60.0, eightHrSec!!, 0.001)

        val (dayText, daySec) = formatUptimeDisplay("2d05")
        assertEquals("2d 05h", dayText)
        assertTrue(daySec!! > eightHrSec)
    }

    @Test
    fun formatsStandardPsEtimeFormats() {
        val (hmsText, hmsSec) = formatUptimeDisplay("01:02:03")
        assertEquals("1h 02m", hmsText)
        assertEquals(3723.0, hmsSec!!, 0.001)

        val (dhmsText, dhmsSec) = formatUptimeDisplay("1-04:15:30")
        assertEquals("1d 04h", dhmsText)
        assertEquals(86400.0 + 4 * 3600.0 + 15 * 60.0 + 30.0, dhmsSec!!, 0.001)
    }
}
