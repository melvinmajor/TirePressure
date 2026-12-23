package com.tirepressure.wear

import com.tirepressure.wear.data.RelativeSyncBucket
import com.tirepressure.wear.data.WatchBikeSnapshot
import com.tirepressure.wear.data.WatchSetupSnapshot
import com.tirepressure.wear.data.WatchSurfacePressure
import com.tirepressure.wear.data.WatchSyncSnapshot
import com.tirepressure.wear.data.WearAccentOption
import com.tirepressure.wear.data.computeRelativeSyncBucket
import com.tirepressure.wear.data.nextActiveSurface
import com.tirepressure.wear.data.orderBikesForPicker
import com.tirepressure.wear.data.orderSetupsForPicker
import com.tirepressure.wear.data.resolveActiveBike
import com.tirepressure.wear.data.resolveActiveSetup
import com.tirepressure.wear.data.resolveActiveSurface
import com.tirepressure.wear.data.resolveEffectiveAccentHex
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
        val original = sampleSnapshot().copy(phoneAppVersion = "1.5.1.0")
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<WatchSyncSnapshot>(encoded)
        assertEquals(original, decoded)
        assertEquals("1.5.1.0", decoded.phoneAppVersion)

        // Backward compatibility: older phone snapshots without phoneAppVersion decode with null
        val legacyJson = """{"schemaVersion":1,"syncedAtEpochMs":1797415200000,"pressureUnitSymbol":"bar","accentColorId":"lime","accentHex":14024448,"languageCode":"en","bikes":[]}"""
        val legacyDecoded = json.decodeFromString<WatchSyncSnapshot>(legacyJson)
        assertNull(legacyDecoded.phoneAppVersion)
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

    @Test
    fun `resolveEffectiveAccentHex prefers watch override over phone accent`() {
        assertEquals(0xFF38BDF8L, resolveEffectiveAccentHex(0xFFD4FF00L, "blue"))
        assertEquals(0xFFD4FF00L, resolveEffectiveAccentHex(0xFFD4FF00L, null))
        assertEquals(0xFFFB923CL, resolveEffectiveAccentHex(0xFFFB923CL, ""))
        assertEquals(0xFF34D399L, resolveEffectiveAccentHex(0xFF34D399L, "unknown-color"))
        assertEquals(WearAccentOption.ELECTRIC_LIME.hex, resolveEffectiveAccentHex(null, null))
        assertEquals(WearAccentOption.PURPLE.hex, resolveEffectiveAccentHex(null, "purple"))
        assertEquals(WearAccentOption.MONOCHROME.hex, resolveEffectiveAccentHex(0xFFD4FF00L, "monochrome"))
    }

    @Test
    fun `computeRelativeSyncBucket classifies elapsed intervals accurately`() {
        val base = 1_765_800_000_000L
        assertEquals(RelativeSyncBucket.JustNow, computeRelativeSyncBucket(base, base))
        assertEquals(RelativeSyncBucket.JustNow, computeRelativeSyncBucket(base, base - 5_000L))
        assertEquals(RelativeSyncBucket.JustNow, computeRelativeSyncBucket(base, base + 59_999L))
        assertEquals(RelativeSyncBucket.Minutes(2), computeRelativeSyncBucket(base, base + 120_000L))
        assertEquals(RelativeSyncBucket.Minutes(59), computeRelativeSyncBucket(base, base + 59 * 60_000L))
        assertEquals(RelativeSyncBucket.Hours(3), computeRelativeSyncBucket(base, base + 3 * 3_600_000L))
        assertEquals(RelativeSyncBucket.Hours(23), computeRelativeSyncBucket(base, base + 23 * 3_600_000L))
        assertEquals(RelativeSyncBucket.Days(2), computeRelativeSyncBucket(base, base + 2 * 86_400_000L))
        assertEquals(RelativeSyncBucket.ExactDate, computeRelativeSyncBucket(base, base + 7 * 86_400_000L))
    }
}
