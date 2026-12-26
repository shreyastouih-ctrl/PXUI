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
import android.graphics.Rect
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.provider.MediaStore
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
 * Outcome of querying dynamic/static shortcuts from [LauncherApps].
 */
sealed interface ShortcutQueryResult {
    data class Success(val shortcuts: List<AppShortcutItem>) : ShortcutQueryResult
    data object MissingDefaultHomePermission : ShortcutQueryResult
}

/**
 * Core app repository built on [LauncherApps] and [PackageManager].
 *
 * - Asynchronously loads launchable apps (`ACTION_MAIN` + `CATEGORY_LAUNCHER`) on `Dispatchers.IO`.
 * - Caches labels, package names, launch intents, and adaptive/monochrome icons in memory.
 * - Observes package install, update, and removal events via [LauncherApps.Callback].
 * - Retrieves app shortcuts via `LauncherApps.getShortcuts()` with explicit `SecurityException` handling.
 * - Supports standard and freeform/pop-out launching via [ActivityOptions].
 */
class AppRepository(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val packageManager = context.packageManager

    private val iconCache = ConcurrentHashMap<String, AppIconAssets>()
    private val launchIntentCache = ConcurrentHashMap<String, Intent>()
    private val labelCache = ConcurrentHashMap<String, String>()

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

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        loadInstalledAppsSync()
    }

    fun loadInstalledAppsSync(): List<InstalledApp> {
        val ownPackage = context.packageName
        val user = Process.myUserHandle()
        val fromLauncherApps = runCatching {
            launcherApps?.getActivityList(null, user)?.map { info ->
                val pkg = info.applicationInfo.packageName
                val act = info.componentName.className
                val label = info.label?.toString()?.ifBlank { pkg } ?: pkg
                InstalledApp(
                    packageName = pkg,
                    activityName = act,
                    label = label,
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
                val pkg = ri.activityInfo.packageName
                val label = ri.loadLabel(packageManager).toString().ifBlank { pkg }
                InstalledApp(
                    packageName = pkg,
                    activityName = ri.activityInfo.name,
                    label = label,
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                )
            }
        }

        return rawList
            .filterNot { it.packageName == ownPackage }
            .distinctBy { it.key.stableId }
            .onEach { app ->
                labelCache[app.key.stableId] = app.label
                launchIntentCache.computeIfAbsent(app.key.stableId) {
                    buildLaunchIntent(app.key)
                }
            }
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

    fun getCachedLabel(appKey: AppKey): String? = labelCache[appKey.stableId]

    fun getCachedLaunchIntent(appKey: AppKey): Intent =
        launchIntentCache.computeIfAbsent(appKey.stableId) { buildLaunchIntent(appKey) }

    private fun buildLaunchIntent(appKey: AppKey): Intent =
        Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(appKey.packageName, appKey.activityName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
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

    suspend fun loadShortcuts(packageName: String): ShortcutQueryResult = withContext(Dispatchers.IO) {
        val service = launcherApps ?: return@withContext ShortcutQueryResult.Success(emptyList())
        if (!service.hasShortcutHostPermission()) {
            return@withContext ShortcutQueryResult.MissingDefaultHomePermission
        }

        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED
            )
        }
        return@withContext try {
            val items = service.getShortcuts(query, Process.myUserHandle())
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
            ShortcutQueryResult.Success(items)
        } catch (_: SecurityException) {
            ShortcutQueryResult.MissingDefaultHomePermission
        } catch (_: Exception) {
            ShortcutQueryResult.Success(emptyList())
        }
    }

    fun isFreeformSupported(): Boolean {
        val hasFeature = packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)
        val devSettingEnabled = runCatching {
            Settings.Global.getInt(context.contentResolver, "enable_freeform_support", 0) == 1
        }.getOrDefault(false)
        return hasFeature || devSettingEnabled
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

        val intent = Intent(getCachedLaunchIntent(appKey))
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Launches an app in a centered freeform/pop-out window using [ActivityOptions.setLaunchBounds]
     * and freeform windowing mode when supported; falls back cleanly to standard launch otherwise.
     */
    fun launchAppFreeform(appKey: AppKey): Boolean {
        val dm = context.resources.displayMetrics
        val width = (dm.widthPixels * 0.78f).toInt().coerceAtLeast(320)
        val height = (dm.heightPixels * 0.62f).toInt().coerceAtLeast(400)
        val left = ((dm.widthPixels - width) / 2).coerceAtLeast(0)
        val top = ((dm.heightPixels - height) / 2).coerceAtLeast(0)
        val bounds = Rect(left, top, left + width, top + height)

        val options = ActivityOptions.makeBasic().apply {
            setLaunchBounds(bounds)
            // WINDOWING_MODE_FREEFORM = 5 (guarded for compatibility across OEM builds)
            runCatching {
                val method = javaClass.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
                method.invoke(this, 5)
            }
        }

        val component = ComponentName(appKey.packageName, appKey.activityName)
        val launchedViaLauncherApps = runCatching {
            launcherApps?.startMainActivity(
                component,
                Process.myUserHandle(),
                bounds,
                options.toBundle(),
            )
            true
        }.getOrDefault(false)
        if (launchedViaLauncherApps) return true

        val intent = Intent(getCachedLaunchIntent(appKey)).apply {
            addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        }
        return runCatching {
            context.startActivity(intent, options.toBundle())
            true
        }.getOrDefault(false) || launchApp(appKey)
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
            context.startActivity(
                Intent.createChooser(intent, "Choose wallpaper").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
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

    fun openLensOrVisualSearch() {
        val launchedLens = launchFirstMatching(listOf("lens", "ar.lens"))
        if (!launchedLens) {
            openCamera()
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
            val cam = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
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
        launchIntentCache.keys.removeAll { it.startsWith("$packageName/") }
        labelCache.keys.removeAll { it.startsWith("$packageName/") }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
