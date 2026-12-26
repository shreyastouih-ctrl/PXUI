package com.pxui.launcher.data

import com.pxui.launcher.model.InstalledApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSearchTest {
    private val apps = listOf(
        InstalledApp("com.android.chrome", "Main", "Chrome"),
        InstalledApp("com.google.android.calendar", "Cal", "Calendar"),
        InstalledApp("com.google.android.deskclock", "Clock", "Clock"),
        InstalledApp("com.example.mycal", "MyCal", "My Calendar Notes"),
        InstalledApp("com.whatsapp", "Main", "WhatsApp"),
        InstalledApp("org.example.num", "Main", "1Password"),
    )

    @Test
    fun appSearch_ranksPrefixMatchesBeforeSubstringMatches() {
        val results = AppSearchEngine.filterAndRank(apps, "cal")
        assertEquals(listOf("Calendar", "My Calendar Notes"), results.map { it.label })
    }

    @Test
    fun drawerIndex_groupsAlphabeticallyAndMapsSectionIndices() {
        val sections = AppSearchEngine.buildAlphabetSections(apps)
        assertEquals(listOf("#", "C", "M", "W"), sections.map { it.letter })

        val indexMap = AppSearchEngine.buildLetterToGridIndex(sections, includeSuggestedHeader = true)
        assertEquals(1, indexMap["#"])
        assertEquals(3, indexMap["C"]) // 1 (# header + 1 app) -> C starts at 3
        assertTrue((indexMap["W"] ?: 0) > (indexMap["M"] ?: 0))
    }

    @Test
    fun appRepository_suggestedAppsPrioritizesRecentPackages() {
        val suggested = AppSearchEngine.buildSuggestedApps(
            apps = apps,
            recentPackages = listOf("com.whatsapp", "com.android.chrome"),
            limit = 5,
        )
        assertEquals(5, suggested.size)
        assertEquals("WhatsApp", suggested[0].label)
        assertEquals("Chrome", suggested[1].label)
    }

    @Test
    fun appSearch_fuzzySubsequenceMatchesAndRanksBelowPrefix() {
        val fuzzyApps = listOf(
            InstalledApp("com.example.gc", "Main", "Google Calendar"),
            InstalledApp("com.example.gcl", "Main", "GClock"),
            InstalledApp("com.example.cam", "Main", "Camera"),
        )
        val results = AppSearchEngine.filterAndRank(fuzzyApps, "gcl")
        assertEquals(listOf("GClock", "Google Calendar"), results.map { it.label })

        val camResults = AppSearchEngine.filterAndRank(fuzzyApps, "cmra")
        assertEquals(listOf("Camera"), camResults.map { it.label })
    }
}
