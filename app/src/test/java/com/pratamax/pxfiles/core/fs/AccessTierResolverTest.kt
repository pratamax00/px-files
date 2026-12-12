package com.pratamax.pxfiles.core.fs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessTierResolverTest {

    @Test
    fun internalStorageUsesLocalWhenAllFilesGranted() {
        val caps = AccessCapabilities(
            hasAllFilesAccess = true,
            isAndroid11OrHigher = true,
            shizukuReady = false
        )
        val res = AccessTierResolver.resolve("/storage/emulated/0/Download", caps)
        assertEquals(TierResolution.Granted(AccessTier.LOCAL), res)
    }

    @Test
    fun androidDataUsesShizukuOnAndroid11Plus() {
        val caps = AccessCapabilities(
            hasAllFilesAccess = true,
            isAndroid11OrHigher = true,
            shizukuReady = true
        )
        val res = AccessTierResolver.resolve("/storage/emulated/0/Android/data/com.example.app", caps)
        assertEquals(TierResolution.Granted(AccessTier.SHIZUKU), res)
    }

    @Test
    fun androidObbPromptsShizukuOrSafWhenUnavailable() {
        val caps = AccessCapabilities(
            hasAllFilesAccess = true,
            isAndroid11OrHigher = true,
            shizukuReady = false,
            hasSafGrantForPath = false,
            rootModeEnabled = false
        )
        val res = AccessTierResolver.resolve("/storage/emulated/0/Android/obb", caps)
        assertTrue(res is TierResolution.RequiresShizukuOrSaf)
    }

    @Test
    fun systemRootRequiresRootMode() {
        val disabledCaps = AccessCapabilities(
            hasAllFilesAccess = true,
            isAndroid11OrHigher = true,
            shizukuReady = true,
            rootModeEnabled = false,
            rootAvailable = true
        )
        assertTrue(AccessTierResolver.resolve("/system/etc", disabledCaps) is TierResolution.RequiresRootMode)

        val enabledCaps = disabledCaps.copy(rootModeEnabled = true)
        assertEquals(
            TierResolution.Granted(AccessTier.ROOT),
            AccessTierResolver.resolve("/system/etc", enabledCaps)
        )
    }
}
