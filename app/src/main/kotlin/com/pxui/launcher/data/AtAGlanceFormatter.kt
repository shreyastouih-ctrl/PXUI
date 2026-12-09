package com.pxui.launcher.data

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class AtAGlanceSnapshot(
    val dateLine: String,
    val statusLine: String,
    val hourLine: String = "01",
    val minuteLine: String = "20",
    val hour24Line: String = "13",
    val alarmCaption: String = "No alarm",
    val tempLabel: String = "68°",
    val feelsLikeLabel: String = "Feels like 66°",
    val rangeLabel: String = "Battery 100%",
    val isCharging: Boolean = false,
    val hasAlarm: Boolean = false,
)

/**
 * Pure JVM formatter for Pixel At a Glance date, stacked clock, and ambient metrics.
 */
object AtAGlanceFormatter {
    private val pixelDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)

    fun formatDateHeader(date: LocalDate): String = date.format(pixelDateFormatter)

    fun formatClockHour(time: LocalTime, use24Hour: Boolean = false): String {
        val hour = if (use24Hour) {
            time.hour
        } else {
            val h = time.hour % 12
            if (h == 0) 12 else h
        }
        return hour.toString().padStart(2, '0')
    }

    fun formatClockMinute(time: LocalTime): String = time.minute.toString().padStart(2, '0')

    fun formatStatusLine(
        batteryPercent: Int,
        isCharging: Boolean,
        nextAlarmText: String? = null,
    ): String {
        val clampedBattery = batteryPercent.coerceIn(0, 100)
        return when {
            isCharging -> "Charging · $clampedBattery%"
            !nextAlarmText.isNullOrBlank() -> "Alarm · $nextAlarmText"
            else -> "$clampedBattery% battery"
        }
    }

    fun formatAmbientSummary(
        tenthsCelsius: Int,
        batteryPercent: Int,
        isCharging: Boolean,
    ): Triple<String, String, String> {
        val clampedBattery = batteryPercent.coerceIn(0, 100)
        val tempC = if (tenthsCelsius in 50..600) tenthsCelsius / 10.0 else 20.0
        val tempF = ((tempC * 9.0 / 5.0) + 32.0).roundToInt()
        val feelsF = (tempF - 2).coerceAtLeast(32)
        val status = if (isCharging) "Charging · $clampedBattery%" else "Battery · $clampedBattery%"
        return Triple("$tempF°", "Feels like $feelsF°", status)
    }
}

/**
 * Observes live date, stacked clock, battery temperature/charging, and next alarm on Android.
 */
class AtAGlanceObserver(private val context: Context) {
    fun observe(): Flow<AtAGlanceSnapshot> = callbackFlow {
        fun emitCurrent() {
            val batteryIntent = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            )
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
            val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val tenthsC = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 200) ?: 200

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val nextAlarm = runCatching { alarmManager?.nextAlarmClock }.getOrNull()
            val alarmText = nextAlarm?.let {
                SimpleDateFormat("EEE h:mm a", Locale.getDefault()).format(Date(it.triggerTime))
            }

            val nowTime = LocalTime.now()
            val is24h = android.text.format.DateFormat.is24HourFormat(context)
            val (tempLabel, feelsLike, rangeLabel) = AtAGlanceFormatter.formatAmbientSummary(
                tenthsCelsius = tenthsC,
                batteryPercent = pct,
                isCharging = charging,
            )

            trySend(
                AtAGlanceSnapshot(
                    dateLine = AtAGlanceFormatter.formatDateHeader(LocalDate.now()),
                    statusLine = AtAGlanceFormatter.formatStatusLine(
                        batteryPercent = pct,
                        isCharging = charging,
                        nextAlarmText = alarmText,
                    ),
                    hourLine = AtAGlanceFormatter.formatClockHour(nowTime, is24h),
                    minuteLine = AtAGlanceFormatter.formatClockMinute(nowTime),
                    hour24Line = AtAGlanceFormatter.formatClockHour(nowTime, use24Hour = true),
                    alarmCaption = alarmText ?: if (charging) "Charging $pct%" else "No alarm",
                    tempLabel = tempLabel,
                    feelsLikeLabel = feelsLike,
                    rangeLabel = rangeLabel,
                    isCharging = charging,
                    hasAlarm = !charging && !alarmText.isNullOrBlank(),
                )
            )
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                emitCurrent()
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        emitCurrent()

        val ticker = launch {
            while (true) {
                delay(30_000L)
                emitCurrent()
            }
        }

        awaitClose {
            ticker.cancel()
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
