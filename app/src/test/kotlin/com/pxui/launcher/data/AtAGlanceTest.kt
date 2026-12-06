package com.pxui.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AtAGlanceTest {
    @Test
    fun atAGlance_formatsPixelDateHeader() {
        val formatted = AtAGlanceFormatter.formatDateHeader(LocalDate.of(2026, 12, 6))
        assertEquals("Sun, Dec 6", formatted)
    }

    @Test
    fun atAGlance_prioritizesChargingThenAlarmThenBattery() {
        assertEquals(
            "Charging · 88%",
            AtAGlanceFormatter.formatStatusLine(batteryPercent = 88, isCharging = true, nextAlarmText = "7:00 AM"),
        )
        assertEquals(
            "Alarm · Mon 7:00 AM",
            AtAGlanceFormatter.formatStatusLine(batteryPercent = 88, isCharging = false, nextAlarmText = "Mon 7:00 AM"),
        )
        assertEquals(
            "88% battery",
            AtAGlanceFormatter.formatStatusLine(batteryPercent = 88, isCharging = false, nextAlarmText = null),
        )
    }
}
