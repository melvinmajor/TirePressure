package com.tirepressure.app.shortcut

import com.tirepressure.app.domain.model.BikeCategory
import com.tirepressure.app.domain.model.BikeProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppShortcutPlannerTest {

    private val bikeA = BikeProfile(id = "a", name = "Road", category = BikeCategory.ROAD, isDefault = false)
    private val bikeB = BikeProfile(id = "b", name = "Gravel Fav", category = BikeCategory.GRAVEL, isDefault = true)
    private val bikeC = BikeProfile(id = "c", name = "MTB", category = BikeCategory.MTB, isDefault = false)

    @Test
    fun `phone shortcuts never expose workshop mode and rank favorite bike first`() {
        val emptySpecs = AppShortcutPlanner.buildShortcutSpecs(emptyList(), supportsWorkshopMode = false)
        assertEquals(listOf(AppShortcutActions.OVERVIEW_COMPACT, AppShortcutActions.OVERVIEW_DETAILED), emptySpecs.map { it.action })

        val oneBikeSpecs = AppShortcutPlanner.buildShortcutSpecs(listOf(bikeA), supportsWorkshopMode = false)
        assertEquals(listOf(AppShortcutActions.FOCUS_BIKE, AppShortcutActions.OVERVIEW_COMPACT, AppShortcutActions.OVERVIEW_DETAILED), oneBikeSpecs.map { it.action })
        assertFalse(oneBikeSpecs.any { it.action == AppShortcutActions.WORKSHOP })

        val multiSpecs = AppShortcutPlanner.buildShortcutSpecs(listOf(bikeA, bikeB, bikeC), supportsWorkshopMode = false)
        assertEquals(4, multiSpecs.size)
        assertEquals(listOf("b", "a"), multiSpecs.take(2).map { it.bikeId })
        assertEquals(listOf(AppShortcutActions.FOCUS_BIKE, AppShortcutActions.FOCUS_BIKE, AppShortcutActions.OVERVIEW_COMPACT, AppShortcutActions.OVERVIEW_DETAILED), multiSpecs.map { it.action })
    }

    @Test
    fun `tablet and foldable shortcuts place workshop mode in slot 2 alongside primary bike and view modes`() {
        val emptySpecs = AppShortcutPlanner.buildShortcutSpecs(emptyList(), supportsWorkshopMode = true)
        assertEquals(listOf(AppShortcutActions.OVERVIEW_COMPACT, AppShortcutActions.OVERVIEW_DETAILED), emptySpecs.map { it.action })

        val multiSpecs = AppShortcutPlanner.buildShortcutSpecs(listOf(bikeA, bikeB, bikeC), supportsWorkshopMode = true)
        assertEquals(4, multiSpecs.size)
        assertEquals("b", multiSpecs[0].bikeId)
        assertEquals(AppShortcutActions.WORKSHOP, multiSpecs[1].action)
        assertEquals(AppShortcutActions.OVERVIEW_COMPACT, multiSpecs[2].action)
        assertEquals(AppShortcutActions.OVERVIEW_DETAILED, multiSpecs[3].action)
        assertTrue(multiSpecs.map { it.rank } == listOf(0, 1, 2, 3))
    }
}
