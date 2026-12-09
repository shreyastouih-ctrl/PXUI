package com.pxui.launcher.data

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.pxui.launcher.model.AppKey
import com.pxui.launcher.model.AppShortcutItem
import com.pxui.launcher.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class AppIconAssets(
    val fullIcon: ImageBitmap,
    val monochromeIcon: ImageBitmap?,
)

/**
 * Queries installed launchable apps, caches adaptive/monochrome icons, retrieves dynamic
 * shortcuts via LauncherApps, and dispatches system intents.
 */
class InstalledAppsRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val packageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, AppIconAssets>()

    fun observeInstalledApps(): Flow<List<InstalledApp>> = callbackFlow {
        fun refresh() {
            trySend(loadInstalledAppsSync())
        }

        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
                if (packageName != null) invalidatePackage(packageName)
                refresh()
            }

            override fun onPackageAdded(packageName: String?, user: UserHandle?) {
                if (packageName != null) invalidatePackage(packageName)
                refresh()
            }

            override fun onPackageChanged(packageName: String?, user: UserHandle?) {
                if (packageName != null) invalidatePackage(packageName)
                refresh()
            }

            override fun onPackagesAvailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean,
            ) {
                packageNames?.forEach(::invalidatePackage)
                refresh()
            }

            override fun onPackagesUnavailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean,
            ) {
                packageNames?.forEach(::invalidatePackage)
                refresh()
            }
        }

        launcherApps?.registerCallback(callback)
        refresh()

        awaitClose {
            launcherApps?.let { runCatching { it.unregisterCallback(callback) } }
        }
    }

    fun loadInstalledAppsSync(): List<InstalledApp> {
        val ownPackage = context.packageName
        val user = Process.myUserHandle()
        val fromLauncherApps = runCatching {
            launcherApps?.getActivityList(null, user)?.map { info ->
                InstalledApp(
                    packageName = info.applicationInfo.packageName,
                    activityName = info.componentName.className,
                    label = info.label?.toString()?.ifBlank { info.applicationInfo.packageName }
                        ?: info.applicationInfo.packageName,
                    isSystemApp = (info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                )
            }
        }.getOrNull()

        val rawList = if (!fromLauncherApps.isNullOrEmpty()) {
            fromLauncherApps
        } else {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(intent, 0)
            }
            resolved.map { ri ->
                val appInfo = ri.activityInfo.applicationInfo
                InstalledApp(
                    packageName = ri.activityInfo.packageName,
                    activityName = ri.activityInfo.name,
                    label = ri.loadLabel(packageManager).toString()
                        .ifBlank { ri.activityInfo.packageName },
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                )
            }
        }

        return rawList
            .filterNot { it.packageName == ownPackage }
            .distinctBy { it.key.stableId }
            .sortedBy { it.label.lowercase() }
    }

    suspend fun getIconAssets(appKey: AppKey): AppIconAssets? = withContext(Dispatchers.IO) {
        iconCache[appKey.stableId]?.let { return@withContext it }

        val drawable = loadIconDrawable(appKey) ?: return@withContext null
        val fullBitmap = drawableToBitmap(drawable, sizePx = 144).asImageBitmap()
        val monoBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            drawable is AdaptiveIconDrawable
        ) {
            drawable.monochrome?.let { mono ->
                drawableToBitmap(mono, sizePx = 108).asImageBitmap()
            }
        } else {
            null
        }

        AppIconAssets(fullIcon = fullBitmap, monochromeIcon = monoBitmap).also {
            iconCache[appKey.stableId] = it
        }
    }

    private fun loadIconDrawable(appKey: AppKey): Drawable? {
        val component = ComponentName(appKey.packageName, appKey.activityName)
        val user = Process.myUserHandle()
        val densityDpi = context.resources.displayMetrics.densityDpi
        val activityInfo = runCatching {
            launcherApps?.getActivityList(appKey.packageName, user)
                ?.firstOrNull { it.componentName == component }
        }.getOrNull()

        if (activityInfo != null) {
            runCatching { activityInfo.getBadgedIcon(densityDpi) }.getOrNull()?.let { return it }
            runCatching { activityInfo.getIcon(densityDpi) }.getOrNull()?.let { return it }
            runCatching { activityInfo.getIcon(0) }.getOrNull()?.let { return it }
        }
        return runCatching { packageManager.getActivityIcon(component) }.getOrNull()
            ?: runCatching { packageManager.getApplicationIcon(appKey.packageName) }.getOrNull()
    }

    suspend fun loadShortcuts(packageName: String): List<AppShortcutItem> = withContext(Dispatchers.IO) {
        val service = launcherApps ?: return@withContext emptyList()
        if (!service.hasShortcutHostPermission()) return@withContext emptyList()

        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
            )
        }
        runCatching {
            service.getShortcuts(query, Process.myUserHandle())
                .orEmpty()
                .filter { it.isEnabled }
                .take(4)
                .map { info ->
                    AppShortcutItem(
                        id = info.id,
                        packageName = info.`package`,
                        shortLabel = (info.shortLabel ?: info.longLabel ?: info.id).toString(),
                        longLabel = info.longLabel?.toString(),
                    )
                }
        }.getOrDefault(emptyList())
    }

    fun launchApp(appKey: AppKey): Boolean {
        val component = ComponentName(appKey.packageName, appKey.activityName)
        val user = Process.myUserHandle()
        val launchedViaLauncherApps = runCatching {
            launcherApps?.startMainActivity(
                component,
                user,
                null,
                ActivityOptions.makeBasic().toBundle(),
            )
            true
        }.getOrDefault(false)

        if (launchedViaLauncherApps) return true

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setComponent(component)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchShortcut(shortcut: AppShortcutItem): Boolean {
        val service = launcherApps ?: return false
        return runCatching {
            service.startShortcut(
                shortcut.packageName,
                shortcut.id,
                null,
                null,
                Process.myUserHandle(),
            )
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWallpaperPicker() {
        val intent = Intent(Intent.ACTION_SET_WALLPAPER).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Choose wallpaper").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun openWebSearch() {
        val webSearch = Intent(Intent.ACTION_WEB_SEARCH).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!runCatching { context.startActivity(webSearch); true }.getOrDefault(false)) {
            val viewBrowser = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(viewBrowser) }
        }
    }

    fun openVoiceSearch() {
        val voice = Intent(Intent.ACTION_VOICE_COMMAND).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!runCatching { context.startActivity(voice); true }.getOrDefault(false)) {
            openWebSearch()
        }
    }

    fun openCalendar() {
        val calendar = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(calendar) }
    }

    fun openClockOrAlarms() {
        val clock = Intent("android.intent.action.SHOW_ALARMS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!runCatching { context.startActivity(clock); true }.getOrDefault(false)) {
            launchFirstMatching(listOf("deskclock", "clock"))
        }
    }

    fun openAssistantOrGemini() {
        val launchedGemini = launchFirstMatching(listOf("bard", "gemini", "googlequicksearchbox"))
        if (!launchedGemini) {
            val assist = Intent(Intent.ACTION_VOICE_COMMAND).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (!runCatching { context.startActivity(assist); true }.getOrDefault(false)) {
                openWebSearch()
            }
        }
    }

    fun openCamera() {
        if (!launchFirstMatching(listOf("camera"))) {
            val cam = Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(cam) }
        }
    }

    fun openGallery() {
        if (!launchFirstMatching(listOf("photos", "gallery"))) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                type = "image/*"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun openFiles() {
        if (!launchFirstMatching(listOf("documentsui", "files"))) {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "*/*"
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun openVideo() {
        if (!launchFirstMatching(listOf("youtube", "video", "vlc"))) {
            openCamera()
        }
    }

    fun openMessages() {
        launchFirstMatching(listOf("messaging", "messages", "sms"))
    }

    fun openBrowser() {
        if (!launchFirstMatching(listOf("chrome", "browser", "firefox"))) {
            openWebSearch()
        }
    }

    fun openSystemSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun launchFirstMatching(tokens: List<String>): Boolean {
        val apps = loadInstalledAppsSync()
        val match = apps.firstOrNull { app ->
            tokens.any { token ->
                app.packageName.contains(token, ignoreCase = true) ||
                    app.label.contains(token, ignoreCase = true)
            }
        } ?: return false
        return launchApp(match.key)
    }

    private fun invalidatePackage(packageName: String) {
        iconCache.keys.removeAll { it.startsWith("$packageName/") }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
