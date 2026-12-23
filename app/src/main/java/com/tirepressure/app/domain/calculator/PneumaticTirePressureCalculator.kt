package com.tirepressure.app.domain.calculator

import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.util.UnitConverter
import com.tirepressure.app.domain.model.*
import kotlin.math.pow

/**
 * Independent, open-source SI-metric pneumatic tire pressure calculation engine (v2).
 *
 * Computes starting front and rear wheel pressures (in bar / PSI / kPa / mbar) from first principles:
 * 1. Per-axle dynamic wheel load combining discipline weight balance + braking/cornering transfer
 *    and rear-biased luggage distribution (25% front / 75% rear).
 * 2. Wheel bead-seat diameter and effective inflated tire width via a continuous piecewise-linear
 *    ISO/ETRTO 2024 nominal measuring rim width curve.
 * 3. Riding discipline, rim bed architecture, tire casing compliance, and discipline-aware
 *    surface condition scaling (Dry, Wet, Mud / Fat-Bike Snow).
 * 4. High-pressure road surface-impedance soft knee (> 5.5 bar), physical bead-retention minimum
 *    floor, Option A safety-capped ETRTO hookless ceilings, and gap-free 13–110 mm ETRTO 2024
 *    rim-to-tire compatibility bounds.
 */
class PneumaticTirePressureCalculator : TirePressureCalculator {

    companion object {
        // Core SI-metric pneumatic volume & deflection scaling constants
        private const val REF_PRESSURE_BAR = 4.24
        private const val REF_TIRE_WIDTH_MM = 30.0
        private const val REF_WHEEL_PLUS_TIRE_MM = 652.0
        private const val REF_SYSTEM_MASS_KG = 80.0
        private const val REF_ROAD_REAR_SHARE = 0.532
        private const val REF_REAR_LOAD_KG = REF_SYSTEM_MASS_KG * REF_ROAD_REAR_SHARE // 42.56 kg
        private const val WIDTH_EXPONENT = -1.30
        private const val DIAMETER_EXPONENT = -1.30
        private const val MASS_EXPONENT = 0.58
        private const val RIM_WIDTH_INFLUENCE = 0.38
        private const val MAX_RIM_DELTA_MM = 15.0

        // Rear-biased luggage axle load distribution (panniers, saddle bags, racks, child seats)
        private const val LUGGAGE_FRONT_SHARE = 0.25
        private const val LUGGAGE_REAR_SHARE = 0.75

        // High-pressure asphalt surface-impedance soft knee & hard structural limits
        private const val IMPEDANCE_KNEE_BAR = 5.5
        private const val IMPEDANCE_DAMPING = 0.12
        private const val HARD_MAX_CLINCHER_BAR = 8.5
        private const val HARD_MAX_TUBULAR_BAR = 10.0

        private data class DisciplineProfile(
            val disciplineMultiplier: Double,
            val frontDynamicLoadShare: Double,
            val wetMultiplier: Double,
            val mudSnowMultiplier: Double
        )

        private val DISCIPLINE_PROFILES = mapOf(
            RideStyle.ROAD to DisciplineProfile(1.00, 0.468, 0.90, 0.85),
            RideStyle.GRAVEL to DisciplineProfile(0.90, 0.458, 0.90, 0.82),
            RideStyle.CYCLOCROSS to DisciplineProfile(0.58, 0.458, 0.92, 0.82),
            RideStyle.XC_MTB to DisciplineProfile(0.92, 0.452, 0.90, 0.84),
            RideStyle.TRAIL_MTB to DisciplineProfile(1.03, 0.445, 0.92, 0.85),
            RideStyle.ENDURO_MTB to DisciplineProfile(1.09, 0.440, 0.92, 0.85),
            RideStyle.DOWNHILL_MTB to DisciplineProfile(1.16, 0.438, 0.92, 0.86),
            RideStyle.FAT_BIKE to DisciplineProfile(0.94, 0.458, 0.88, 0.55),
            RideStyle.COMMUTE to DisciplineProfile(0.96, 0.435, 0.90, 0.85)
        )

        fun getDisciplineMultiplier(
            discipline: RideStyle,
            @Suppress("UNUSED_PARAMETER") tireWidthMm: Double = 0.0
        ): Double = DISCIPLINE_PROFILES[discipline]?.disciplineMultiplier ?: 1.00

        fun getFrontDynamicLoadShare(discipline: RideStyle): Double =
            DISCIPLINE_PROFILES[discipline]?.frontDynamicLoadShare ?: 0.468

        fun getSurfaceMultiplier(discipline: RideStyle, surface: SurfaceCondition): Double {
            val profile = DISCIPLINE_PROFILES[discipline] ?: return 1.00
            return when (surface) {
                SurfaceCondition.DRY -> 1.00
                SurfaceCondition.WET -> profile.wetMultiplier
                SurfaceCondition.SNOW -> profile.mudSnowMultiplier
            }
        }

        // Rim bed & setup multipliers (hookless beds unified; innerRimWidthMm models extra volume)
        val RIM_TYPE_MULTIPLIERS = mapOf(
            RimType.TUBELESS_CROCHET to 1.03,
            RimType.TUBELESS_STRAIGHT_SIDE to 0.96,
            RimType.WIDE_AERO_HOOKLESS to 0.96,
            RimType.TUBES to 1.05,
            RimType.TUBULAR to 1.08
        )

        /**
         * Returns the rim bed multiplier for a given riding discipline.
         * Cyclocross tubulars safely operate lower (0.82) without pinch or burp risk, while
         * Cyclocross inner tubes add a small extra pinch-flat buffer (1.06).
         */
        fun getRimTypeMultiplier(discipline: RideStyle, rimType: RimType): Double {
            if (discipline == RideStyle.CYCLOCROSS) {
                if (rimType == RimType.TUBULAR) return 0.82
                if (rimType == RimType.TUBES) return 1.06
            }
            return RIM_TYPE_MULTIPLIERS[rimType] ?: 1.0
        }

        // Tire casing stiffness / compliance multipliers
        val CASING_MULTIPLIERS = mapOf(
            TireCasing.STANDARD to 1.00,
            TireCasing.THIN to 1.025,
            TireCasing.REINFORCED to 0.95,
            TireCasing.DOUBLE to 0.90
        )

        // Continuous ISO/ETRTO 2024 nominal measuring rim width anchors (tireWidthMm -> nominalRimWidthMm)
        private val NOMINAL_RIM_ANCHORS = listOf(
            18.0 to 15.0,  // Narrow track / vintage road (15C)
            23.0 to 17.0,  // Classic road (17C)
            28.0 to 19.0,  // ISO 28 mm road measuring rim (19C)
            32.0 to 21.0,  // Endurance / all-road (21C)
            40.0 to 23.0,  // Gravel standard (23C)
            50.0 to 25.0,  // Wide gravel / 2.0" XC (25C)
            58.0 to 28.0,  // Modern XC 2.25"-2.3" (28C)
            64.0 to 30.0,  // Modern Trail / Enduro / DH 2.4"-2.5" (30C)
            72.0 to 36.0,  // Plus MTB 2.8" (35-36C)
            78.0 to 42.0,  // Plus MTB 3.0" (40-45C)
            96.0 to 65.0,  // Fat Bike 3.8" (65C)
            115.0 to 82.0, // Fat Bike 4.5" (80-85C)
            130.0 to 95.0  // XXL Snow Fat Bike 5.05" (95C)
        )

        /**
         * Returns the continuous ISO/ETRTO 2024 nominal measuring inner rim width (in mm)
         * via piecewise-linear interpolation, avoiding discrete step jumps or Plus-MTB slope stalls.
         */
        fun getReferenceRimWidth(tireWidthMm: Double): Double {
            if (tireWidthMm <= NOMINAL_RIM_ANCHORS.first().first) {
                return NOMINAL_RIM_ANCHORS.first().second
            }
            if (tireWidthMm >= NOMINAL_RIM_ANCHORS.last().first) {
                return NOMINAL_RIM_ANCHORS.last().second
            }
            for (i in 0 until NOMINAL_RIM_ANCHORS.lastIndex) {
                val (x0, y0) = NOMINAL_RIM_ANCHORS[i]
                val (x1, y1) = NOMINAL_RIM_ANCHORS[i + 1]
                if (tireWidthMm <= x1) {
                    val fraction = (tireWidthMm - x0) / (x1 - x0)
                    return y0 + fraction * (y1 - y0)
                }
            }
            return NOMINAL_RIM_ANCHORS.last().second
        }

        /**
         * Physical bead-retention and rim-strike lower safety envelope (in bar).
         * Prevents ultra-light riders or Mud combinations from recommending unrideable pressures.
         */
        fun getMinSafePressureBar(
            effectiveTireWidthMm: Double,
            rimType: RimType,
            discipline: RideStyle
        ): Double {
            val baseMin = 2.60 * (effectiveTireWidthMm.coerceAtLeast(18.0) / 28.0).pow(-1.35)
            val rimFactor = when (rimType) {
                RimType.TUBES -> 1.12
                RimType.TUBULAR -> 0.85
                else -> 1.00
            }
            val styleFactor = when (discipline) {
                RideStyle.CYCLOCROSS -> 0.68
                RideStyle.FAT_BIKE -> 0.82
                else -> 1.00
            }
            return (baseMin * rimFactor * styleFactor).coerceAtLeast(0.35)
        }

        // Gap-free ETRTO / ISO 5775 maximum pressure ceilings for hookless rims (in mbar)
        private data class HooklessLimit(val minTireMm: Double, val maxTireMm: Double, val maxPressureMbar: Double)
        private val HOOKLESS_SAFETY_LIMITS = listOf(
            HooklessLimit(0.0, 25.0, 5500.0),
            HooklessLimit(25.0, 30.0, 5000.0), // 5.0 bar (72.5 psi) ETRTO threshold
            HooklessLimit(30.0, 35.0, 4500.0),
            HooklessLimit(35.0, 40.0, 4000.0),
            HooklessLimit(40.0, 45.0, 3500.0),
            HooklessLimit(45.0, 55.0, 3000.0),
            HooklessLimit(55.0, 65.0, 2500.0),
            HooklessLimit(65.0, 75.0, 2000.0),
            HooklessLimit(75.0, Double.POSITIVE_INFINITY, 1500.0)
        )

        /**
         * Returns the maximum safe pressure ceiling (in mbar) for hookless rims at the given tire width.
         */
        fun getHooklessMaxPressureMbar(tireWidthMm: Double): Double {
            val found = HOOKLESS_SAFETY_LIMITS.find { tireWidthMm >= it.minTireMm && tireWidthMm < it.maxTireMm }
            return found?.maxPressureMbar ?: 1500.0
        }

        // Gap-free continuous ETRTO 2024 / ISO 5775-1 rim-to-tire compatibility envelope (13..110 mm)
        private data class RimCompatibilityAnchor(
            val rimMm: Double,
            val minTireMm: Double,
            val maxTireMm: Double
        )

        private val ETRTO_COMPATIBILITY_ANCHORS = listOf(
            RimCompatibilityAnchor(13.0, 18.0, 35.0),
            RimCompatibilityAnchor(15.0, 20.0, 40.0),
            RimCompatibilityAnchor(17.0, 22.0, 50.0),
            RimCompatibilityAnchor(19.0, 23.0, 57.0),
            RimCompatibilityAnchor(21.0, 25.0, 62.0),
            RimCompatibilityAnchor(23.0, 28.0, 65.0),
            RimCompatibilityAnchor(25.0, 29.0, 71.0),
            RimCompatibilityAnchor(30.0, 35.0, 76.0),
            RimCompatibilityAnchor(32.0, 38.0, 80.0),
            RimCompatibilityAnchor(35.0, 50.0, 85.0),
            RimCompatibilityAnchor(45.0, 60.0, 102.0),
            RimCompatibilityAnchor(65.0, 85.0, 122.0),
            RimCompatibilityAnchor(80.0, 94.0, 132.0),
            RimCompatibilityAnchor(110.0, 115.0, 150.0)
        )

        /**
         * Returns the continuous, gap-free ETRTO 2024 compatible tire width range (minMm to maxMm)
         * for any inner rim width and rim bed type, including hookless minimum tire safety rules.
         */
        fun getCompatibleTireWidthRange(
            innerRimWidthMm: Double,
            rimType: RimType
        ): Pair<Double, Double> {
            val (baseMin, baseMax) = when {
                innerRimWidthMm <= ETRTO_COMPATIBILITY_ANCHORS.first().rimMm -> {
                    val first = ETRTO_COMPATIBILITY_ANCHORS.first()
                    first.minTireMm to first.maxTireMm
                }
                innerRimWidthMm >= ETRTO_COMPATIBILITY_ANCHORS.last().rimMm -> {
                    val last = ETRTO_COMPATIBILITY_ANCHORS.last()
                    last.minTireMm to last.maxTireMm
                }
                else -> {
                    var result = ETRTO_COMPATIBILITY_ANCHORS.last().let { it.minTireMm to it.maxTireMm }
                    for (i in 0 until ETRTO_COMPATIBILITY_ANCHORS.lastIndex) {
                        val a0 = ETRTO_COMPATIBILITY_ANCHORS[i]
                        val a1 = ETRTO_COMPATIBILITY_ANCHORS[i + 1]
                        if (innerRimWidthMm <= a1.rimMm) {
                            val t = (innerRimWidthMm - a0.rimMm) / (a1.rimMm - a0.rimMm)
                            val minT = a0.minTireMm + t * (a1.minTireMm - a0.minTireMm)
                            val maxT = a0.maxTireMm + t * (a1.maxTireMm - a0.maxTireMm)
                            result = minT to maxT
                            break
                        }
                    }
                    result
                }
            }

            var minTire = baseMin
            if (rimType.isHookless) {
                // ETRTO 2024 straight-side hookless safety floor (e.g., 25C hookless -> >= 29 mm)
                minTire = maxOf(minTire, 25.0, innerRimWidthMm + 4.0)
            }
            if (rimType == RimType.WIDE_AERO_HOOKLESS || (rimType.isHookless && innerRimWidthMm >= 30.0)) {
                // Wide Aero Hookless (32C+) / wide hookless gravel & MTB bead retention floor
                minTire = maxOf(minTire, 38.0, innerRimWidthMm + 6.0)
            }

            return minTire to maxOf(minTire, baseMax)
        }
    }

    override fun calculate(input: PressureCalculationInput): PressureCalculationResult {
        val totalWeightKg = input.riderWeightKg + input.bikeWeightKg + input.luggageWeightKg

        val frontResult = calculateWheelPressure(
            riderAndBikeWeightKg = input.riderWeightKg + input.bikeWeightKg,
            luggageWeightKg = input.luggageWeightKg,
            discipline = input.rideStyle,
            tireConfig = input.frontTire,
            wheelConfig = input.frontWheel,
            surface = input.surfaceCondition,
            isFront = true,
            pressureBiasPercent = input.pressureBiasPercent
        )

        val rearResult = calculateWheelPressure(
            riderAndBikeWeightKg = input.riderWeightKg + input.bikeWeightKg,
            luggageWeightKg = input.luggageWeightKg,
            discipline = input.rideStyle,
            tireConfig = input.rearTire,
            wheelConfig = input.rearWheel,
            surface = input.surfaceCondition,
            isFront = false,
            pressureBiasPercent = input.pressureBiasPercent
        )

        return PressureCalculationResult(
            front = frontResult,
            rear = rearResult,
            totalSystemWeightKg = totalWeightKg,
            rideStyle = input.rideStyle,
            surfaceCondition = input.surfaceCondition,
            hasHooklessWarning = frontResult.isHooklessExceeded || rearResult.isHooklessExceeded,
            hasCompatibilityWarning = frontResult.isIncompatibleRimTire || rearResult.isIncompatibleRimTire,
            hasSidewallMaxWarning = frontResult.isSidewallMaxExceeded || rearResult.isSidewallMaxExceeded,
            hasSidewallMinWarning = frontResult.isSidewallMinUnderflow || rearResult.isSidewallMinUnderflow
        )
    }

    private fun calculateWheelPressure(
        riderAndBikeWeightKg: Double,
        luggageWeightKg: Double,
        discipline: RideStyle,
        tireConfig: TireConfig,
        wheelConfig: WheelConfig,
        surface: SurfaceCondition,
        isFront: Boolean,
        pressureBiasPercent: Int = 0
    ): WheelPressureResult {
        // 1. Effective inflated tire width adjusted for actual inner rim width (bounded delta)
        val refRimWidth = getReferenceRimWidth(tireConfig.widthMm)
        val rimDelta = (wheelConfig.innerRimWidthMm - refRimWidth).coerceIn(-MAX_RIM_DELTA_MM, MAX_RIM_DELTA_MM)
        val effectiveTireWidth = (tireConfig.widthMm + RIM_WIDTH_INFLUENCE * rimDelta).coerceAtLeast(10.0)

        // 2. Per-axle dynamic wheel load (posture + braking/cornering transfer + rear-biased luggage)
        val frontShare = getFrontDynamicLoadShare(discipline)
        val axleShare = if (isFront) frontShare else (1.0 - frontShare)
        val luggageShare = if (isFront) LUGGAGE_FRONT_SHARE else LUGGAGE_REAR_SHARE
        val wheelLoadKg = (axleShare * riderAndBikeWeightKg + luggageShare * luggageWeightKg).coerceAtLeast(5.0)

        // 3. SI-metric pneumatic volume & wheel-load deflection core
        val diameterMm = wheelConfig.diameter.diameterMm
        val baseBar = REF_PRESSURE_BAR *
            (effectiveTireWidth / REF_TIRE_WIDTH_MM).pow(WIDTH_EXPONENT) *
            ((diameterMm + effectiveTireWidth) / REF_WHEEL_PLUS_TIRE_MM).pow(DIAMETER_EXPONENT) *
            (wheelLoadKg / REF_REAR_LOAD_KG).pow(MASS_EXPONENT)

        // 4. Apply discipline, rim bed, casing, surface, and optional personal feel bias multipliers
        val disciplineMultiplier = getDisciplineMultiplier(discipline, tireConfig.widthMm)
        val rimMultiplier = getRimTypeMultiplier(discipline, wheelConfig.rimType)
        val casingMultiplier = CASING_MULTIPLIERS[tireConfig.casing] ?: 1.0
        val surfaceMultiplier = getSurfaceMultiplier(discipline, surface)
        val biasMultiplier = 1.0 + (pressureBiasPercent.coerceIn(-10, 10) / 100.0)

        var rawBar = baseBar * disciplineMultiplier * rimMultiplier * casingMultiplier * surfaceMultiplier * biasMultiplier

        // 5. High-pressure road surface-impedance soft knee (> 5.5 bar) & structural hard ceiling
        if (rawBar > IMPEDANCE_KNEE_BAR) {
            val excess = rawBar - IMPEDANCE_KNEE_BAR
            rawBar = IMPEDANCE_KNEE_BAR + (excess / (1.0 + IMPEDANCE_DAMPING * excess))
        }
        val structuralMaxBar = if (wheelConfig.rimType == RimType.TUBULAR) HARD_MAX_TUBULAR_BAR else HARD_MAX_CLINCHER_BAR
        rawBar = rawBar.coerceAtMost(structuralMaxBar)

        // 6. Physical bead-retention & rim-strike minimum safe floor
        val minSafeBar = getMinSafePressureBar(effectiveTireWidth, wheelConfig.rimType, discipline)
        val uncappedBar = rawBar.coerceAtLeast(minSafeBar)
        val uncappedMbar = uncappedBar * 1000.0

        // 7. Option A safety-first ETRTO hookless ceiling cap + warning
        var isHooklessExceeded = false
        var hooklessThresholdBar: Double? = null
        var finalMbar = uncappedMbar
        if (wheelConfig.rimType.isHookless) {
            val maxPressureMbar = getHooklessMaxPressureMbar(tireConfig.widthMm)
            hooklessThresholdBar = maxPressureMbar / 1000.0
            if (uncappedMbar >= maxPressureMbar) {
                isHooklessExceeded = true
                finalMbar = maxPressureMbar
            }
        }

        // 7b. Optional printed tire sidewall min / max limits (Option A safety-first clamp)
        val sidewallMaxBar = tireConfig.maxPressureBar?.takeIf { it > 0.0 }
        val sidewallMinBar = tireConfig.minPressureBar?.takeIf { it > 0.0 }
        val sidewallMaxMbar = sidewallMaxBar?.times(1000.0)
        val sidewallMinMbar = sidewallMinBar?.times(1000.0)
        var isSidewallMaxExceeded = false
        var isSidewallMinUnderflow = false
        if (sidewallMaxMbar != null && uncappedMbar > sidewallMaxMbar + 0.5) {
            isSidewallMaxExceeded = true
            finalMbar = minOf(finalMbar, sidewallMaxMbar)
        }
        if (sidewallMinMbar != null) {
            val upperSafetyCeilingMbar = minOf(
                hooklessThresholdBar?.times(1000.0) ?: Double.POSITIVE_INFINITY,
                sidewallMaxMbar ?: Double.POSITIVE_INFINITY
            )
            val effectiveFloorMbar = minOf(sidewallMinMbar, upperSafetyCeilingMbar)
            if (finalMbar < effectiveFloorMbar - 0.5) {
                isSidewallMinUnderflow = true
                finalMbar = effectiveFloorMbar
            }
        }

        // 8. Unit conversions from mbar canonical internal unit
        val pressureBar = UnitConverter.fromMbar(finalMbar, PressureUnit.BAR)
        val pressurePsi = UnitConverter.fromMbar(finalMbar, PressureUnit.PSI)
        val pressureKpa = UnitConverter.fromMbar(finalMbar, PressureUnit.KPA)

        // 9. Gap-free ETRTO 2024 rim-to-tire width compatibility check
        val (compatMinMm, compatMaxMm) = getCompatibleTireWidthRange(wheelConfig.innerRimWidthMm, wheelConfig.rimType)
        val isIncompatible = checkRimCompatibility(
            innerRimWidthMm = wheelConfig.innerRimWidthMm,
            tireWidthMm = tireConfig.widthMm,
            rimType = wheelConfig.rimType,
            compatMinMm = compatMinMm,
            compatMaxMm = compatMaxMm
        )

        return WheelPressureResult(
            pressureMbar = finalMbar,
            pressureBar = pressureBar,
            pressurePsi = pressurePsi,
            pressureKpa = pressureKpa,
            isHooklessExceeded = isHooklessExceeded,
            hooklessMaxThresholdBar = hooklessThresholdBar,
            isIncompatibleRimTire = isIncompatible,
            uncappedPressureMbar = uncappedMbar,
            minSafeThresholdBar = minSafeBar,
            compatibleTireMinMm = compatMinMm,
            compatibleTireMaxMm = compatMaxMm,
            isSidewallMaxExceeded = isSidewallMaxExceeded,
            isSidewallMinUnderflow = isSidewallMinUnderflow,
            sidewallMaxBar = sidewallMaxBar,
            sidewallMinBar = sidewallMinBar
        )
    }

    private fun checkRimCompatibility(
        innerRimWidthMm: Double,
        tireWidthMm: Double,
        rimType: RimType,
        compatMinMm: Double,
        compatMaxMm: Double
    ): Boolean {
        if (innerRimWidthMm >= tireWidthMm) return true
        if (rimType == RimType.WIDE_AERO_HOOKLESS && innerRimWidthMm < 25.0) return true
        return tireWidthMm < compatMinMm - 0.05 || tireWidthMm > compatMaxMm + 0.05
    }
}
