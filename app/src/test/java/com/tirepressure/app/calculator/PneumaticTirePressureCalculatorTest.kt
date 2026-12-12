package com.tirepressure.app.calculator

import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.math.abs
import kotlin.math.pow

class PneumaticTirePressureCalculatorTest {

    private lateinit var calculator: PneumaticTirePressureCalculator

    private data class PresetBenchmarkCase(
        val label: String,
        val rideStyle: RideStyle,
        val rimType: RimType,
        val diameter: WheelDiameter,
        val bikeWeightKg: Double,
        val tireWidthMm: Double,
        val rimWidthMm: Double,
        val targetRearMbar: Double
    )

    private fun buildUniformInput(
        rideStyle: RideStyle,
        rimType: RimType,
        diameter: WheelDiameter = WheelDiameter.DIAMETER_622,
        riderWeightKg: Double = 75.0,
        bikeWeightKg: Double = 8.0,
        luggageWeightKg: Double = 0.0,
        tireWidthMm: Double,
        rimWidthMm: Double,
        casing: TireCasing = TireCasing.STANDARD,
        surface: SurfaceCondition = SurfaceCondition.DRY
    ): PressureCalculationInput {
        return PressureCalculationInput(
            riderWeightKg = riderWeightKg,
            bikeWeightKg = bikeWeightKg,
            luggageWeightKg = luggageWeightKg,
            rideStyle = rideStyle,
            surfaceCondition = surface,
            frontTire = TireConfig(widthMm = tireWidthMm, casing = casing),
            rearTire = TireConfig(widthMm = tireWidthMm, casing = casing),
            frontWheel = WheelConfig(diameter = diameter, innerRimWidthMm = rimWidthMm, rimType = rimType),
            rearWheel = WheelConfig(diameter = diameter, innerRimWidthMm = rimWidthMm, rimType = rimType)
        )
    }

    @Before
    fun setUp() {
        calculator = PneumaticTirePressureCalculator()
    }

    @Test
    fun testAll40RealisticStyleByRimPresetsWithin3_5Percent() {
        val scenarios = listOf(
            // Road (bike=6.8, 700c/622, 25 mm, 23 mm rim)
            PresetBenchmarkCase("road tubes", RideStyle.ROAD, RimType.TUBES, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 5248.0),
            PresetBenchmarkCase("road tubular", RideStyle.ROAD, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 5498.0),
            PresetBenchmarkCase("road hooked", RideStyle.ROAD, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 5148.0),
            PresetBenchmarkCase("road hookless", RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 4773.0),
            PresetBenchmarkCase("road wide_aero", RideStyle.ROAD, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 6.8, 25.0, 23.0, 4998.0),

            // Gravel (bike=9.0, 700c/622, 38 mm, 23 mm rim)
            PresetBenchmarkCase("gravel tubes", RideStyle.GRAVEL, RimType.TUBES, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2934.0),
            PresetBenchmarkCase("gravel tubular", RideStyle.GRAVEL, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 3074.0),
            PresetBenchmarkCase("gravel hooked", RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2878.0),
            PresetBenchmarkCase("gravel hookless", RideStyle.GRAVEL, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2669.0),
            PresetBenchmarkCase("gravel wide_aero", RideStyle.GRAVEL, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 9.0, 38.0, 23.0, 2795.0),

            // Cyclocross (bike=7.7, 700c/622, 32 mm, 21 mm rim)
            PresetBenchmarkCase("cyclocross tubes", RideStyle.CYCLOCROSS, RimType.TUBES, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2460.0),
            PresetBenchmarkCase("cyclocross tubular", RideStyle.CYCLOCROSS, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2108.0),
            PresetBenchmarkCase("cyclocross hooked", RideStyle.CYCLOCROSS, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2413.0),
            PresetBenchmarkCase("cyclocross hookless", RideStyle.CYCLOCROSS, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2237.0),
            PresetBenchmarkCase("cyclocross wide_aero", RideStyle.CYCLOCROSS, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 7.7, 32.0, 21.0, 2343.0),

            // XC MTB (bike=10.9, 29"/622, 2.3"/58.42 mm, 23 mm rim)
            PresetBenchmarkCase("xc tubes", RideStyle.XC_MTB, RimType.TUBES, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1835.0),
            PresetBenchmarkCase("xc tubular", RideStyle.XC_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1922.0),
            PresetBenchmarkCase("xc hooked", RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1800.0),
            PresetBenchmarkCase("xc hookless", RideStyle.XC_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1669.0),
            PresetBenchmarkCase("xc wide_aero", RideStyle.XC_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 10.9, 58.42, 23.0, 1748.0),

            // Trail MTB (bike=11.8, 29"/622, 2.4"/60.96 mm, 28 mm rim)
            PresetBenchmarkCase("trail tubes", RideStyle.TRAIL_MTB, RimType.TUBES, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1918.0),
            PresetBenchmarkCase("trail tubular", RideStyle.TRAIL_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 2009.0),
            PresetBenchmarkCase("trail hooked", RideStyle.TRAIL_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1881.0),
            PresetBenchmarkCase("trail hookless", RideStyle.TRAIL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1744.0),
            PresetBenchmarkCase("trail wide_aero", RideStyle.TRAIL_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 11.8, 60.96, 28.0, 1827.0),

            // Enduro MTB (bike=12.7, 29"/622, 2.4"/60.96 mm, 30 mm rim)
            PresetBenchmarkCase("enduro tubes", RideStyle.ENDURO_MTB, RimType.TUBES, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1890.0),
            PresetBenchmarkCase("enduro tubular", RideStyle.ENDURO_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1980.0),
            PresetBenchmarkCase("enduro hooked", RideStyle.ENDURO_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1854.0),
            PresetBenchmarkCase("enduro hookless", RideStyle.ENDURO_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1719.0),
            PresetBenchmarkCase("enduro wide_aero", RideStyle.ENDURO_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_622, 12.7, 60.96, 30.0, 1800.0),

            // Downhill MTB (bike=15.9, 571 mm, 2.5"/63.5 mm, 30 mm rim)
            PresetBenchmarkCase("downhill tubes", RideStyle.DOWNHILL_MTB, RimType.TUBES, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 2099.0),
            PresetBenchmarkCase("downhill tubular", RideStyle.DOWNHILL_MTB, RimType.TUBULAR, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 2199.0),
            PresetBenchmarkCase("downhill hooked", RideStyle.DOWNHILL_MTB, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 2059.0),
            PresetBenchmarkCase("downhill hookless", RideStyle.DOWNHILL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 1909.0),
            PresetBenchmarkCase("downhill wide_aero", RideStyle.DOWNHILL_MTB, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_571, 15.9, 63.5, 30.0, 1999.0),

            // Fat Bike (bike=18.1, 571 mm, 3.8"/97.0 mm, 100 mm rim)
            PresetBenchmarkCase("fat tubes", RideStyle.FAT_BIKE, RimType.TUBES, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 907.0),
            PresetBenchmarkCase("fat tubular", RideStyle.FAT_BIKE, RimType.TUBULAR, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 950.0),
            PresetBenchmarkCase("fat hooked", RideStyle.FAT_BIKE, RimType.TUBELESS_CROCHET, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 889.0),
            PresetBenchmarkCase("fat hookless", RideStyle.FAT_BIKE, RimType.TUBELESS_STRAIGHT_SIDE, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 825.0),
            PresetBenchmarkCase("fat wide_aero", RideStyle.FAT_BIKE, RimType.WIDE_AERO_HOOKLESS, WheelDiameter.DIAMETER_571, 18.1, 97.0, 100.0, 863.0)
        )

        assertEquals(40, scenarios.size)
        scenarios.forEach { scenario ->
            val result = calculator.calculate(
                buildUniformInput(
                    rideStyle = scenario.rideStyle,
                    rimType = scenario.rimType,
                    diameter = scenario.diameter,
                    riderWeightKg = 75.0,
                    bikeWeightKg = scenario.bikeWeightKg,
                    tireWidthMm = scenario.tireWidthMm,
                    rimWidthMm = scenario.rimWidthMm
                )
            )
            val deviationPct = abs(result.rear.pressureMbar / scenario.targetRearMbar - 1.0) * 100.0
            assertTrue(
                "${scenario.label}: actual=${result.rear.pressureMbar} mbar vs target=${scenario.targetRearMbar} mbar (dev=${"%.2f".format(deviationPct)}%)",
                deviationPct <= 3.5
            )
            assertEquals(result.rear.pressureMbar * 0.94, result.front.pressureMbar, 0.01)
        }
    }

    @Test
    fun testUserReferenceSetupsAcrossDisciplines() {
        // 1. 65 kg rider, 13.9 kg bike, 29" (622 mm), 2.4" (60.96 mm), 30 mm hooked rim
        val xcInput = buildUniformInput(
            rideStyle = RideStyle.XC_MTB,
            rimType = RimType.TUBELESS_CROCHET,
            riderWeightKg = 65.0,
            bikeWeightKg = 13.9,
            tireWidthMm = 60.96,
            rimWidthMm = 30.0
        )
        val xcResult = calculator.calculate(xcInput)
        assertEquals(20.7, xcResult.front.pressurePsi, 0.2)
        assertEquals(22.0, xcResult.rear.pressurePsi, 0.2)

        val enduroResult = calculator.calculate(xcInput.copy(rideStyle = RideStyle.ENDURO_MTB))
        assertEquals(24.1, enduroResult.front.pressurePsi, 0.2)
        assertEquals(25.7, enduroResult.rear.pressurePsi, 0.2)

        val roadWideResult = calculator.calculate(xcInput.copy(rideStyle = RideStyle.ROAD))
        assertEquals(23.0, roadWideResult.front.pressurePsi, 0.2)
        assertEquals(24.5, roadWideResult.rear.pressurePsi, 0.2)

        // 2. 60.5 kg rider, 9.5 kg bike, 650c (571 mm), 35 mm reinforced tire, 22 mm hooked rim
        val road650cResult = calculator.calculate(
            buildUniformInput(
                rideStyle = RideStyle.ROAD,
                rimType = RimType.TUBELESS_CROCHET,
                diameter = WheelDiameter.DIAMETER_571,
                riderWeightKg = 60.5,
                bikeWeightKg = 9.5,
                tireWidthMm = 35.0,
                rimWidthMm = 22.0,
                casing = TireCasing.REINFORCED
            )
        )
        assertEquals(47.6, road650cResult.front.pressurePsi, 0.2)
        assertEquals(50.6, road650cResult.rear.pressurePsi, 0.2)

        // 3. 60.5 kg rider, 14.6 kg bike, 29" (622 mm), 2.4" (60.96 mm), 30 mm hooked rim
        val xcCase3Result = calculator.calculate(
            buildUniformInput(
                rideStyle = RideStyle.XC_MTB,
                rimType = RimType.TUBELESS_CROCHET,
                riderWeightKg = 60.5,
                bikeWeightKg = 14.6,
                tireWidthMm = 60.96,
                rimWidthMm = 30.0
            )
        )
        assertEquals(20.2, xcCase3Result.front.pressurePsi, 0.2)
        assertEquals(21.5, xcCase3Result.rear.pressurePsi, 0.2)
    }

    @Test
    fun testEverydayRealWorldCyclistProfiles() {
        // Road 28 mm / 21 mm hooked (75 kg + 7.5 kg bike)
        val road28 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, riderWeightKg = 75.0, bikeWeightKg = 7.5, tireWidthMm = 28.0, rimWidthMm = 21.0)
        )
        assertEquals(4.44, road28.front.pressureBar, 0.03)
        assertEquals(4.73, road28.rear.pressureBar, 0.03)
        assertFalse(road28.hasHooklessWarning)
        assertFalse(road28.hasCompatibilityWarning)

        // Endurance Road 32 mm / 23 mm hookless (80 kg + 8.0 kg bike)
        val road32 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 80.0, bikeWeightKg = 8.0, tireWidthMm = 32.0, rimWidthMm = 23.0)
        )
        assertEquals(3.55, road32.front.pressureBar, 0.03)
        assertEquals(3.78, road32.rear.pressureBar, 0.03)
        assertFalse(road32.hasHooklessWarning)

        // Gravel 42 mm / 25 mm hookless (78 kg + 9.5 kg bike)
        val gravel42 = calculator.calculate(
            buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 78.0, bikeWeightKg = 9.5, tireWidthMm = 42.0, rimWidthMm = 25.0)
        )
        assertEquals(2.22, gravel42.front.pressureBar, 0.03)
        assertEquals(2.36, gravel42.rear.pressureBar, 0.03)
        assertFalse(gravel42.hasHooklessWarning)

        // Cyclocross 33 mm / 21 mm tubular (72 kg + 7.8 kg bike)
        val cx33 = calculator.calculate(
            buildUniformInput(RideStyle.CYCLOCROSS, RimType.TUBULAR, riderWeightKg = 72.0, bikeWeightKg = 7.8, tireWidthMm = 33.0, rimWidthMm = 21.0)
        )
        assertEquals(1.90, cx33.front.pressureBar, 0.03)
        assertEquals(2.02, cx33.rear.pressureBar, 0.03)

        // Commuter 40 mm / 21 mm tubes + 8 kg panniers (75 kg + 14 kg + 8 kg)
        val commuteLoaded = calculator.calculate(
            buildUniformInput(
                RideStyle.COMMUTE, RimType.TUBES,
                riderWeightKg = 75.0, bikeWeightKg = 14.0, luggageWeightKg = 8.0,
                tireWidthMm = 40.0, rimWidthMm = 21.0, casing = TireCasing.REINFORCED
            )
        )
        val commuteEmpty = calculator.calculate(
            buildUniformInput(
                RideStyle.COMMUTE, RimType.TUBES,
                riderWeightKg = 75.0, bikeWeightKg = 14.0, luggageWeightKg = 0.0,
                tireWidthMm = 40.0, rimWidthMm = 21.0, casing = TireCasing.REINFORCED
            )
        )
        assertEquals(3.17, commuteLoaded.front.pressureBar, 0.03)
        assertEquals(3.37, commuteLoaded.rear.pressureBar, 0.03)
        assertTrue("Adding 8 kg luggage must increase pressure", commuteLoaded.rear.pressureBar > commuteEmpty.rear.pressureBar)
        assertFalse(commuteLoaded.hasCompatibilityWarning)

        // Fat Bike 4.5" (114.3 mm) / 85 mm hooked 26" (80 kg + 16 kg)
        val fat45 = calculator.calculate(
            buildUniformInput(
                RideStyle.FAT_BIKE, RimType.TUBELESS_CROCHET,
                diameter = WheelDiameter.DIAMETER_559, riderWeightKg = 80.0, bikeWeightKg = 16.0,
                tireWidthMm = 114.3, rimWidthMm = 85.0
            )
        )
        assertEquals(0.78, fat45.front.pressureBar, 0.03)
        assertEquals(0.83, fat45.rear.pressureBar, 0.03)
        assertFalse(fat45.hasCompatibilityWarning)
    }

    @Test
    fun testExtremeLightweightAndHeavyCargoWeightsProduceSensiblePositivePressures() {
        val lightRider = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, riderWeightKg = 45.0, bikeWeightKg = 6.8, tireWidthMm = 28.0, rimWidthMm = 21.0)
        )
        val heavyCargo = calculator.calculate(
            buildUniformInput(RideStyle.COMMUTE, RimType.TUBES, riderWeightKg = 135.0, bikeWeightKg = 22.0, luggageWeightKg = 15.0, tireWidthMm = 55.0, rimWidthMm = 25.0)
        )

        assertTrue("Lightweight rider pressure must stay finite and realistic", lightRider.rear.pressureBar in 3.0..5.0)
        assertTrue("Heavy cargo e-bike pressure must stay finite and realistic", heavyCargo.rear.pressureBar in 1.5..4.5)
    }

    @Test
    fun testTireWidthChangesAreStrictlySmoothAndMonotonicWithZeroCliffs() {
        val rimSizes = listOf(15.0, 21.0, 25.0, 30.0, 80.0)
        rimSizes.forEach { rimWidth ->
            var previousRear = Double.MAX_VALUE
            var tireWidth = maxOf(18.0, rimWidth + 1.0)
            while (tireWidth <= 140.0) {
                val res = calculator.calculate(
                    buildUniformInput(RideStyle.ENDURO_MTB, RimType.TUBELESS_CROCHET, riderWeightKg = 75.0, bikeWeightKg = 12.0, tireWidthMm = tireWidth, rimWidthMm = rimWidth)
                )
                assertTrue(
                    "Pressure must strictly decrease as tire width increases (rw=$rimWidth, w=$tireWidth: ${res.rear.pressureMbar} vs prev=$previousRear)",
                    res.rear.pressureMbar < previousRear
                )
                previousRear = res.rear.pressureMbar
                tireWidth += 0.5
            }
        }

        // Verify Road 40.0 mm vs 40.5 mm vs 45.0 mm has no artificial step jump
        val road40 = calculator.calculate(buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, tireWidthMm = 40.0, rimWidthMm = 23.0))
        val road40_5 = calculator.calculate(buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, tireWidthMm = 40.5, rimWidthMm = 23.0))
        val road45 = calculator.calculate(buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, tireWidthMm = 45.0, rimWidthMm = 23.0))
        assertTrue(road40_5.rear.pressureMbar < road40.rear.pressureMbar)
        assertTrue(road45.rear.pressureMbar < road40_5.rear.pressureMbar)
    }

    @Test
    fun testContinuousReferenceRimWidthAndInnerRimInfluence() {
        var prevRef = 0.0
        var width = 18.0
        while (width <= 140.0) {
            val refRim = PneumaticTirePressureCalculator.getReferenceRimWidth(width)
            assertTrue("Nominal rim width at $width mm ($refRim) must be non-decreasing", refRim >= prevRef)
            if (width > 18.0) {
                assertTrue(
                    "Nominal rim width jump per 0.5 mm step should stay smooth <= 1.2 mm (w=$width, delta=${refRim - prevRef})",
                    (refRim - prevRef) <= 1.201
                )
            }
            prevRef = refRim
            width += 0.5
        }

        // Wider internal rim increases effective air volume -> lowers recommended pressure
        val narrowRim = calculator.calculate(buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, tireWidthMm = 40.0, rimWidthMm = 19.0))
        val wideRim = calculator.calculate(buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, tireWidthMm = 40.0, rimWidthMm = 25.0))
        assertTrue("Wider rim must reduce pressure", wideRim.rear.pressureMbar < narrowRim.rear.pressureMbar)
    }

    @Test
    fun testWheelDiameterAndWeightScalingAndUnitConversions() {
        // Larger wheel diameter increases toroidal air volume -> lower pressure
        val d559 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_559, tireWidthMm = 58.42, rimWidthMm = 25.0))
        val d584 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_584, tireWidthMm = 58.42, rimWidthMm = 25.0))
        val d622 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_622, tireWidthMm = 58.42, rimWidthMm = 25.0))
        val d686 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_686, tireWidthMm = 58.42, rimWidthMm = 25.0))
        assertTrue(d559.rear.pressureMbar > d584.rear.pressureMbar)
        assertTrue(d584.rear.pressureMbar > d622.rear.pressureMbar)
        assertTrue(d622.rear.pressureMbar > d686.rear.pressureMbar)

        // Power-law mass scaling (M2 / M1)^0.48 across 35..150 kg
        val bikeKg = 8.0
        val baseInput = buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, riderWeightKg = 75.0, bikeWeightKg = bikeKg, tireWidthMm = 28.0, rimWidthMm = 21.0)
        val baseRes = calculator.calculate(baseInput)
        var prevWeightPressure = 0.0
        listOf(35.0, 50.0, 65.0, 75.0, 90.0, 110.0, 130.0, 150.0).forEach { riderKg ->
            val res = calculator.calculate(baseInput.copy(riderWeightKg = riderKg))
            val expectedRear = baseRes.rear.pressureMbar * ((riderKg + bikeKg) / (75.0 + bikeKg)).pow(0.48)
            assertEquals(expectedRear, res.rear.pressureMbar, 0.01)
            assertTrue("Heavier rider ($riderKg kg) must require higher pressure", res.rear.pressureMbar > prevWeightPressure)
            prevWeightPressure = res.rear.pressureMbar

            // Verify bar / kPa / psi internal consistency
            assertEquals(res.rear.pressureMbar / 1000.0, res.rear.pressureBar, 0.0001)
            assertEquals(res.rear.pressureMbar / 10.0, res.rear.pressureKpa, 0.001)
            assertEquals(res.rear.pressureMbar / 68.9475729, res.rear.pressurePsi, 0.001)
        }
    }

    @Test
    fun testSurfaceCasingAndMulletMixedWheels() {
        val dryInput = buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, tireWidthMm = 40.0, rimWidthMm = 23.0, casing = TireCasing.STANDARD, surface = SurfaceCondition.DRY)
        val dryRes = calculator.calculate(dryInput)
        val wetRes = calculator.calculate(dryInput.copy(surfaceCondition = SurfaceCondition.WET))
        val snowRes = calculator.calculate(dryInput.copy(surfaceCondition = SurfaceCondition.SNOW))

        assertEquals(dryRes.front.pressureMbar * 0.90, wetRes.front.pressureMbar, 0.01)
        assertEquals(dryRes.rear.pressureMbar * 0.90, wetRes.rear.pressureMbar, 0.01)
        assertEquals(dryRes.front.pressureMbar * 0.50, snowRes.front.pressureMbar, 0.01)
        assertEquals(dryRes.rear.pressureMbar * 0.50, snowRes.rear.pressureMbar, 0.01)

        val thinRes = calculator.calculate(dryInput.copy(frontTire = TireConfig(40.0, TireCasing.THIN), rearTire = TireConfig(40.0, TireCasing.THIN)))
        val reinfRes = calculator.calculate(dryInput.copy(frontTire = TireConfig(40.0, TireCasing.REINFORCED), rearTire = TireConfig(40.0, TireCasing.REINFORCED)))
        val doubleRes = calculator.calculate(dryInput.copy(frontTire = TireConfig(40.0, TireCasing.DOUBLE), rearTire = TireConfig(40.0, TireCasing.DOUBLE)))

        assertEquals(dryRes.rear.pressureMbar * 1.025, thinRes.rear.pressureMbar, 0.01)
        assertEquals(dryRes.rear.pressureMbar * 0.95, reinfRes.rear.pressureMbar, 0.01)
        assertEquals(dryRes.rear.pressureMbar * 0.90, doubleRes.rear.pressureMbar, 0.01)

        // Independent Mullet setup with mixed rim types and tire widths
        val mullet = calculator.calculate(
            PressureCalculationInput(
                riderWeightKg = 75.0,
                bikeWeightKg = 10.0,
                rideStyle = RideStyle.GRAVEL,
                surfaceCondition = SurfaceCondition.DRY,
                frontTire = TireConfig(45.0, TireCasing.STANDARD),
                rearTire = TireConfig(40.0, TireCasing.REINFORCED),
                frontWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_622, innerRimWidthMm = 25.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE),
                rearWheel = WheelConfig(diameter = WheelDiameter.DIAMETER_584, innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET)
            )
        )
        assertNotNull(mullet.front.hooklessMaxThresholdBar)
        assertNull(mullet.rear.hooklessMaxThresholdBar)
        assertTrue(mullet.rear.pressureMbar > mullet.front.pressureMbar)
    }

    @Test
    fun testHooklessSafetyCeilingsHaveNoBlindSpotsAndTriggerAccurately() {
        // 1. Gap-free ceiling check across 18.0..140.0 mm in 0.5 mm steps + 2.75" (69.85 mm)
        val widthsToCheck = buildList {
            var w = 18.0
            while (w <= 140.0) {
                add(w)
                w += 0.5
            }
            add(69.85)
        }
        listOf(RimType.TUBELESS_STRAIGHT_SIDE, RimType.WIDE_AERO_HOOKLESS).forEach { hooklessRim ->
            widthsToCheck.forEach { tireWidth ->
                val res = calculator.calculate(
                    buildUniformInput(RideStyle.GRAVEL, hooklessRim, riderWeightKg = 75.0, bikeWeightKg = 9.0, tireWidthMm = tireWidth, rimWidthMm = 21.0)
                )
                assertNotNull("Hookless threshold must never be null for $hooklessRim at $tireWidth mm", res.front.hooklessMaxThresholdBar)
                assertNotNull("Hookless threshold must never be null for $hooklessRim at $tireWidth mm", res.rear.hooklessMaxThresholdBar)
            }
        }

        // Exact ETRTO ceiling steps (including fractional widths)
        assertEquals(5.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(24.5) / 1000.0, 0.001)
        assertEquals(5.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(25.0) / 1000.0, 0.001)
        assertEquals(5.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(29.5) / 1000.0, 0.001)
        assertEquals(4.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(30.0) / 1000.0, 0.001)
        assertEquals(4.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(35.0) / 1000.0, 0.001)
        assertEquals(3.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(40.0) / 1000.0, 0.001)
        assertEquals(3.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(45.0) / 1000.0, 0.001)
        assertEquals(2.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(55.0) / 1000.0, 0.001)
        assertEquals(2.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(64.5) / 1000.0, 0.001)
        assertEquals(2.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(65.0) / 1000.0, 0.001)
        assertEquals(2.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(69.85) / 1000.0, 0.001)
        assertEquals(2.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(74.5) / 1000.0, 0.001)
        assertEquals(1.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(75.0) / 1000.0, 0.001)
        assertEquals(1.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(127.0) / 1000.0, 0.001)

        // 2. Attention-mark cases that MUST trigger hookless warning
        val heavyRoad23 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 95.0, bikeWeightKg = 8.0, tireWidthMm = 23.0, rimWidthMm = 19.0)
        )
        assertTrue("23 mm heavy rider >= 5.5 bar must warn", heavyRoad23.hasHooklessWarning && heavyRoad23.rear.isHooklessExceeded)
        assertEquals(5.5, heavyRoad23.rear.hooklessMaxThresholdBar ?: 0.0, 0.001)

        val heavyRoad25 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 110.0, bikeWeightKg = 12.0, tireWidthMm = 25.0, rimWidthMm = 21.0)
        )
        assertTrue("25 mm heavy rider > 5.0 bar must warn", heavyRoad25.hasHooklessWarning && heavyRoad25.rear.isHooklessExceeded)
        assertEquals(5.0, heavyRoad25.rear.hooklessMaxThresholdBar ?: 0.0, 0.001)

        val fractional29_5 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 120.0, bikeWeightKg = 10.0, tireWidthMm = 29.5, rimWidthMm = 21.0)
        )
        assertEquals(5.0, fractional29_5.rear.hooklessMaxThresholdBar ?: 0.0, 0.001)
        assertTrue("Fractional 29.5 mm > 5.0 bar must warn", fractional29_5.rear.pressureBar >= 5.0 && fractional29_5.hasHooklessWarning)

        val heavyWideAero28 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.WIDE_AERO_HOOKLESS, riderWeightKg = 115.0, bikeWeightKg = 10.0, tireWidthMm = 28.0, rimWidthMm = 21.0)
        )
        assertTrue("Wide Aero Hookless 28 mm > 5.0 bar must warn", heavyWideAero28.hasHooklessWarning && heavyWideAero28.rear.isHooklessExceeded)

        val heavyCargo40 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 140.0, bikeWeightKg = 20.0, tireWidthMm = 40.0, rimWidthMm = 23.0)
        )
        assertTrue("40 mm loaded road bike >= 3.5 bar must warn", heavyCargo40.hasHooklessWarning && heavyCargo40.rear.isHooklessExceeded)

        val fractional275InchExceeded = calculator.calculate(
            buildUniformInput(RideStyle.DOWNHILL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, diameter = WheelDiameter.DIAMETER_584, riderWeightKg = 120.0, bikeWeightKg = 25.0, tireWidthMm = 69.85, rimWidthMm = 25.0)
        )
        assertEquals(2.0, fractional275InchExceeded.rear.hooklessMaxThresholdBar ?: 0.0, 0.001)
        assertTrue("2.75\" (69.85 mm) >= 2.0 bar must warn", fractional275InchExceeded.hasHooklessWarning && fractional275InchExceeded.rear.isHooklessExceeded)

        // 3. Asymmetric trigger: front stays safely below 5.0 bar, rear exceeds 5.0 bar
        val asymmetricTrigger = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 95.0, bikeWeightKg = 8.0, tireWidthMm = 28.0, rimWidthMm = 19.0)
        )
        assertFalse("Front (${asymmetricTrigger.front.pressureBar} bar) < 5.0 bar should not exceed", asymmetricTrigger.front.isHooklessExceeded)
        assertTrue("Rear (${asymmetricTrigger.rear.pressureBar} bar) >= 5.0 bar must exceed", asymmetricTrigger.rear.isHooklessExceeded)
        assertTrue(asymmetricTrigger.hasHooklessWarning)

        // 4. Non-hookless rims must NEVER trigger hookless warnings even at high pressure
        listOf(RimType.TUBELESS_CROCHET, RimType.TUBES, RimType.TUBULAR).forEach { hookedOrTubed ->
            val nonHookless = calculator.calculate(
                buildUniformInput(RideStyle.ROAD, hookedOrTubed, riderWeightKg = 120.0, bikeWeightKg = 10.0, tireWidthMm = 25.0, rimWidthMm = 21.0)
            )
            assertFalse("$hookedOrTubed must never raise hookless warning", nonHookless.hasHooklessWarning)
            assertNull(nonHookless.rear.hooklessMaxThresholdBar)
        }
    }

    @Test
    fun testIso5775RimTireCompatibilityWarningsAndSafePairings() {
        // Pairings that MUST raise compatibility warning
        val incompatiblePairings = listOf(
            21.0 to 23.0, // tire < 25 mm minimum on 19-21 mm rim
            25.0 to 25.0, // rim >= tire
            30.0 to 28.0, // tire < 35 mm minimum on 26-30 mm rim
            25.0 to 70.0, // tire > 65 mm maximum on 22-25 mm rim
            35.0 to 45.0, // tire < 50 mm minimum on 31-35 mm rim
            45.0 to 55.0, // tire < 60 mm minimum on 36-45 mm rim
            80.0 to 70.0  // tire < 80 mm minimum / narrower than rim on 46-100 mm rim
        )
        incompatiblePairings.forEach { (rimWidth, tireWidth) ->
            val res = calculator.calculate(
                buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, tireWidthMm = tireWidth, rimWidthMm = rimWidth)
            )
            assertTrue(
                "Rim $rimWidth mm + tire $tireWidth mm must raise ISO 5775 compatibility warning",
                res.hasCompatibilityWarning && res.front.isIncompatibleRimTire && res.rear.isIncompatibleRimTire
            )
        }

        // Pairings that MUST NOT raise compatibility warning
        val compatiblePairings = listOf(
            21.0 to 28.0,
            23.0 to 38.0,
            30.0 to 60.96,
            35.0 to 63.5,
            80.0 to 100.0
        )
        compatiblePairings.forEach { (rimWidth, tireWidth) ->
            val res = calculator.calculate(
                buildUniformInput(RideStyle.TRAIL_MTB, RimType.TUBELESS_CROCHET, tireWidthMm = tireWidth, rimWidthMm = rimWidth)
            )
            assertFalse(
                "Rim $rimWidth mm + tire $tireWidth mm should be ISO 5775 compatible",
                res.hasCompatibilityWarning
            )
        }
    }
}
