package com.tirepressure.wear

import com.tirepressure.wear.data.WatchBikeSnapshot
import com.tirepressure.wear.data.WatchSetupSnapshot
import com.tirepressure.wear.data.WatchSurfacePressure
import com.tirepressure.wear.data.WatchSyncSnapshot
import com.tirepressure.wear.data.nextActiveSurface
import com.tirepressure.wear.data.orderBikesForPicker
import com.tirepressure.wear.data.orderSetupsForPicker
import com.tirepressure.wear.data.resolveActiveBike
import com.tirepressure.wear.data.resolveActiveSetup
import com.tirepressure.wear.data.resolveActiveSurface
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchSyncSnapshotTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun sampleSnapshot(): WatchSyncSnapshot = WatchSyncSnapshot(
        syncedAtEpochMs = 1797415200000L,
        pressureUnitSymbol = "bar",
        accentColorId = "lime",
        accentHex = 0xFFD4FF00,
        languageCode = "en",
        bikes = listOf(
            WatchBikeSnapshot(
                id = "bike-road",
                name = "Canyon Aeroad",
                categoryName = "ROAD",
                isFavorite = true,
                setups = listOf(
                    WatchSetupSnapshot(
                        id = "setup-race",
                        name = "Race 28mm",
                        isDefault = true,
                        rideStyleLabel = "Road",
                        frontTireLabel = "28mm",
                        rearTireLabel = "28mm",
                        surfaces = listOf(
                            WatchSurfacePressure("DRY", "4.44", "4.73", false, false, false, false),
                            WatchSurfacePressure("WET", "4.00", "4.26", false, false, false, false)
                        )
                    ),
                    WatchSetupSnapshot(
                        id = "setup-hookless-alert",
                        name = "Crit 25mm",
                        isDefault = false,
                        rideStyleLabel = "Road",
                        frontTireLabel = "25mm",
                        rearTireLabel = "25mm",
                        surfaces = listOf(
                            WatchSurfacePressure("DRY", "4.82", "5.13", false, true, false, false)
                        )
                    )
                )
            ),
            WatchBikeSnapshot(
                id = "bike-mtb",
                name = "Santa Cruz",
                categoryName = "MTB",
                isFavorite = false,
                setups = listOf(
                    WatchSetupSnapshot(
                        id = "setup-enduro",
                        name = "Enduro 2.4\"",
                        isDefault = true,
                        rideStyleLabel = "Enduro MTB",
                        frontTireLabel = "2.4in",
                        rearTireLabel = "2.4in",
                        surfaces = listOf(
                            WatchSurfacePressure("DRY", "1.75", "1.86", false, false, false, false),
                            WatchSurfacePressure("WET", "1.58", "1.67", false, false, false, false),
                            WatchSurfacePressure("SNOW", "0.88", "0.93", false, false, false, false)
                        )
                    )
                )
            )
        )
    )

    @Test
    fun `snapshot round-trips cleanly through kotlinx serialization`() {
        val original = sampleSnapshot()
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<WatchSyncSnapshot>(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun `active bike and setup resolve to favorite and default when selection missing`() {
        val snapshot = sampleSnapshot()
        assertEquals("bike-road", resolveActiveBike(snapshot, null)?.id)
        assertEquals("bike-road", resolveActiveBike(snapshot, "non-existent")?.id)
        assertEquals("bike-mtb", resolveActiveBike(snapshot, "bike-mtb")?.id)

        val roadBike = resolveActiveBike(snapshot, "bike-road")!!
        assertEquals("setup-race", resolveActiveSetup(roadBike, null)?.id)
        assertEquals("setup-hookless-alert", resolveActiveSetup(roadBike, "setup-hookless-alert")?.id)
    }

    @Test
    fun `surface cycling respects strictly activated surfaces from phone`() {
        val snapshot = sampleSnapshot()
        val roadRace = snapshot.bikes[0].setups[0] // DRY + WET
        assertEquals("WET", nextActiveSurface(roadRace, "DRY")?.conditionName)
        assertEquals("DRY", nextActiveSurface(roadRace, "WET")?.conditionName)

        val critDryOnly = snapshot.bikes[0].setups[1] // DRY only
        assertEquals("DRY", nextActiveSurface(critDryOnly, "DRY")?.conditionName)
        assertEquals("DRY", resolveActiveSurface(critDryOnly, "SNOW")?.conditionName)

        val mtbAll = snapshot.bikes[1].setups[0] // DRY + WET + SNOW
        assertEquals("WET", nextActiveSurface(mtbAll, "DRY")?.conditionName)
        assertEquals("SNOW", nextActiveSurface(mtbAll, "WET")?.conditionName)
        assertEquals("DRY", nextActiveSurface(mtbAll, "SNOW")?.conditionName)
    }

    @Test
    fun `warning flags identify affected wheel accurately`() {
        val snapshot = sampleSnapshot()
        val warningSurface = snapshot.bikes[0].setups[1].surfaces[0]
        assertFalse(warningSurface.hasFrontWarning)
        assertTrue(warningSurface.hasRearWarning)
        assertTrue(warningSurface.hasAnyWarning)
        assertNull(resolveActiveBike(null, null))
    }

    @Test
    fun `orderBikesForPicker pins selected bike first while preserving order of others`() {
        val snapshot = sampleSnapshot()
        val orderedSecond = orderBikesForPicker(snapshot.bikes, "bike-mtb")
        assertEquals(listOf("bike-mtb", "bike-road"), orderedSecond.map { it.id })

        val orderedNull = orderBikesForPicker(snapshot.bikes, null)
        assertEquals(listOf("bike-road", "bike-mtb"), orderedNull.map { it.id })

        val orderedUnknown = orderBikesForPicker(snapshot.bikes, "missing-id")
        assertEquals(listOf("bike-road", "bike-mtb"), orderedUnknown.map { it.id })
    }

    @Test
    fun `orderSetupsForPicker pins selected setup first while preserving order of others`() {
        val setups = sampleSnapshot().bikes[0].setups
        val orderedSecond = orderSetupsForPicker(setups, "setup-hookless-alert")
        assertEquals(listOf("setup-hookless-alert", "setup-race"), orderedSecond.map { it.id })

        val orderedNull = orderSetupsForPicker(setups, null)
        assertEquals(listOf("setup-race", "setup-hookless-alert"), orderedNull.map { it.id })
    }
}
