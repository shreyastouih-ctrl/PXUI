package com.pxui.launcher.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultLauncherTest {
    @Test
    fun defaultLauncher_detectsExactOwnPackageOnly() {
        assertTrue(DefaultLauncherHelper.isPackageCurrentHome("com.pxui.launcher", "com.pxui.launcher"))
        assertFalse(DefaultLauncherHelper.isPackageCurrentHome("com.google.android.apps.nexuslauncher", "com.pxui.launcher"))
        assertFalse(DefaultLauncherHelper.isPackageCurrentHome(null, "com.pxui.launcher"))
    }
}
