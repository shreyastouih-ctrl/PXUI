package com.pxui.launcher.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import java.time.LocalTime
import java.util.Locale

data class DeviceTelemetrySnapshot(
    val storageUsedGb: Float,
    val storageTotalGb: Float,
    val ramUsedGb: Float,
    val ramTotalGb: Float,
    val greeting: String,
    val flashlightAvailable: Boolean,
) {
    val storageFraction: Float
        get() = if (storageTotalGb > 0f) (storageUsedGb / storageTotalGb).coerceIn(0f, 1f) else 0f

    val ramFraction: Float
        get() = if (ramTotalGb > 0f) (ramUsedGb / ramTotalGb).coerceIn(0f, 1f) else 0f
}

/**
 * Pure JVM formatter + Android bridge for Today Hub telemetry, flashlight, shade expansion,
 * and quick system settings shortcuts (100% offline, zero INTERNET permission).
 */
object DeviceStatusHelper {
    fun formatGreeting(time: LocalTime = LocalTime.now()): String = when (time.hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }

    fun formatGb(value: Float): String = String.format(Locale.US, "%.1f GB", value)

    fun readTelemetry(context: Context): DeviceTelemetrySnapshot {
        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalStorage = (stat?.totalBytes ?: 0L) / (1024f * 1024f * 1024f)
        val freeStorage = (stat?.availableBytes ?: 0L) / (1024f * 1024f * 1024f)
        val usedStorage = (totalStorage - freeStorage).coerceAtLeast(0f)

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        runCatching { am?.getMemoryInfo(memInfo) }
        val totalRam = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availRam = memInfo.availMem / (1024f * 1024f * 1024f)
        val usedRam = (totalRam - availRam).coerceAtLeast(0f)

        val torchAvailable = findTorchCameraId(context) != null

        return DeviceTelemetrySnapshot(
            storageUsedGb = usedStorage,
            storageTotalGb = totalStorage,
            ramUsedGb = usedRam,
            ramTotalGb = totalRam,
            greeting = formatGreeting(),
            flashlightAvailable = torchAvailable,
        )
    }

    fun findTorchCameraId(context: Context): String? {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
        return runCatching {
            cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
        }.getOrNull()
    }

    fun setTorchEnabled(context: Context, enabled: Boolean): Boolean {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        val id = findTorchCameraId(context) ?: return false
        return runCatching {
            cameraManager.setTorchMode(id, enabled)
            true
        }.getOrDefault(false)
    }

    /**
     * Expands the system notification shade via StatusBarManager reflection (safe fallback on OEMs).
     */
    fun expandNotificationShade(context: Context): Boolean {
        return runCatching {
            val statusBarService = context.getSystemService("statusbar") ?: return false
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusBarManager.getMethod("expandNotificationsPanel")
            expand.invoke(statusBarService)
            true
        }.getOrDefault(false)
    }

    fun openSettingsAction(context: Context, action: String) {
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun openNotificationAccessSettings(context: Context) {
        openSettingsAction(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    fun openWebSearchQuery(context: Context, query: String) {
        val encoded = Uri.encode(query.trim())
        val viewIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/search?q=$encoded"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!runCatching { context.startActivity(viewIntent); true }.getOrDefault(false)) {
            openSettingsAction(context, Intent.ACTION_WEB_SEARCH)
        }
    }

    fun openPlayStoreQuery(context: Context, query: String) {
        val encoded = Uri.encode(query.trim())
        val market = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://search?q=$encoded&c=apps"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (!runCatching { context.startActivity(market); true }.getOrDefault(false)) {
            openWebSearchQuery(context, query)
        }
    }
}
