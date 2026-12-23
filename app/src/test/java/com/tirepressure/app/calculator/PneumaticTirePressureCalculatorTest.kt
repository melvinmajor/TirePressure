package com.tirepressure.app.calculator

import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.domain.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlin.math.abs

class PneumaticTirePressureCalculatorTest {

    private lateinit var calculator: PneumaticTirePressureCalculator

    private fun buildUniformInput(
        rideStyle: RideStyle,
        rimType: RimType,
        diameter: WheelDiameter = rideStyle.defaultDiameter,
        riderWeightKg: Double = 75.0,
        bikeWeightKg: Double = rideStyle.defaultBikeWeightKg,
        luggageWeightKg: Double = 0.0,
        tireWidthMm: Double = rideStyle.defaultTireWidthMm,
        rimWidthMm: Double = rideStyle.defaultInnerRimWidthMm,
        casing: TireCasing = rideStyle.defaultTireCasing,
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
    fun testAll9DisciplinesAcrossDryWetAndMudStayWithinSafeRideableWindows() {
        data class RealisticScenario(
            val label: String,
            val input: PressureCalculationInput,
            val expectedDryRearBar: Double,
            val expectedDryFrontBar: Double,
            val minMudRearBar: Double,
            val maxMudRearBar: Double
        )

        val scenarios = listOf(
            RealisticScenario(
                "Road 28mm Hooked 75kg",
                buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, riderWeightKg = 75.0, bikeWeightKg = 7.5, tireWidthMm = 28.0, rimWidthMm = 21.0, casing = TireCasing.STANDARD),
                expectedDryRearBar = 4.71, expectedDryFrontBar = 4.37, minMudRearBar = 3.50, maxMudRearBar = 4.30
            ),
            RealisticScenario(
                "Gravel 40mm Hookless 75kg",
                buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 75.0, bikeWeightKg = 9.0, tireWidthMm = 40.0, rimWidthMm = 25.0, casing = TireCasing.STANDARD),
                expectedDryRearBar = 2.50, expectedDryFrontBar = 2.27, minMudRearBar = 1.80, maxMudRearBar = 2.30
            ),
            RealisticScenario(
                "CX 33mm Tubular 72kg",
                buildUniformInput(RideStyle.CYCLOCROSS, RimType.TUBULAR, riderWeightKg = 72.0, bikeWeightKg = 7.8, tireWidthMm = 33.0, rimWidthMm = 21.0, casing = TireCasing.STANDARD),
                expectedDryRearBar = 1.79, expectedDryFrontBar = 1.63, minMudRearBar = 1.25, maxMudRearBar = 1.70
            ),
            RealisticScenario(
                "XC MTB 29x2.35 Hookless 75kg",
                buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 75.0, bikeWeightKg = 10.5, tireWidthMm = 59.69, rimWidthMm = 30.0, casing = TireCasing.STANDARD),
                expectedDryRearBar = 1.51, expectedDryFrontBar = 1.35, minMudRearBar = 1.05, maxMudRearBar = 1.45
            ),
            RealisticScenario(
                "Trail MTB 29x2.4 EXO 78kg",
                buildUniformInput(RideStyle.TRAIL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 78.0, bikeWeightKg = 13.5, tireWidthMm = 60.96, rimWidthMm = 30.0, casing = TireCasing.REINFORCED),
                expectedDryRearBar = 1.64, expectedDryFrontBar = 1.44, minMudRearBar = 1.15, maxMudRearBar = 1.60
            ),
            RealisticScenario(
                "Enduro MTB 29x2.4 EXO+ 80kg",
                buildUniformInput(RideStyle.ENDURO_MTB, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 80.0, bikeWeightKg = 15.0, tireWidthMm = 60.96, rimWidthMm = 30.0, casing = TireCasing.REINFORCED),
                expectedDryRearBar = 1.78, expectedDryFrontBar = 1.55, minMudRearBar = 1.25, maxMudRearBar = 1.75
            ),
            RealisticScenario(
                "DH MTB 29x2.5 DH-Double 82kg",
                buildUniformInput(RideStyle.DOWNHILL_MTB, RimType.TUBELESS_CROCHET, riderWeightKg = 82.0, bikeWeightKg = 16.5, tireWidthMm = 63.5, rimWidthMm = 30.0, casing = TireCasing.DOUBLE),
                expectedDryRearBar = 1.87, expectedDryFrontBar = 1.62, minMudRearBar = 1.35, maxMudRearBar = 1.85
            ),
            RealisticScenario(
                "Plus MTB 27.5x3.0 40mm 78kg",
                buildUniformInput(RideStyle.TRAIL_MTB, RimType.TUBELESS_STRAIGHT_SIDE, diameter = WheelDiameter.DIAMETER_584, riderWeightKg = 78.0, bikeWeightKg = 14.0, tireWidthMm = 76.2, rimWidthMm = 40.0, casing = TireCasing.REINFORCED),
                expectedDryRearBar = 1.30, expectedDryFrontBar = 1.14, minMudRearBar = 0.90, maxMudRearBar = 1.30
            ),
            RealisticScenario(
                "Fat Bike 26x4.5 85mm 80kg",
                buildUniformInput(RideStyle.FAT_BIKE, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_559, riderWeightKg = 80.0, bikeWeightKg = 16.0, tireWidthMm = 114.3, rimWidthMm = 85.0, casing = TireCasing.STANDARD),
                expectedDryRearBar = 0.76, expectedDryFrontBar = 0.69, minMudRearBar = 0.35, maxMudRearBar = 0.55
            ),
            RealisticScenario(
                "Commute 38mm Tubes 75kg",
                buildUniformInput(RideStyle.COMMUTE, RimType.TUBES, riderWeightKg = 75.0, bikeWeightKg = 14.0, tireWidthMm = 38.0, rimWidthMm = 21.0, casing = TireCasing.STANDARD),
                expectedDryRearBar = 3.48, expectedDryFrontBar = 2.99, minMudRearBar = 2.60, maxMudRearBar = 3.25
            )
        )

        scenarios.forEach { s ->
            val dry = calculator.calculate(s.input.copy(surfaceCondition = SurfaceCondition.DRY))
            val wet = calculator.calculate(s.input.copy(surfaceCondition = SurfaceCondition.WET))
            val mud = calculator.calculate(s.input.copy(surfaceCondition = SurfaceCondition.SNOW))

            assertEquals("${s.label} Dry front", s.expectedDryFrontBar, dry.front.pressureBar, 0.08)
            assertEquals("${s.label} Dry rear", s.expectedDryRearBar, dry.rear.pressureBar, 0.08)
            assertTrue("${s.label}: Wet rear must be < Dry rear", wet.rear.pressureMbar < dry.rear.pressureMbar)
            assertTrue("${s.label}: Mud rear must be <= Wet rear", mud.rear.pressureMbar <= wet.rear.pressureMbar)
            assertTrue(
                "${s.label}: Mud rear (${mud.rear.pressureBar} bar) out of safe window ${s.minMudRearBar}..${s.maxMudRearBar}",
                mud.rear.pressureBar in s.minMudRearBar..s.maxMudRearBar
            )
            assertFalse("${s.label}: realistic preset should not raise compatibility warning", dry.hasCompatibilityWarning)
            assertFalse("${s.label}: realistic preset should not exceed hookless ceiling", dry.hasHooklessWarning)
        }
    }

    @Test
    fun testDynamicAxleLoadAndRearBiasedLuggageAndDisciplineOrdering() {
        val baseMtb = buildUniformInput(
            RideStyle.XC_MTB, RimType.TUBELESS_CROCHET,
            riderWeightKg = 78.0, bikeWeightKg = 14.0, tireWidthMm = 60.96, rimWidthMm = 30.0, casing = TireCasing.REINFORCED
        )
        val xc = calculator.calculate(baseMtb.copy(rideStyle = RideStyle.XC_MTB))
        val trail = calculator.calculate(baseMtb.copy(rideStyle = RideStyle.TRAIL_MTB))
        val enduro = calculator.calculate(baseMtb.copy(rideStyle = RideStyle.ENDURO_MTB))
        val dh = calculator.calculate(baseMtb.copy(rideStyle = RideStyle.DOWNHILL_MTB))

        assertTrue("XC < Trail", xc.rear.pressureMbar < trail.rear.pressureMbar)
        assertTrue("Trail < Enduro", trail.rear.pressureMbar < enduro.rear.pressureMbar)
        assertTrue("Enduro < DH", enduro.rear.pressureMbar < dh.rear.pressureMbar)

        // Gravity/upright bikes carry a wider front/rear ratio than aero Road
        val road = calculator.calculate(buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_CROCHET, tireWidthMm = 28.0, rimWidthMm = 21.0))
        val roadRatio = road.front.pressureMbar / road.rear.pressureMbar
        val enduroRatio = enduro.front.pressureMbar / enduro.rear.pressureMbar
        val commute = calculator.calculate(buildUniformInput(RideStyle.COMMUTE, RimType.TUBES, tireWidthMm = 38.0, rimWidthMm = 21.0))
        val commuteRatio = commute.front.pressureMbar / commute.rear.pressureMbar

        assertTrue("Enduro F/R ratio ($enduroRatio) must be wider than Road ($roadRatio)", enduroRatio < roadRatio)
        assertTrue("Commute F/R ratio ($commuteRatio) must be wider than Road ($roadRatio)", commuteRatio < roadRatio)

        // Rear-biased luggage (25% front / 75% rear) boosts rear pressure significantly more than front
        val emptyCommute = calculator.calculate(
            buildUniformInput(RideStyle.COMMUTE, RimType.TUBES, riderWeightKg = 75.0, bikeWeightKg = 14.0, luggageWeightKg = 0.0, tireWidthMm = 40.0, rimWidthMm = 21.0, casing = TireCasing.REINFORCED)
        )
        val loadedCommute = calculator.calculate(
            buildUniformInput(RideStyle.COMMUTE, RimType.TUBES, riderWeightKg = 75.0, bikeWeightKg = 14.0, luggageWeightKg = 12.0, tireWidthMm = 40.0, rimWidthMm = 21.0, casing = TireCasing.REINFORCED)
        )
        val frontDelta = loadedCommute.front.pressureMbar - emptyCommute.front.pressureMbar
        val rearDelta = loadedCommute.rear.pressureMbar - emptyCommute.rear.pressureMbar
        assertTrue("Front delta ($frontDelta) must be positive", frontDelta > 0.0)
        assertTrue("Rear luggage delta ($rearDelta) must be substantially higher than front ($frontDelta)", rearDelta > frontDelta * 2.0)
    }

    @Test
    fun testOptionAHooklessSafetyCapAndWarningsAcrossAllCeilings() {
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

        // Exact ETRTO ceiling steps
        assertEquals(5.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(24.5) / 1000.0, 0.001)
        assertEquals(5.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(25.0) / 1000.0, 0.001)
        assertEquals(5.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(29.5) / 1000.0, 0.001)
        assertEquals(4.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(30.0) / 1000.0, 0.001)
        assertEquals(4.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(35.0) / 1000.0, 0.001)
        assertEquals(3.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(40.0) / 1000.0, 0.001)
        assertEquals(3.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(45.0) / 1000.0, 0.001)
        assertEquals(2.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(55.0) / 1000.0, 0.001)
        assertEquals(2.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(65.0) / 1000.0, 0.001)
        assertEquals(2.0, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(69.85) / 1000.0, 0.001)
        assertEquals(1.5, PneumaticTirePressureCalculator.getHooklessMaxPressureMbar(75.0) / 1000.0, 0.001)

        // Option A: exceeded pressure MUST cap at exact ceiling while preserving uncappedPressureMbar > ceiling
        val heavyRoad28 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 115.0, bikeWeightKg = 9.0, tireWidthMm = 28.0, rimWidthMm = 21.0)
        )
        assertTrue("Heavy rider on 28mm hookless must warn", heavyRoad28.hasHooklessWarning && heavyRoad28.rear.isHooklessExceeded)
        assertEquals(5.0, heavyRoad28.rear.hooklessMaxThresholdBar ?: 0.0, 0.001)
        assertEquals("Option A must cap displayed rear pressure at 5.0 bar", 5.0, heavyRoad28.rear.pressureBar, 0.001)
        assertTrue("Uncapped theoretical demand must remain above 5000 mbar", heavyRoad28.rear.uncappedPressureMbar > 5000.0)
        assertEquals(5.0, heavyRoad28.activeHooklessMaxThresholdBar ?: 0.0, 0.001)

        val heavyCargo40 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 140.0, bikeWeightKg = 20.0, tireWidthMm = 40.0, rimWidthMm = 23.0)
        )
        assertTrue("40mm loaded hookless must warn", heavyCargo40.hasHooklessWarning && heavyCargo40.rear.isHooklessExceeded)
        assertEquals("Option A must cap 40mm hookless at 3.5 bar", 3.5, heavyCargo40.rear.pressureBar, 0.001)
        assertTrue(heavyCargo40.rear.uncappedPressureMbar > 3500.0)

        // Non-hookless rims must NEVER trigger hookless warnings or cap at 5.0 bar
        listOf(RimType.TUBELESS_CROCHET, RimType.TUBES, RimType.TUBULAR).forEach { nonHookless ->
            val res = calculator.calculate(
                buildUniformInput(RideStyle.ROAD, nonHookless, riderWeightKg = 120.0, bikeWeightKg = 10.0, tireWidthMm = 25.0, rimWidthMm = 21.0)
            )
            assertFalse("$nonHookless must never trigger hookless warning", res.hasHooklessWarning)
            assertNull(res.rear.hooklessMaxThresholdBar)
            assertTrue("$nonHookless heavy rider road 25mm must stay > 5.0 bar", res.rear.pressureBar > 5.0)
        }
    }

    @Test
    fun testHighPressureImpedanceSoftKneeAndMinimumSafeFloor() {
        // High-pressure road soft knee prevents runaway > 8.5 bar clincher recommendations
        val extremeRoad = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBES, riderWeightKg = 175.0, bikeWeightKg = 18.0, tireWidthMm = 20.0, rimWidthMm = 15.0)
        )
        assertTrue("Extreme clincher pressure must stay <= 8.5 bar", extremeRoad.rear.pressureBar <= 8.5001)

        // Minimum safe floor protects ultra-light riders in Mud from rim-destroying pressures
        val ultraLightMudRoad = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, riderWeightKg = 35.0, bikeWeightKg = 6.5, tireWidthMm = 28.0, rimWidthMm = 21.0, surface = SurfaceCondition.SNOW)
        )
        assertTrue(
            "Ultra-light road mud must respect physical minimum floor (~2.51 bar on 28.76mm effective), got ${ultraLightMudRoad.front.pressureBar}",
            ultraLightMudRoad.front.pressureBar >= 2.50
        )
        assertNotNull(ultraLightMudRoad.front.minSafeThresholdBar)

        val ultraLightFatSnow = calculator.calculate(
            buildUniformInput(RideStyle.FAT_BIKE, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_559, riderWeightKg = 45.0, bikeWeightKg = 12.0, tireWidthMm = 121.9, rimWidthMm = 90.0, surface = SurfaceCondition.SNOW)
        )
        assertTrue("Fat bike snow must never drop below 0.35 bar floor", ultraLightFatSnow.front.pressureBar >= 0.35)
    }

    @Test
    fun testGapFreeEtrto2024CompatibilityIncludingHalfMmAndHooklessRules() {
        // Every 0.5 mm rim from 13.0 to 110.0 must have valid monotonic compatible ranges with zero gaps
        var prevMin = 0.0
        var prevMax = 0.0
        var rim = 13.0
        while (rim <= 110.0) {
            val (minT, maxT) = PneumaticTirePressureCalculator.getCompatibleTireWidthRange(rim, RimType.TUBELESS_CROCHET)
            assertTrue("min <= max at rim $rim mm", minT <= maxT)
            assertTrue("min non-decreasing at rim $rim mm ($minT vs $prevMin)", minT >= prevMin - 0.001)
            assertTrue("max non-decreasing at rim $rim mm ($maxT vs $prevMax)", maxT >= prevMax - 0.001)
            prevMin = minT
            prevMax = maxT
            rim += 0.5
        }

        // Narrow <19 mm rim with huge MTB tire MUST now warn (was unchecked before)
        val narrowRimMtb = calculator.calculate(
            buildUniformInput(RideStyle.XC_MTB, RimType.TUBES, tireWidthMm = 63.5, rimWidthMm = 15.0)
        )
        assertTrue("15 mm rim + 63.5 mm tire must warn", narrowRimMtb.hasCompatibilityWarning)

        // Fractional .5 mm rims MUST now be checked (no integer-bucket blind spots)
        val fracRimTooNarrowTire = calculator.calculate(
            buildUniformInput(RideStyle.GRAVEL, RimType.TUBELESS_CROCHET, tireWidthMm = 28.0, rimWidthMm = 25.5)
        )
        assertTrue("25.5 mm rim + 28 mm tire must warn", fracRimTooNarrowTire.hasCompatibilityWarning)

        // ETRTO 2024 hookless rules
        val hookless25With28 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, tireWidthMm = 28.0, rimWidthMm = 25.0)
        )
        assertTrue("25 mm hookless rim requires >= 29 mm tire", hookless25With28.hasCompatibilityWarning)

        val hookless25With30 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.TUBELESS_STRAIGHT_SIDE, tireWidthMm = 30.0, rimWidthMm = 25.0)
        )
        assertFalse("25 mm hookless rim + 30 mm tire is ETRTO 2024 compatible", hookless25With30.hasCompatibilityWarning)

        val wideAero32With28 = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.WIDE_AERO_HOOKLESS, tireWidthMm = 28.0, rimWidthMm = 32.0)
        )
        assertTrue("32 mm Wide Aero Hookless + 28 mm tire must warn", wideAero32With28.hasCompatibilityWarning)

        val wideAero32With40 = calculator.calculate(
            buildUniformInput(RideStyle.GRAVEL, RimType.WIDE_AERO_HOOKLESS, tireWidthMm = 40.0, rimWidthMm = 32.0)
        )
        assertFalse("32 mm Wide Aero Hookless + 40 mm tire is compatible", wideAero32With40.hasCompatibilityWarning)

        val wideAeroNarrowRim = calculator.calculate(
            buildUniformInput(RideStyle.ROAD, RimType.WIDE_AERO_HOOKLESS, tireWidthMm = 38.0, rimWidthMm = 21.0)
        )
        assertTrue("Wide Aero Hookless on <25 mm rim must warn", wideAeroNarrowRim.hasCompatibilityWarning)
    }

    @Test
    fun testSmoothMonotonicWidthCurveAndHealthyPlusMtbSlope() {
        val rimSizes = listOf(15.0, 21.0, 25.0, 30.0, 40.0, 80.0)
        rimSizes.forEach { rimWidth ->
            var previousRear = Double.MAX_VALUE
            var tireWidth = maxOf(18.0, rimWidth + 1.0)
            while (tireWidth <= 135.0) {
                val res = calculator.calculate(
                    buildUniformInput(RideStyle.ENDURO_MTB, RimType.TUBELESS_CROCHET, riderWeightKg = 75.0, bikeWeightKg = 12.0, tireWidthMm = tireWidth, rimWidthMm = rimWidth)
                )
                assertTrue(
                    "Pressure must be non-increasing as tire width increases (rw=$rimWidth, w=$tireWidth: ${res.rear.pressureMbar} vs prev=$previousRear)",
                    res.rear.pressureMbar <= previousRear + 0.001
                )
                previousRear = res.rear.pressureMbar
                tireWidth += 0.5
            }
        }

        // Verify Plus MTB (66..82 mm) effective width derivative stays healthy (dW_eff/dW_tire > 0.55)
        val w1 = 66.0
        val w2 = 76.0
        val ref1 = PneumaticTirePressureCalculator.getReferenceRimWidth(w1)
        val ref2 = PneumaticTirePressureCalculator.getReferenceRimWidth(w2)
        val dRef = ref2 - ref1
        val dWeffPerDw = 1.0 - 0.38 * (dRef / (w2 - w1))
        assertTrue("Plus MTB dW_eff/dW_tire ($dWeffPerDw) must stay > 0.55", dWeffPerDw > 0.55)
    }

    @Test
    fun testWheelDiameterScalingUnitConversionsAndMullet() {
        val d559 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_559, tireWidthMm = 58.42, rimWidthMm = 25.0))
        val d584 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_584, tireWidthMm = 58.42, rimWidthMm = 25.0))
        val d622 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_622, tireWidthMm = 58.42, rimWidthMm = 25.0))
        val d686 = calculator.calculate(buildUniformInput(RideStyle.XC_MTB, RimType.TUBELESS_CROCHET, diameter = WheelDiameter.DIAMETER_686, tireWidthMm = 58.42, rimWidthMm = 25.0))
        assertTrue(d559.rear.pressureMbar > d584.rear.pressureMbar)
        assertTrue(d584.rear.pressureMbar > d622.rear.pressureMbar)
        assertTrue(d622.rear.pressureMbar > d686.rear.pressureMbar)

        // Verify bar / kPa / psi internal consistency
        assertEquals(d622.rear.pressureMbar / 1000.0, d622.rear.pressureBar, 0.0001)
        assertEquals(d622.rear.pressureMbar / 10.0, d622.rear.pressureKpa, 0.001)
        assertEquals(d622.rear.pressureMbar / 68.9475729, d622.rear.pressurePsi, 0.001)

        // Verify mixed wheel / casing / rim types resolve independently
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
        assertTrue(abs(mullet.totalSystemWeightKg - 85.0) < 0.001)
    }

    @Test
    fun `feel bias scales pressure proportionally and clamps out-of-range values`() {
        val base = PressureCalculationInput(
            riderWeightKg = 75.0,
            bikeWeightKg = 9.0,
            rideStyle = RideStyle.GRAVEL,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(40.0),
            rearTire = TireConfig(40.0),
            frontWheel = WheelConfig(innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET),
            rearWheel = WheelConfig(innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET),
            pressureBiasPercent = 0
        )
        val neutral = calculator.calculate(base)
        val plush = calculator.calculate(base.copy(pressureBiasPercent = -10))
        val firm = calculator.calculate(base.copy(pressureBiasPercent = 10))
        val overFirm = calculator.calculate(base.copy(pressureBiasPercent = 30))

        assertTrue(abs((plush.front.pressureBar / neutral.front.pressureBar) - 0.90) < 0.005)
        assertTrue(abs((firm.rear.pressureBar / neutral.rear.pressureBar) - 1.10) < 0.005)
        assertEquals(firm.front.pressureMbar, overFirm.front.pressureMbar, 0.01)
        assertEquals(firm.rear.pressureMbar, overFirm.rear.pressureMbar, 0.01)
    }

    @Test
    fun `printed tire sidewall min and max clamp safely and never override hookless ceiling`() {
        // Max sidewall limit lower than calculated pressure clamps and raises warning
        val maxClamped = calculator.calculate(
            PressureCalculationInput(
                riderWeightKg = 90.0,
                bikeWeightKg = 10.0,
                rideStyle = RideStyle.GRAVEL,
                surfaceCondition = SurfaceCondition.DRY,
                frontTire = TireConfig(40.0, maxPressureBar = 2.4),
                rearTire = TireConfig(40.0, maxPressureBar = 2.4),
                frontWheel = WheelConfig(innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET),
                rearWheel = WheelConfig(innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET)
            )
        )
        assertTrue(maxClamped.hasSidewallMaxWarning)
        assertTrue(maxClamped.rear.isSidewallMaxExceeded)
        assertEquals(2.4, maxClamped.rear.pressureBar, 0.001)
        assertEquals(2.4, maxClamped.activeSidewallMaxThresholdBar!!, 0.001)

        // Min sidewall limit higher than calculated pressure raises floor and warning
        val minRaised = calculator.calculate(
            PressureCalculationInput(
                riderWeightKg = 55.0,
                bikeWeightKg = 8.0,
                rideStyle = RideStyle.GRAVEL,
                surfaceCondition = SurfaceCondition.DRY,
                frontTire = TireConfig(45.0, minPressureBar = 3.0),
                rearTire = TireConfig(45.0, minPressureBar = 3.0),
                frontWheel = WheelConfig(innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET),
                rearWheel = WheelConfig(innerRimWidthMm = 23.0, rimType = RimType.TUBELESS_CROCHET)
            )
        )
        assertTrue(minRaised.hasSidewallMinWarning)
        assertTrue(minRaised.front.isSidewallMinUnderflow)
        assertEquals(3.0, minRaised.front.pressureBar, 0.001)
        assertEquals(3.0, minRaised.activeSidewallMinThresholdBar!!, 0.001)

        // Hookless ceiling (5.0 bar on 28mm) MUST NEVER be overridden even if user sets minPressureBar = 6.0
        val hooklessVsMin = calculator.calculate(
            PressureCalculationInput(
                riderWeightKg = 85.0,
                bikeWeightKg = 8.0,
                rideStyle = RideStyle.ROAD,
                surfaceCondition = SurfaceCondition.DRY,
                frontTire = TireConfig(28.0, minPressureBar = 6.0),
                rearTire = TireConfig(28.0, minPressureBar = 6.0),
                frontWheel = WheelConfig(innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE),
                rearWheel = WheelConfig(innerRimWidthMm = 21.0, rimType = RimType.TUBELESS_STRAIGHT_SIDE),
                pressureBiasPercent = 10
            )
        )
        assertTrue(hooklessVsMin.hasHooklessWarning)
        assertEquals(5.0, hooklessVsMin.front.pressureBar, 0.001)
        assertEquals(5.0, hooklessVsMin.rear.pressureBar, 0.001)
    }
}
