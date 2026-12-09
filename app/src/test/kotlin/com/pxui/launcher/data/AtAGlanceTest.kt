package com.pxui.launcher.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class AtAGlanceTest {
    @Test
    fun atAGlance_formatsPixelDateHeader() {
        val formatted = AtAGlanceFormatter.formatDateHeader(LocalDate.of(2026, 12, 6))
        assertEquals("Sun, Dec 6", formatted)
    }

    @Test
    fun atAGlance_formatsStackedClockDigits() {
        val t = LocalTime.of(13, 5)
        assertEquals("01", AtAGlanceFormatter.formatClockHour(t, use24Hour = false))
        assertEquals("13", AtAGlanceFormatter.formatClockHour(t, use24Hour = true))
        assertEquals("05", AtAGlanceFormatter.formatClockMinute(t))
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

    @Test
    fun atAGlance_formatsAmbientSummary() {
        val (temp, feels, status) = AtAGlanceFormatter.formatAmbientSummary(
            tenthsCelsius = 200,
            batteryPercent = 94,
            isCharging = false,
        )
        assertEquals("68°", temp)
        assertEquals("Feels like 66°", feels)
        assertEquals("Battery · 94%", status)
    }
}
