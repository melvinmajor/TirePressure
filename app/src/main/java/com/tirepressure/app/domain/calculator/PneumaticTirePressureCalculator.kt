package com.tirepressure.app.domain.calculator

import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.core.util.UnitConverter
import com.tirepressure.app.domain.model.*
import kotlin.math.pow

/**
 * Independent, open-source SI-metric pneumatic tire pressure calculation engine.
 *
 * Computes starting front and rear wheel pressures (in bar / PSI / kPa / mbar) from:
 * 1. Wheel bead-seat diameter, effective inflated tire width (via a continuous piecewise-linear
 *    ISO/ETRTO nominal measuring rim width curve), and total system mass (rider + bike + luggage).
 * 2. Riding discipline, rim bed architecture, tire casing compliance, and surface condition.
 * 3. ETRTO / ISO 5775 hookless maximum pressure ceilings and rim-to-tire width compatibility bounds.
 */
class PneumaticTirePressureCalculator : TirePressureCalculator {

    companion object {
        // Pure SI-metric pneumatic volume & deflection scaling constants
        private const val REF_PRESSURE_BAR = 4.24
        private const val REF_TIRE_WIDTH_MM = 30.0
        private const val REF_WHEEL_PLUS_TIRE_MM = 652.0
        private const val REF_SYSTEM_MASS_KG = 80.0
        private const val WIDTH_EXPONENT = -1.30
        private const val DIAMETER_EXPONENT = -1.30
        private const val MASS_EXPONENT = 0.48
        private const val RIM_WIDTH_INFLUENCE = 0.38
        private const val FRONT_WHEEL_FACTOR = 0.94

        // Dynamic discipline multipliers
        fun getDisciplineMultiplier(
            discipline: RideStyle,
            @Suppress("UNUSED_PARAMETER") tireWidthMm: Double = 0.0
        ): Double {
            return when (discipline) {
                RideStyle.ROAD -> 1.00
                RideStyle.GRAVEL -> 0.90
                RideStyle.CYCLOCROSS -> 0.60
                RideStyle.XC_MTB -> 0.90
                RideStyle.TRAIL_MTB -> 1.05
                RideStyle.ENDURO_MTB -> 1.05
                RideStyle.DOWNHILL_MTB -> 1.10
                RideStyle.FAT_BIKE -> 1.00
                RideStyle.COMMUTE -> 1.05
            }
        }

        // Rim bed & setup multipliers
        val RIM_TYPE_MULTIPLIERS = mapOf(
            RimType.TUBELESS_CROCHET to 1.03,
            RimType.TUBELESS_STRAIGHT_SIDE to 0.96,
            RimType.TUBES to 1.05,
            RimType.TUBULAR to 1.10,
            RimType.WIDE_AERO_HOOKLESS to 1.00
        )

        /**
         * Returns the rim bed multiplier for a given riding discipline.
         * Cyclocross tubulars safely operate at a lower multiplier (0.90) without pinch or burp risk.
         */
        fun getRimTypeMultiplier(discipline: RideStyle, rimType: RimType): Double {
            if (discipline == RideStyle.CYCLOCROSS && rimType == RimType.TUBULAR) {
                return 0.90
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

        // Surface grip & condition multipliers
        val SURFACE_MULTIPLIERS = mapOf(
            SurfaceCondition.DRY to 1.00,
            SurfaceCondition.WET to 0.90,
            SurfaceCondition.SNOW to 0.50
        )

        // Continuous ISO/ETRTO nominal measuring rim width anchors (tireWidthMm to nominalRimWidthMm)
        private val NOMINAL_RIM_ANCHORS = listOf(
            18.0 to 15.0,
            23.0 to 17.0,
            27.0 to 19.0,
            32.0 to 21.0,
            40.0 to 23.0,
            52.0 to 25.0,
            59.0 to 33.0,
            64.0 to 36.0,
            70.0 to 46.0,
            82.0 to 72.0,
            98.0 to 84.0,
            116.0 to 93.0,
            130.0 to 96.0
        )

        /**
         * Returns the continuous ISO/ETRTO nominal measuring inner rim width (in mm)
         * via piecewise-linear interpolation, avoiding discrete step jumps between tire widths.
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

        // ISO 5775 rim-to-tire width compatibility table
        private data class RimCompatibility(val minRim: Double, val maxRim: Double, val minTire: Double, val maxTire: Double)
        private val RIM_COMPATIBILITY_TABLE = listOf(
            RimCompatibility(19.0, 21.0, 25.0, 50.0),
            RimCompatibility(22.0, 25.0, 28.0, 65.0),
            RimCompatibility(26.0, 30.0, 35.0, 75.0),
            RimCompatibility(31.0, 35.0, 50.0, 85.0),
            RimCompatibility(36.0, 45.0, 60.0, 100.0),
            RimCompatibility(46.0, 100.0, 80.0, 135.0)
        )
    }

    override fun calculate(input: PressureCalculationInput): PressureCalculationResult {
        val totalWeightKg = input.riderWeightKg + input.bikeWeightKg + input.luggageWeightKg

        val frontResult = calculateWheelPressure(
            totalWeightKg = totalWeightKg,
            discipline = input.rideStyle,
            tireConfig = input.frontTire,
            wheelConfig = input.frontWheel,
            surface = input.surfaceCondition,
            isFront = true
        )

        val rearResult = calculateWheelPressure(
            totalWeightKg = totalWeightKg,
            discipline = input.rideStyle,
            tireConfig = input.rearTire,
            wheelConfig = input.rearWheel,
            surface = input.surfaceCondition,
            isFront = false
        )

        return PressureCalculationResult(
            front = frontResult,
            rear = rearResult,
            totalSystemWeightKg = totalWeightKg,
            rideStyle = input.rideStyle,
            surfaceCondition = input.surfaceCondition,
            hasHooklessWarning = frontResult.isHooklessExceeded || rearResult.isHooklessExceeded,
            hasCompatibilityWarning = frontResult.isIncompatibleRimTire || rearResult.isIncompatibleRimTire
        )
    }

    private fun calculateWheelPressure(
        totalWeightKg: Double,
        discipline: RideStyle,
        tireConfig: TireConfig,
        wheelConfig: WheelConfig,
        surface: SurfaceCondition,
        isFront: Boolean
    ): WheelPressureResult {
        // 1. Effective inflated tire width adjusted for actual inner rim width
        val refRimWidth = getReferenceRimWidth(tireConfig.widthMm)
        val effectiveTireWidth = (tireConfig.widthMm + RIM_WIDTH_INFLUENCE * (wheelConfig.innerRimWidthMm - refRimWidth))
            .coerceAtLeast(1.0)

        // 2. SI-metric pneumatic volume & mass scaling
        val diameterMm = wheelConfig.diameter.diameterMm
        val wheelPositionMultiplier = if (isFront) FRONT_WHEEL_FACTOR else 1.0
        val baseBar = REF_PRESSURE_BAR *
            (effectiveTireWidth / REF_TIRE_WIDTH_MM).pow(WIDTH_EXPONENT) *
            ((diameterMm + effectiveTireWidth) / REF_WHEEL_PLUS_TIRE_MM).pow(DIAMETER_EXPONENT) *
            (totalWeightKg / REF_SYSTEM_MASS_KG).pow(MASS_EXPONENT) *
            wheelPositionMultiplier

        // 3. Apply discipline, rim bed, casing, and surface multipliers
        val disciplineMultiplier = getDisciplineMultiplier(discipline, tireConfig.widthMm)
        val rimMultiplier = getRimTypeMultiplier(discipline, wheelConfig.rimType)
        val casingMultiplier = CASING_MULTIPLIERS[tireConfig.casing] ?: 1.0
        val surfaceMultiplier = SURFACE_MULTIPLIERS[surface] ?: 1.0

        val finalBar = baseBar * disciplineMultiplier * rimMultiplier * casingMultiplier * surfaceMultiplier

        // 4. Unit conversions from mbar canonical internal unit
        val pressureMbar = finalBar * 1000.0
        val pressureBar = UnitConverter.fromMbar(pressureMbar, PressureUnit.BAR)
        val pressurePsi = UnitConverter.fromMbar(pressureMbar, PressureUnit.PSI)
        val pressureKpa = UnitConverter.fromMbar(pressureMbar, PressureUnit.KPA)

        // 5. ETRTO hookless safety ceiling check
        var isHooklessExceeded = false
        var hooklessThresholdBar: Double? = null
        if (wheelConfig.rimType.isHookless) {
            val maxPressureMbar = getHooklessMaxPressureMbar(tireConfig.widthMm)
            hooklessThresholdBar = maxPressureMbar / 1000.0
            if (pressureMbar >= maxPressureMbar) {
                isHooklessExceeded = true
            }
        }

        // 6. ISO 5775 rim-to-tire width compatibility check
        val isIncompatible = checkRimCompatibility(wheelConfig.innerRimWidthMm, tireConfig.widthMm)

        return WheelPressureResult(
            pressureMbar = pressureMbar,
            pressureBar = pressureBar,
            pressurePsi = pressurePsi,
            pressureKpa = pressureKpa,
            isHooklessExceeded = isHooklessExceeded,
            hooklessMaxThresholdBar = hooklessThresholdBar,
            isIncompatibleRimTire = isIncompatible
        )
    }

    private fun checkRimCompatibility(innerRimWidthMm: Double, tireWidthMm: Double): Boolean {
        if (innerRimWidthMm >= tireWidthMm) return true
        val rule = RIM_COMPATIBILITY_TABLE.find {
            innerRimWidthMm >= it.minRim && innerRimWidthMm <= it.maxRim
        }
        return if (rule != null) {
            tireWidthMm < rule.minTire || tireWidthMm > rule.maxTire
        } else {
            false
        }
    }
}
