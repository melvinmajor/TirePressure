package com.tirepressure.app.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards against the 2-partition crash where non-Bundle-compatible [Screen] objects were used
 * as SaveableStateHolder keys. Detail pane keys must always be stable, distinct Strings.
 */
class DetailPaneStateKeyTest {

    @Test
    fun `detail pane keys are distinct strings for every detail destination`() {
        val keys = listOf(
            null.detailStateKey(),
            Screen.Settings.detailStateKey(),
            Screen.AppInfo.detailStateKey(),
            Screen.BikeEdit("new").detailStateKey(),
            Screen.BikeEdit("bike-42").detailStateKey(),
            Screen.BikeEdit("bike-42", "setup-1").detailStateKey(),
            Screen.BikeEdit("bike-42", "setup-2").detailStateKey()
        )
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun `detail pane keys are stable across equal screens`() {
        assertEquals(Screen.BikeEdit("abc").detailStateKey(), Screen.BikeEdit("abc").detailStateKey())
        assertEquals(Screen.BikeEdit("abc", "s1").detailStateKey(), Screen.BikeEdit("abc", "s1").detailStateKey())
        assertEquals("settings", Screen.Settings.detailStateKey())
        assertEquals("app_info", Screen.AppInfo.detailStateKey())
        assertEquals("overview_detail_placeholder", null.detailStateKey())
        assertNotEquals(Screen.BikeEdit("a").detailStateKey(), Screen.BikeEdit("b").detailStateKey())
        assertNotEquals(Screen.BikeEdit("abc", "s1").detailStateKey(), Screen.BikeEdit("abc", "s2").detailStateKey())
    }

    @Test
    fun `shouldConfirmUnsavedBeforeWorkshop prompts only for dirty BikeEdit`() {
        // Settings, AppInfo, or Overview switch straight to Workshop even if prior BikeEdit state was dirty
        assertFalse(shouldConfirmUnsavedBeforeWorkshop(Screen.Settings, hasUnsavedBikeEdits = false))
        assertFalse(shouldConfirmUnsavedBeforeWorkshop(Screen.Settings, hasUnsavedBikeEdits = true))
        assertFalse(shouldConfirmUnsavedBeforeWorkshop(Screen.AppInfo, hasUnsavedBikeEdits = true))
        assertFalse(shouldConfirmUnsavedBeforeWorkshop(null, hasUnsavedBikeEdits = true))

        // Clean BikeEdit switches straight to Workshop without confirmation
        assertFalse(shouldConfirmUnsavedBeforeWorkshop(Screen.BikeEdit("bike-1"), hasUnsavedBikeEdits = false))

        // Dirty BikeEdit requires confirmation popup
        assertTrue(shouldConfirmUnsavedBeforeWorkshop(Screen.BikeEdit("bike-1"), hasUnsavedBikeEdits = true))
    }
}

