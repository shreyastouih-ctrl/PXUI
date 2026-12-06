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
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

data class AtAGlanceSnapshot(
    val dateLine: String,
    val statusLine: String,
    val isCharging: Boolean = false,
    val hasAlarm: Boolean = false,
)

/**
 * Pure JVM formatter for Pixel At a Glance date and contextual status lines.
 */
object AtAGlanceFormatter {
    private val pixelDateFormatter = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)

    fun formatDateHeader(date: LocalDate): String = date.format(pixelDateFormatter)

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
}

/**
 * Observes live date, battery/charging state, and next scheduled alarm on Android.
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

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            val nextAlarm = runCatching { alarmManager?.nextAlarmClock }.getOrNull()
            val alarmText = nextAlarm?.let {
                SimpleDateFormat("EEE h:mm a", Locale.getDefault()).format(Date(it.triggerTime))
            }

            trySend(
                AtAGlanceSnapshot(
                    dateLine = AtAGlanceFormatter.formatDateHeader(LocalDate.now()),
                    statusLine = AtAGlanceFormatter.formatStatusLine(
                        batteryPercent = pct,
                        isCharging = charging,
                        nextAlarmText = alarmText,
                    ),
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
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED)
        }
        context.registerReceiver(receiver, filter)
        emitCurrent()

        val ticker = launch {
            while (true) {
                delay(60_000L)
                emitCurrent()
            }
        }

        awaitClose {
            ticker.cancel()
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
