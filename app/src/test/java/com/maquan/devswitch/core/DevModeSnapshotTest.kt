package com.maquan.devswitch.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DevModeSnapshotTest {

    private fun safeSnapshot() = DevModeSnapshot(
        hasWriteSecureSettings = true,
        developerModeEnabled = false,
        usbDebuggingEnabled = false,
        wifiDebuggingEnabled = false,
        waitForDebuggerEnabled = false,
        debugApp = null,
        verifyAdbInstallsEnabled = true,
        debugViewAttributesEnabled = false,
        accessibilityEnabled = false,
        enabledAccessibilityServices = emptyList(),
        enabledAccessibilityDisplayNames = emptyList(),
        savedAccessibilityServices = listOf(AccessibilityBackupStore.KNOWN_ZFOLD8_GAMEPAD_SERVICE),
        restoreAccessibilityOnEnable = true,
        isZFold8GamePadInstalled = true,
        isWifiConnected = true
    )

    @Test
    fun allFlagsOff_isBankingSafe() {
        val snapshot = safeSnapshot()

        assertTrue(snapshot.isBankingSafe)
        assertFalse(snapshot.isAnyDevFlagActive)
        assertFalse(snapshot.isAccessibilityActive)
        assertFalse(snapshot.isAllPrimaryOn)
        assertEquals(DevStatusLevel.SAFE_OFF, snapshot.statusLevel)
    }

    @Test
    fun allPrimaryFlagsOn_isFullOnAndNotBankingSafe() {
        val snapshot = safeSnapshot().copy(
            developerModeEnabled = true,
            usbDebuggingEnabled = true,
            wifiDebuggingEnabled = true
        )

        assertFalse(snapshot.isBankingSafe)
        assertTrue(snapshot.isAnyDevFlagActive)
        assertTrue(snapshot.isAllPrimaryOn)
        assertEquals(DevStatusLevel.FULL_ON, snapshot.statusLevel)
    }

    @Test
    fun onlyAccessibilityEnabled_isPartialOnAndNotBankingSafe() {
        val snapshot = safeSnapshot().copy(
            accessibilityEnabled = true,
            enabledAccessibilityServices = listOf(AccessibilityBackupStore.KNOWN_ZFOLD8_GAMEPAD_SERVICE),
            enabledAccessibilityDisplayNames = listOf("ZFold8 GamePad")
        )

        assertTrue(snapshot.isAccessibilityActive)
        assertFalse(snapshot.isBankingSafe)
        assertTrue(snapshot.isAnyDevFlagActive)
        assertEquals(DevStatusLevel.PARTIAL_ON, snapshot.statusLevel)
    }

    @Test
    fun singleRemainingDebugFlag_isPartialOnAndNotBankingSafe() {
        val onlyWifiDebug = safeSnapshot().copy(wifiDebuggingEnabled = true)
        assertFalse(onlyWifiDebug.isBankingSafe)
        assertTrue(onlyWifiDebug.isAnyDevFlagActive)
        assertEquals(DevStatusLevel.PARTIAL_ON, onlyWifiDebug.statusLevel)

        val onlyDebugApp = safeSnapshot().copy(debugApp = "com.example.test")
        assertFalse(onlyDebugApp.isBankingSafe)
        assertTrue(onlyDebugApp.isAnyDevFlagActive)
        assertEquals(DevStatusLevel.PARTIAL_ON, onlyDebugApp.statusLevel)
    }

    @Test
    fun normalizeServiceList_handlesColonSeparatedAndBlanks() {
        val parsed = AccessibilityBackupStore.normalizeServiceList(
            " com.zfold8.controller/.service.FoldAccessibilityService : : null : com.zfold8.controller/.service.FoldAccessibilityService "
        )
        assertEquals(
            listOf("com.zfold8.controller/.service.FoldAccessibilityService"),
            parsed
        )
    }

    @Test
    fun missingPermission_reportsPermissionMissing() {
        val snapshot = safeSnapshot().copy(hasWriteSecureSettings = false)
        assertEquals(DevStatusLevel.PERMISSION_MISSING, snapshot.statusLevel)
    }
}
