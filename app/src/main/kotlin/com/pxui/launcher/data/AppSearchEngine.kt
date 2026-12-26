package com.pxui.launcher.data

import com.pxui.launcher.model.DrawerCategory
import com.pxui.launcher.model.InstalledApp
import java.util.Locale

data class DrawerSection(
    val letter: String,
    val apps: List<InstalledApp>,
)

/**
 * Pure JVM search ranking, smart categorization, and A-Z section indexing for the Pixel App Drawer.
 */
object AppSearchEngine {
    private val mediaTokens = listOf(
        "youtube", "music", "spotify", "netflix", "video", "gallery", "photos",
        "camera", "vlc", "podcast", "radio", "media", "sound", "audio", "recorder",
    )
    private val toolTokens = listOf(
        "clock", "alarm", "calc", "calendar", "files", "documents", "notes", "keep",
        "drive", "maps", "translate", "weather", "scanner", "terminal", "browser",
        "chrome", "firefox", "contacts", "phone", "dialer", "messages", "sms", "mail", "gmail",
    )

    fun filterByCategory(
        apps: List<InstalledApp>,
        category: DrawerCategory,
        recentPackages: List<String>,
    ): List<InstalledApp> {
        return when (category) {
            DrawerCategory.ALL -> apps
            DrawerCategory.RECENT -> {
                val order = recentPackages.withIndex().associate { it.value to it.index }
                apps.filter { it.packageName in order }
                    .sortedBy { order[it.packageName] ?: Int.MAX_VALUE }
            }
            DrawerCategory.MEDIA -> apps.filter { app ->
                val text = "${app.label} ${app.packageName}".lowercase(Locale.ROOT)
                mediaTokens.any { it in text }
            }
            DrawerCategory.TOOLS -> apps.filter { app ->
                val text = "${app.label} ${app.packageName}".lowercase(Locale.ROOT)
                toolTokens.any { it in text }
            }
            DrawerCategory.SYSTEM -> apps.filter { it.isSystemApp }
        }
    }

    /**
     * Finds the first case-insensitive substring match range inside [label] for UI highlighting.
     */
    fun findHighlightRange(label: String, query: String): IntRange? {
        val q = query.trim()
        if (q.isEmpty()) return null
        val idx = label.indexOf(q, ignoreCase = true)
        return if (idx >= 0) idx until (idx + q.length) else null
    }
    /**
     * Ranks installed apps matching [query] with exact matches first, prefix matches second,
     * word-starts third, label substrings fourth, fuzzy subsequences fifth, and package-name
     * matches sixth.
     */
    fun filterAndRank(apps: List<InstalledApp>, query: String): List<InstalledApp> {
        val normalized = query.trim().lowercase(Locale.ROOT)
        if (normalized.isEmpty()) {
            return apps.sortedBy { it.label.lowercase(Locale.ROOT) }
        }

        return apps.mapNotNull { app ->
            val labelLower = app.label.lowercase(Locale.ROOT)
            val pkgLower = app.packageName.lowercase(Locale.ROOT)
            val tier = when {
                labelLower == normalized -> 0
                labelLower.startsWith(normalized) -> 1
                labelLower.split(' ', '-', '_').any { it.startsWith(normalized) } -> 2
                labelLower.contains(normalized) -> 3
                isSubsequenceMatch(labelLower, normalized) -> 4
                pkgLower.contains(normalized) -> 5
                else -> return@mapNotNull null
            }
            tier to app
        }
            .sortedWith(compareBy<Pair<Int, InstalledApp>> { it.first }.thenBy { it.second.label.lowercase(Locale.ROOT) })
            .map { it.second }
    }

    private fun isSubsequenceMatch(target: String, query: String): Boolean {
        if (query.length < 2) return false
        var qi = 0
        for (ch in target) {
            if (ch == query[qi]) {
                qi++
                if (qi == query.length) return true
            }
        }
        return false
    }

    /**
     * Groups installed apps alphabetically under A-Z and '#' sections.
     */
    fun buildAlphabetSections(apps: List<InstalledApp>): List<DrawerSection> {
        val sorted = apps.sortedBy { it.label.lowercase(Locale.ROOT) }
        val grouped = linkedMapOf<String, MutableList<InstalledApp>>()
        for (app in sorted) {
            val firstChar = app.label.trim().firstOrNull()?.uppercaseChar()
            val bucket = if (firstChar != null && firstChar in 'A'..'Z') firstChar.toString() else "#"
            grouped.getOrPut(bucket) { mutableListOf() }.add(app)
        }
        return grouped.entries.map { DrawerSection(letter = it.key, apps = it.value) }
    }

    /**
     * Maps each present section letter to its flat grid item index (counting section header items).
     */
    fun buildLetterToGridIndex(sections: List<DrawerSection>, includeSuggestedHeader: Boolean): Map<String, Int> {
        val map = linkedMapOf<String, Int>()
        var cursor = if (includeSuggestedHeader) 1 else 0
        for (section in sections) {
            map[section.letter] = cursor
            // 1 full-span section header + N app cells
            cursor += 1 + section.apps.size
        }
        return map
    }

    /**
     * Builds up to 5 suggested apps combining recent launches first and filling from installed apps.
     */
    fun buildSuggestedApps(
        apps: List<InstalledApp>,
        recentPackages: List<String>,
        limit: Int = 5,
    ): List<InstalledApp> {
        val byPackage = apps.groupBy { it.packageName }
        val picked = mutableListOf<InstalledApp>()
        val seenKeys = mutableSetOf<String>()

        for (pkg in recentPackages) {
            val app = byPackage[pkg]?.firstOrNull() ?: continue
            if (seenKeys.add(app.key.stableId)) {
                picked.add(app)
                if (picked.size >= limit) return picked
            }
        }

        for (app in apps) {
            if (seenKeys.add(app.key.stableId)) {
                picked.add(app)
                if (picked.size >= limit) return picked
            }
        }

        return picked
    }
}
