package com.tirepressure.app.calculator

import com.tirepressure.app.domain.calculator.BertoTirePressureCalculator
import com.tirepressure.app.domain.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

import kotlin.math.abs

class BertoTirePressureCalculatorTest {

    private lateinit var calculator: BertoTirePressureCalculator

    private data class TireTuneBenchmarkCase(
        val label: String,
        val rideStyle: RideStyle,
        val rimType: RimType,
        val diameter: WheelDiameter,
        val bikeWeightKg: Double,
        val tireWidthMm: Double,
        val rimWidthMm: Double,
        val expectedRearMbar: Double
    )

    private fun calculateRearMbar(case: TireTuneBenchmarkCase, riderWeightKg: Double = 75.0): Double {
        val input = PressureCalculationInput(
            riderWeightKg = riderWeightKg,
            bikeWeightKg = case.bikeWeightKg,
            luggageWeightKg = 0.0,
            rideStyle = case.rideStyle,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(widthMm = case.tireWidthMm, casing = TireCasing.STANDARD),
            rearTire = TireConfig(widthMm = case.tireWidthMm, casing = TireCasing.STANDARD),
            frontWheel = WheelConfig(diameter = case.diameter, innerRimWidthMm = case.rimWidthMm, rimType = case.rimType),
            rearWheel = WheelConfig(diameter = case.diameter, innerRimWidthMm = case.rimWidthMm, rimType = case.rimType)
        )
        return calculator.calculate(input).rear.pressureMbar
    }

    @Before
    fun setUp() {
        calculator = BertoTirePressureCalculator()
    }

    /**
     * Cas de référence 1 :
     * Poids utilisateur 65kg, poids vélo 13.9kg, diamètre roues 29 pouces (622mm) avant et arrière,
     * type tubeless crochet, largeur roue 2.4 pouces (60.96mm), largeur intérieure 30mm avant et arrière,
     * tire casing standard.
     * Par temps sec :
     * - Profil XC : 20.7 psi AV / 22.0 psi AR
     * - Profil Enduro : 24.1 psi AV / 25.6 psi AR
     * - Profil Route 700c : 22.9 psi AV / 24.4 psi AR
     */
    @Test
    fun testUserReferenceCase1_XC_Enduro_Road_29Inch_65kgRider_13_9kgBike() {
        val baseInput = PressureCalculationInput(
            riderWeightKg = 65.0,
            bikeWeightKg = 13.9,
            luggageWeightKg = 0.0,
            rideStyle = RideStyle.XC_MTB,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(widthMm = 60.96, casing = TireCasing.STANDARD),
            rearTire = TireConfig(widthMm = 60.96, casing = TireCasing.STANDARD),
            frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 30.0, rimType = RimType.TUBELESS_CROCHET),
            rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 30.0, rimType = RimType.TUBELESS_CROCHET)
        )

        // 1. Profil XC
        val xcResult = calculator.calculate(baseInput)
        assertEquals(20.7, xcResult.front.pressurePsi, 0.1)
        assertEquals(22.0, xcResult.rear.pressurePsi, 0.1)

        // 2. Profil Enduro
        val enduroInput = baseInput.copy(rideStyle = RideStyle.ENDURO_MTB)
        val enduroResult = calculator.calculate(enduroInput)
        assertEquals(24.1, enduroResult.front.pressurePsi, 0.1)
        assertEquals(25.6, enduroResult.rear.pressurePsi, 0.1)

        // 3. Profil Route (700c = DIAMETER_622)
        val roadInput = baseInput.copy(rideStyle = RideStyle.ROAD)
        val roadResult = calculator.calculate(roadInput)
        assertEquals(22.9, roadResult.front.pressurePsi, 0.1)
        assertEquals(24.4, roadResult.rear.pressurePsi, 0.1)
    }

    /**
     * Cas de référence 2 :
     * Poids utilisateur 60.5kg, poids vélo 9.5kg, diamètre roue 650 (650c = 571mm ISO),
     * type tubeless crochet, largeur de roue 35mm, largeur intérieure 22mm, tire casing renforcé.
     * En profil route par temps sec : 48.4 psi AV / 51.5 psi AR.
     */
    @Test
    fun testUserReferenceCase2_Road_650_60_5kgRider_9_5kgBike() {
        val input = PressureCalculationInput(
            riderWeightKg = 60.5,
            bikeWeightKg = 9.5,
            luggageWeightKg = 0.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(widthMm = 35.0, casing = TireCasing.REINFORCED),
            rearTire = TireConfig(widthMm = 35.0, casing = TireCasing.REINFORCED),
            frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_571, innerRimWidthMm = 22.0, rimType = RimType.TUBELESS_CROCHET),
            rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_571, innerRimWidthMm = 22.0, rimType = RimType.TUBELESS_CROCHET)
        )

        val result = calculator.calculate(input)
        assertEquals(48.4, result.front.pressurePsi, 0.1)
        assertEquals(51.5, result.rear.pressurePsi, 0.1)
    }

    /**
     * Cas de référence 3 :
     * Poids utilisateur 60.5kg, poids vélo 14.6kg, diamètre roue 29 pouces (622mm),
     * largeur de pneu 2.4 pouces (60.96mm), tire casing standard, largeur intérieure 30mm,
     * tubeless crochet.
     * Par temps sec en profil XC : 20.2 psi AV / 21.5 psi AR.
     */
    @Test
    fun testUserReferenceCase3_XC_29Inch_60_5kgRider_14_6kgBike() {
        val input = PressureCalculationInput(
            riderWeightKg = 60.5,
            bikeWeightKg = 14.6,
            luggageWeightKg = 0.0,
            rideStyle = RideStyle.XC_MTB,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(widthMm = 60.96, casing = TireCasing.STANDARD),
            rearTire = TireConfig(widthMm = 60.96, casing = TireCasing.STANDARD),
            frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 30.0, rimType = RimType.TUBELESS_CROCHET),
            rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 30.0, rimType = RimType.TUBELESS_CROCHET)
        )

        val result = calculator.calculate(input)
        assertEquals(20.2, result.front.pressurePsi, 0.1)
        assertEquals(21.5, result.rear.pressurePsi, 0.1)
    }

    @Test
    fun testHooklessSafetyLimitTriggered() {
        val input = PressureCalculationInput(
            riderWeightKg = 110.0,
            bikeWeightKg = 12.0,
            luggageWeightKg = 0.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(widthMm = 25.0, casing = TireCasing.STANDARD),
            rearTire = TireConfig(widthMm = 25.0, casing = TireCasing.STANDARD),
            frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE),
            rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE)
        )

        val result = calculator.calculate(input)
        assertTrue("Doit déclencher l'alerte de sécurité Hookless", result.hasHooklessWarning)
        assertTrue(result.rear.isHooklessExceeded)
        assertEquals(5.0, result.rear.hooklessMaxThresholdBar ?: 0.0, 0.01)
    }

    @Test
    fun testSurfaceConditionMultipliers() {
        val dryInput = PressureCalculationInput(
            riderWeightKg = 75.0,
            bikeWeightKg = 8.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(28.0),
            rearTire = TireConfig(28.0),
            frontWheel = WheelConfig(),
            rearWheel = WheelConfig()
        )
        val wetInput = dryInput.copy(surfaceCondition = SurfaceCondition.WET)
        val snowInput = dryInput.copy(surfaceCondition = SurfaceCondition.SNOW)

        val dryResult = calculator.calculate(dryInput)
        val wetResult = calculator.calculate(wetInput)
        val snowResult = calculator.calculate(snowInput)

        // Sur sol mouillé : 90% de la pression sèche
        assertEquals(dryResult.front.pressureMbar * 0.90, wetResult.front.pressureMbar, 0.1)
        assertEquals(dryResult.rear.pressureMbar * 0.90, wetResult.rear.pressureMbar, 0.1)

        // Sur neige / sol glissant : 50% de la pression sèche
        assertEquals(dryResult.front.pressureMbar * 0.50, snowResult.front.pressureMbar, 0.1)
        assertEquals(dryResult.rear.pressureMbar * 0.50, snowResult.rear.pressureMbar, 0.1)
    }

    @Test
    fun testCasingMultipliers() {
        val baseInput = PressureCalculationInput(
            riderWeightKg = 75.0,
            bikeWeightKg = 8.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(28.0, TireCasing.STANDARD),
            rearTire = TireConfig(28.0, TireCasing.STANDARD),
            frontWheel = WheelConfig(),
            rearWheel = WheelConfig()
        )
        val thinInput = baseInput.copy(
            frontTire = TireConfig(28.0, TireCasing.THIN),
            rearTire = TireConfig(28.0, TireCasing.THIN)
        )
        val reinfInput = baseInput.copy(
            frontTire = TireConfig(28.0, TireCasing.REINFORCED),
            rearTire = TireConfig(28.0, TireCasing.REINFORCED)
        )

        val baseRes = calculator.calculate(baseInput)
        val thinRes = calculator.calculate(thinInput)
        val reinfRes = calculator.calculate(reinfInput)

        // Carcasse fine (+2.5%) vs Renforcée (-5%)
        assertEquals(baseRes.rear.pressureMbar * 1.025, thinRes.rear.pressureMbar, 0.1)
        assertEquals(baseRes.rear.pressureMbar * 0.95, reinfRes.rear.pressureMbar, 0.1)
    }

    @Test
    fun testAll40TireTunePresetScenariosWithin3Percent() {
        val scenarios = listOf(
            // Road (bike=6.8, 622, w=25.0, rw=23)
            TireTuneBenchmarkCase("road tubes", RideStyle.ROAD, RimType.TUBES, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 5248.0),
            TireTuneBenchmarkCase("road tubular", RideStyle.ROAD, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 5498.0),
            TireTuneBenchmarkCase("road hooked", RideStyle.ROAD, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 5148.0),
            TireTuneBenchmarkCase("road hookless", RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 4773.0),
            TireTuneBenchmarkCase("road wide_aero", RideStyle.ROAD, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 4998.0),

            // Gravel (bike=9.0, 622, w=38.0, rw=23)
            TireTuneBenchmarkCase("gravel tubes", RideStyle.GRAVEL, RimType.TUBES, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2934.0),
            TireTuneBenchmarkCase("gravel tubular", RideStyle.GRAVEL, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 3074.0),
            TireTuneBenchmarkCase("gravel hooked", RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2878.0),
            TireTuneBenchmarkCase("gravel hookless", RideStyle.GRAVEL, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2669.0),
            TireTuneBenchmarkCase("gravel wide_aero", RideStyle.GRAVEL, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2795.0),

            // Cyclocross (bike=7.7, 622, w=32.0, rw=21)
            TireTuneBenchmarkCase("cyclocross tubes", RideStyle.CYCLOCROSS, RimType.TUBES, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2460.0),
            TireTuneBenchmarkCase("cyclocross tubular", RideStyle.CYCLOCROSS, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2108.0),
            TireTuneBenchmarkCase("cyclocross hooked", RideStyle.CYCLOCROSS, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2413.0),
            TireTuneBenchmarkCase("cyclocross hookless", RideStyle.CYCLOCROSS, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2237.0),
            TireTuneBenchmarkCase("cyclocross wide_aero", RideStyle.CYCLOCROSS, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2343.0),

            // XC MTB (bike=10.9, 622, w=58.42, rw=23)
            TireTuneBenchmarkCase("xc tubes", RideStyle.XC_MTB, RimType.TUBES, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1835.0),
            TireTuneBenchmarkCase("xc tubular", RideStyle.XC_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1922.0),
            TireTuneBenchmarkCase("xc hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1800.0),
            TireTuneBenchmarkCase("xc hookless", RideStyle.XC_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1669.0),
            TireTuneBenchmarkCase("xc wide_aero", RideStyle.XC_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1748.0),

            // Trail MTB (bike=11.8, 622, w=60.96, rw=28)
            TireTuneBenchmarkCase("trail tubes", RideStyle.TRAIL_MTB, RimType.TUBES, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1918.0),
            TireTuneBenchmarkCase("trail tubular", RideStyle.TRAIL_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 2009.0),
            TireTuneBenchmarkCase("trail hooked", RideStyle.TRAIL_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1881.0),
            TireTuneBenchmarkCase("trail hookless", RideStyle.TRAIL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1744.0),
            TireTuneBenchmarkCase("trail wide_aero", RideStyle.TRAIL_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1827.0),

            // Enduro MTB (bike=12.7, 622, w=60.96, rw=30)
            TireTuneBenchmarkCase("enduro tubes", RideStyle.ENDURO_MTB, RimType.TUBES, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1890.0),
            TireTuneBenchmarkCase("enduro tubular", RideStyle.ENDURO_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1980.0),
            TireTuneBenchmarkCase("enduro hooked", RideStyle.ENDURO_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1854.0),
            TireTuneBenchmarkCase("enduro hookless", RideStyle.ENDURO_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1719.0),
            TireTuneBenchmarkCase("enduro wide_aero", RideStyle.ENDURO_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1800.0),

            // Downhill MTB (bike=15.9, 571, w=63.5, rw=30)
            TireTuneBenchmarkCase("downhill tubes", RideStyle.DOWNHILL_MTB, RimType.TUBES, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 2099.0),
            TireTuneBenchmarkCase("downhill tubular", RideStyle.DOWNHILL_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 2199.0),
            TireTuneBenchmarkCase("downhill hooked", RideStyle.DOWNHILL_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 2059.0),
            TireTuneBenchmarkCase("downhill hookless", RideStyle.DOWNHILL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 1909.0),
            TireTuneBenchmarkCase("downhill wide_aero", RideStyle.DOWNHILL_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 1999.0),

            // Fat Bike (bike=18.1, 571, w=97.0, rw=100)
            TireTuneBenchmarkCase("fat tubes", RideStyle.FAT_BIKE, RimType.TUBES, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 907.0),
            TireTuneBenchmarkCase("fat tubular", RideStyle.FAT_BIKE, RimType.TUBULAR, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 950.0),
            TireTuneBenchmarkCase("fat hooked", RideStyle.FAT_BIKE, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 889.0),
            TireTuneBenchmarkCase("fat hookless", RideStyle.FAT_BIKE, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 825.0),
            TireTuneBenchmarkCase("fat wide_aero", RideStyle.FAT_BIKE, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 863.0)
        )

        assertEquals(40, scenarios.size)
        scenarios.forEach { scenario ->
            val actualMbar = calculateRearMbar(scenario)
            val deviationPct = abs(actualMbar / scenario.expectedRearMbar - 1.0) * 100.0
            assertTrue(
                "${scenario.label}: actual=$actualMbar mbar vs TireTune=${scenario.expectedRearMbar} mbar (dev=${"%.3f".format(deviationPct)}%)",
                deviationPct <= 3.0
            )
        }
    }

    @Test
    fun testTireTuneWorstCaseAndBoundaryScenariosWithin3Percent() {
        val boundaryScenarios = listOf(
            // Road > 40 mm & 21.5 mm
            TireTuneBenchmarkCase("road 40.0mm hooked", RideStyle.ROAD, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 6.8, 40.0, 23.0, 2944.0),
            TireTuneBenchmarkCase("road 40.5mm hooked", RideStyle.ROAD, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 6.8, 40.5, 23.0, 2894.0),
            TireTuneBenchmarkCase("road 50.0mm hookless", RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 6.8, 50.0, 46.0, 1607.0),
            TireTuneBenchmarkCase("road 50.0mm wide_aero", RideStyle.ROAD, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_571, 6.8, 50.0, 48.0, 1827.0),
            TireTuneBenchmarkCase("road 21.5mm hooked", RideStyle.ROAD, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_571, 6.8, 21.5, 13.0, 8489.0),

            // Gravel 21.5 mm
            TireTuneBenchmarkCase("gravel 21.5mm hooked", RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_571, 9.0, 21.5, 13.0, 7732.0),
            TireTuneBenchmarkCase("gravel 21.5mm wide_aero", RideStyle.GRAVEL, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_571, 9.0, 21.5, 13.0, 7507.0),

            // Cyclocross extremes
            TireTuneBenchmarkCase("cx 50.0mm tubular", RideStyle.CYCLOCROSS, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 7.7, 50.0, 49.0, 887.0),
            TireTuneBenchmarkCase("cx 33.0mm hooked", RideStyle.CYCLOCROSS, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 7.7, 33.0, 21.0, 2313.0),

            // MTB step transitions & 113.0 mm former gap
            TireTuneBenchmarkCase("xc 50.0mm hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 50.0, 25.0, 1986.0),
            TireTuneBenchmarkCase("xc 57.0mm hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 57.0, 30.0, 1573.0),
            TireTuneBenchmarkCase("xc 57.5mm hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 57.5, 30.0, 1715.0),
            TireTuneBenchmarkCase("xc 71.0mm hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 71.0, 30.0, 1370.0),
            TireTuneBenchmarkCase("xc 71.5mm hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 71.5, 30.0, 1825.0),
            TireTuneBenchmarkCase("xc 113.0mm hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_559, 10.9, 113.0, 13.0, 1136.0),
            TireTuneBenchmarkCase("xc 113.0mm wide_aero", RideStyle.XC_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_559, 10.9, 113.0, 13.0, 1103.0),
            TireTuneBenchmarkCase("trail 61.0mm hooked", RideStyle.TRAIL_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 11.8, 61.0, 28.0, 1880.0),
            TireTuneBenchmarkCase("trail 113.0mm wide_aero", RideStyle.TRAIL_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_559, 11.8, 113.0, 13.0, 1293.0),
            TireTuneBenchmarkCase("enduro 61.0mm hooked", RideStyle.ENDURO_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 12.7, 61.0, 30.0, 1852.0),
            TireTuneBenchmarkCase("enduro 113.0mm hooked", RideStyle.ENDURO_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_559, 12.7, 113.0, 13.0, 1338.0),
            TireTuneBenchmarkCase("downhill 113.0mm wide_aero", RideStyle.DOWNHILL_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_559, 15.9, 113.0, 13.0, 1384.0),
            TireTuneBenchmarkCase("fat 113.0mm hooked", RideStyle.FAT_BIKE, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_559, 18.1, 113.0, 13.0, 1311.0),
            TireTuneBenchmarkCase("fat 113.0mm wide_aero", RideStyle.FAT_BIKE, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_559, 18.1, 113.0, 13.0, 1273.0),
            TireTuneBenchmarkCase("fat 127.0mm hookless", RideStyle.FAT_BIKE, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_571, 18.1, 127.0, 110.0, 556.0)
        )

        boundaryScenarios.forEach { scenario ->
            val actualMbar = calculateRearMbar(scenario)
            val deviationPct = abs(actualMbar / scenario.expectedRearMbar - 1.0) * 100.0
            assertTrue(
                "${scenario.label}: actual=$actualMbar mbar vs TireTune=${scenario.expectedRearMbar} mbar (dev=${"%.3f".format(deviationPct)}%)",
                deviationPct <= 3.0
            )
        }
    }

    @Test
    fun testWeightInvarianceAcross40To150Kg() {
        val bikeKg = 8.0
        val baseWeightFactor = 1.0 + (2.2 * (75.0 + bikeKg) - 180.0) * 0.0025
        val baseInput = PressureCalculationInput(
            riderWeightKg = 75.0,
            bikeWeightKg = bikeKg,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(28.0),
            rearTire = TireConfig(28.0),
            frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_CROCHET),
            rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_CROCHET)
        )
        val baseResult = calculator.calculate(baseInput)

        listOf(40.0, 75.0, 110.0, 150.0).forEach { riderKg ->
            val result = calculator.calculate(baseInput.copy(riderWeightKg = riderKg))
            val expectedWeightFactor = 1.0 + (2.2 * (riderKg + bikeKg) - 180.0) * 0.0025
            val expectedRearMbar = baseResult.rear.pressureMbar * (expectedWeightFactor / baseWeightFactor)
            assertEquals("Rear scaling at ${riderKg}kg", expectedRearMbar, result.rear.pressureMbar, 0.01)
            assertEquals("Front/rear 0.94 split at ${riderKg}kg", result.rear.pressureMbar * 0.94, result.front.pressureMbar, 0.01)
        }
    }

    @Test
    fun testReferenceRimWidthHasNoGapsAndIsMonotonic() {
        var previousRef = 0.0
        var width = 18.0
        while (width <= 140.0) {
            val refRim = BertoTirePressureCalculator.getReferenceRimWidth(width)
            assertTrue("Reference rim at ${width}mm ($refRim) must be monotonic >= $previousRef", refRim >= previousRef)
            previousRef = refRim
            width += 0.5
        }

        assertEquals(17.0, BertoTirePressureCalculator.getReferenceRimWidth(21.5), 0.01)
        assertEquals(35.0, BertoTirePressureCalculator.getReferenceRimWidth(57.5), 0.01)
        assertEquals(76.0, BertoTirePressureCalculator.getReferenceRimWidth(71.5), 0.01)
        assertEquals(94.0, BertoTirePressureCalculator.getReferenceRimWidth(113.0), 0.01)
        assertEquals(94.0, BertoTirePressureCalculator.getReferenceRimWidth(113.5), 0.01)
        assertEquals(94.0, BertoTirePressureCalculator.getReferenceRimWidth(135.0), 0.01)
    }

    @Test
    fun testHooklessSafetyLimitsHaveNoGapsAndTriggerAtThreshold() {
        val widthsToCheck = buildList {
            var w = 18.0
            while (w <= 140.0) {
                add(w)
                w += 0.5
            }
            add(69.85) // 2.75"
        }

        listOf(RimType.TUBELESS_STRAIGHT_SIDE, RimType.WIDE_AERO_HOOKLESS).forEach { hooklessRim ->
            widthsToCheck.forEach { tireWidth ->
                val result = calculator.calculate(
                    PressureCalculationInput(
                        riderWeightKg = 75.0,
                        bikeWeightKg = 9.0,
                        rideStyle = RideStyle.GRAVEL,
                        surfaceCondition = SurfaceCondition.DRY,
                        frontTire = TireConfig(widthMm = tireWidth),
                        rearTire = TireConfig(widthMm = tireWidth),
                        frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = hooklessRim),
                        rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = hooklessRim)
                    )
                )
                assertNotNull("Missing hookless limit for $hooklessRim at ${tireWidth}mm", result.front.hooklessMaxThresholdBar)
                assertNotNull("Missing hookless limit for $hooklessRim at ${tireWidth}mm", result.rear.hooklessMaxThresholdBar)
            }
        }

        // Verify exact ETRTO & upper breakpoint ceilings (in bar)
        assertEquals(5.5, BertoTirePressureCalculator.getHooklessMaxPressureMbar(24.5) / 1000.0, 0.001)
        assertEquals(5.0, BertoTirePressureCalculator.getHooklessMaxPressureMbar(25.0) / 1000.0, 0.001)
        assertEquals(5.0, BertoTirePressureCalculator.getHooklessMaxPressureMbar(29.5) / 1000.0, 0.001)
        assertEquals(2.5, BertoTirePressureCalculator.getHooklessMaxPressureMbar(64.5) / 1000.0, 0.001)
        assertEquals(2.0, BertoTirePressureCalculator.getHooklessMaxPressureMbar(65.0) / 1000.0, 0.001)
        assertEquals(2.0, BertoTirePressureCalculator.getHooklessMaxPressureMbar(69.85) / 1000.0, 0.001)
        assertEquals(2.0, BertoTirePressureCalculator.getHooklessMaxPressureMbar(74.5) / 1000.0, 0.001)
        assertEquals(1.5, BertoTirePressureCalculator.getHooklessMaxPressureMbar(75.0) / 1000.0, 0.001)
        assertEquals(1.5, BertoTirePressureCalculator.getHooklessMaxPressureMbar(127.0) / 1000.0, 0.001)

        // Verify warning triggers on fractional widths (e.g. 24.5 mm / 5.5 bar, 29.5 mm / 5.0 bar) when pressure >= threshold
        val highPressureInput = PressureCalculationInput(
            riderWeightKg = 115.0,
            bikeWeightKg = 10.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(widthMm = 29.5),
            rearTire = TireConfig(widthMm = 29.5),
            frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE),
            rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE)
        )
        val highResult = calculator.calculate(highPressureInput)
        assertEquals(5.0, highResult.rear.hooklessMaxThresholdBar ?: 0.0, 0.001)
        assertTrue("29.5 mm tire above 5.0 bar must trigger hookless warning", highResult.rear.pressureMbar >= 5000.0 && highResult.hasHooklessWarning)
    }
}
