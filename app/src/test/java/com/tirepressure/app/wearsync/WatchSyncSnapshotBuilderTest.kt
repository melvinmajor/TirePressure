package com.tirepressure.app.wearsync

import com.tirepressure.app.core.model.AppAccentColor
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.model.BikeCategory
import com.tirepressure.app.domain.model.BikeProfile
import com.tirepressure.app.domain.model.RimType
import com.tirepressure.app.domain.model.TireCasing
import com.tirepressure.app.domain.model.TireConfig
import com.tirepressure.app.domain.model.WheelConfig
import com.tirepressure.app.domain.model.WheelDiameter
import com.tirepressure.app.domain.model.WheelSetup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WatchSyncSnapshotBuilderTest {

    private val calculator = PneumaticTirePressureCalculator()

    @Test
    fun `builder pins favorite bikes and default setups first and respects active surfaces`() {
        val bikes = listOf(
            BikeProfile(
                id = "b1",
                name = "Winter Gravel",
                category = BikeCategory.GRAVEL,
                bikeWeightKg = 9.5,
                isDefault = false,
                setups = listOf(
                    WheelSetup(
                        id = "s-wet",
                        name = "Wet 42mm",
                        isDefault = false,
                        frontTire = TireConfig(42.0, TireCasing.REINFORCED),
                        rearTire = TireConfig(42.0, TireCasing.REINFORCED),
                        frontWheel = WheelConfig(WheelDiameter.DIAMETER_622, 25.0, RimType.TUBELESS_STRAIGHT_SIDE),
                        rearWheel = WheelConfig(WheelDiameter.DIAMETER_622, 25.0, RimType.TUBELESS_STRAIGHT_SIDE),
                        showWet = true,
                        showSnow = false
                    ),
                    WheelSetup(
                        id = "s-default",
                        name = "Dry 38mm",
                        isDefault = true,
                        frontTire = TireConfig(38.0),
                        rearTire = TireConfig(38.0),
                        frontWheel = WheelConfig(WheelDiameter.DIAMETER_622, 23.0, RimType.TUBELESS_CROCHET),
                        rearWheel = WheelConfig(WheelDiameter.DIAMETER_622, 23.0, RimType.TUBELESS_CROCHET),
                        showWet = false,
                        showSnow = false
                    )
                )
            ),
            BikeProfile(
                id = "b2",
                name = "Race Bike",
                category = BikeCategory.ROAD,
                bikeWeightKg = 7.2,
                isDefault = true,
                setups = listOf(
                    WheelSetup(
                        id = "s-road",
                        name = "Hookless 25mm",
                        isDefault = true,
                        frontTire = TireConfig(25.0),
                        rearTire = TireConfig(25.0),
                        frontWheel = WheelConfig(WheelDiameter.DIAMETER_622, 21.0, RimType.TUBELESS_STRAIGHT_SIDE),
                        rearWheel = WheelConfig(WheelDiameter.DIAMETER_622, 21.0, RimType.TUBELESS_STRAIGHT_SIDE),
                        showWet = true,
                        showSnow = true
                    )
                )
            )
        )

        val snapshot = buildWatchSyncSnapshot(
            bikes = bikes,
            riderWeightKg = 110.0,
            pressureUnit = PressureUnit.BAR,
            accentColor = AppAccentColor.LIGHT_BLUE,
            languageCode = "en",
            showWetGlobal = true,
            showSnowGlobal = false,
            calculator = calculator,
            rideStyleLabelResolver = { it.displayName },
            syncedAtEpochMs = 12345L
        )

        // Favorite bike pinned first
        assertEquals(listOf("b2", "b1"), snapshot.bikes.map { it.id })
        assertEquals("bar", snapshot.pressureUnitSymbol)
        assertEquals("blue", snapshot.accentColorId)
        assertEquals(com.tirepressure.app.BuildConfig.VERSION_NAME, snapshot.phoneAppVersion)

        // Global showSnow = false must suppress SNOW even when setup.showSnow = true
        val raceSetup = snapshot.bikes[0].setups[0]
        assertEquals(listOf("DRY", "WET"), raceSetup.surfaces.map { it.conditionName })
        // Heavy rider on 25 mm hookless must cap at 5.00 bar AND propagate hookless warning on DRY
        assertTrue(raceSetup.surfaces[0].rearHooklessWarning)
        assertEquals("5.00", raceSetup.surfaces[0].rearFormatted)

        // Second bike's default setup pinned first with DRY only
        val gravelBike = snapshot.bikes[1]
        assertEquals(listOf("s-default", "s-wet"), gravelBike.setups.map { it.id })
        assertEquals(listOf("DRY"), gravelBike.setups[0].surfaces.map { it.conditionName })
        assertFalse(gravelBike.setups[0].surfaces[0].frontHooklessWarning)
        assertEquals(listOf("DRY", "WET"), gravelBike.setups[1].surfaces.map { it.conditionName })
    }

    @Test
    fun `builder applies pressure bias and propagates sidewall warnings`() {
        val neutralBike = BikeProfile(
            id = "b-bias",
            name = "Gravel",
            category = BikeCategory.GRAVEL,
            bikeWeightKg = 9.0,
            setups = listOf(
                WheelSetup(
                    id = "s1",
                    name = "Base",
                    isDefault = true,
                    frontTire = TireConfig(40.0, maxPressureBar = 2.0),
                    rearTire = TireConfig(40.0, maxPressureBar = 2.0),
                    frontWheel = WheelConfig(WheelDiameter.DIAMETER_622, 23.0, RimType.TUBELESS_CROCHET),
                    rearWheel = WheelConfig(WheelDiameter.DIAMETER_622, 23.0, RimType.TUBELESS_CROCHET),
                    pressureBiasPercent = 10
                )
            )
        )
        val snapshot = buildWatchSyncSnapshot(
            bikes = listOf(neutralBike),
            riderWeightKg = 80.0,
            pressureUnit = PressureUnit.BAR,
            accentColor = AppAccentColor.ELECTRIC_LIME,
            languageCode = "en",
            showWetGlobal = false,
            showSnowGlobal = false,
            calculator = calculator,
            rideStyleLabelResolver = { it.displayName },
            syncedAtEpochMs = 999L
        )
        val dry = snapshot.bikes[0].setups[0].surfaces[0]
        assertTrue(dry.frontSidewallWarning)
        assertTrue(dry.rearSidewallWarning)
        assertEquals("2.00", dry.rearFormatted)
    }
}
