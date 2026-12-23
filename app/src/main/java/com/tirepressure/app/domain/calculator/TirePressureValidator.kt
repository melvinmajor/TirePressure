package com.tirepressure.app.domain.calculator

import com.tirepressure.app.domain.model.PressureCalculationInput
import com.tirepressure.app.domain.model.TireConfig
import com.tirepressure.app.domain.model.ValidationError
import com.tirepressure.app.domain.model.ValidationErrorCode
import com.tirepressure.app.domain.model.ValidationResult
import com.tirepressure.app.domain.model.WheelConfig

object TirePressureValidator {

    const val MIN_RIDER_WEIGHT_KG = 25.0
    const val MAX_RIDER_WEIGHT_KG = 200.0
    const val MIN_BIKE_WEIGHT_KG = 4.0
    const val MAX_BIKE_WEIGHT_KG = 45.0
    const val MIN_LUGGAGE_WEIGHT_KG = 0.0
    const val MAX_LUGGAGE_WEIGHT_KG = 60.0
    const val MIN_TIRE_WIDTH_MM = 18.0
    const val MAX_TIRE_WIDTH_MM = 135.0
    const val MIN_RIM_WIDTH_MM = 13.0
    const val MAX_RIM_WIDTH_MM = 110.0
    const val MIN_SIDEWALL_BAR = 0.2
    const val MAX_SIDEWALL_BAR = 15.0

    fun validateRiderWeightKg(weightKg: Double?): ValidationError? {
        if (weightKg == null || !weightKg.isFinite() || weightKg <= 0.0) {
            return ValidationError(
                field = "riderWeight",
                message = "Rider weight must be between 25 and 200 kg.",
                code = ValidationErrorCode.RIDER_WEIGHT_OUT_OF_RANGE
            )
        }
        if (weightKg < MIN_RIDER_WEIGHT_KG || weightKg > MAX_RIDER_WEIGHT_KG) {
            return ValidationError(
                field = "riderWeight",
                message = "Rider weight must be between 25 and 200 kg.",
                code = ValidationErrorCode.RIDER_WEIGHT_OUT_OF_RANGE
            )
        }
        return null
    }

    fun validateBikeWeightKg(weightKg: Double?): ValidationError? {
        if (weightKg == null || !weightKg.isFinite() || weightKg <= 0.0) {
            return ValidationError(
                field = "bikeWeight",
                message = "Bike weight must be between 4 and 45 kg.",
                code = ValidationErrorCode.BIKE_WEIGHT_OUT_OF_RANGE
            )
        }
        if (weightKg < MIN_BIKE_WEIGHT_KG || weightKg > MAX_BIKE_WEIGHT_KG) {
            return ValidationError(
                field = "bikeWeight",
                message = "Bike weight must be between 4 and 45 kg.",
                code = ValidationErrorCode.BIKE_WEIGHT_OUT_OF_RANGE
            )
        }
        return null
    }

    fun validateLuggageWeightKg(weightKg: Double?): ValidationError? {
        if (weightKg == null || !weightKg.isFinite() || weightKg < MIN_LUGGAGE_WEIGHT_KG || weightKg > MAX_LUGGAGE_WEIGHT_KG) {
            return ValidationError(
                field = "luggageWeight",
                message = "Luggage weight must be between 0 and 60 kg.",
                code = ValidationErrorCode.LUGGAGE_WEIGHT_OUT_OF_RANGE
            )
        }
        return null
    }

    fun validateWheelBounds(
        fieldPrefix: String,
        tire: TireConfig,
        wheel: WheelConfig
    ): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        // Tire width
        if (!tire.widthMm.isFinite() || tire.widthMm < MIN_TIRE_WIDTH_MM || tire.widthMm > MAX_TIRE_WIDTH_MM) {
            errors.add(
                ValidationError(
                    field = "${fieldPrefix}TireWidth",
                    message = "Tire width must be between 18 and 135 mm.",
                    code = ValidationErrorCode.TIRE_WIDTH_OUT_OF_RANGE
                )
            )
        }

        // Inner rim width & rim < tire check
        if (!wheel.innerRimWidthMm.isFinite() || wheel.innerRimWidthMm < MIN_RIM_WIDTH_MM || wheel.innerRimWidthMm > MAX_RIM_WIDTH_MM) {
            errors.add(
                ValidationError(
                    field = "${fieldPrefix}RimWidth",
                    message = "Inner rim width must be between 13 and 110 mm.",
                    code = ValidationErrorCode.RIM_WIDTH_OUT_OF_RANGE
                )
            )
        } else if (tire.widthMm.isFinite() && tire.widthMm > 0.0 && wheel.innerRimWidthMm >= tire.widthMm) {
            errors.add(
                ValidationError(
                    field = "${fieldPrefix}RimWidth",
                    message = "Inner rim width cannot be wider than the tire.",
                    code = ValidationErrorCode.RIM_WIDER_THAN_TIRE
                )
            )
        }

        // Optional printed tire sidewall pressure bounds
        val minBar = tire.minPressureBar
        val maxBar = tire.maxPressureBar
        val minInvalid = minBar != null && (!minBar.isFinite() || minBar < MIN_SIDEWALL_BAR || minBar > MAX_SIDEWALL_BAR)
        val maxInvalid = maxBar != null && (!maxBar.isFinite() || maxBar < MIN_SIDEWALL_BAR || maxBar > MAX_SIDEWALL_BAR)
        if (minInvalid || maxInvalid) {
            errors.add(
                ValidationError(
                    field = "${fieldPrefix}SidewallPressure",
                    message = "Sidewall pressure limits must be between 0.2 and 15 bar.",
                    code = ValidationErrorCode.SIDEWALL_PRESSURE_INVALID
                )
            )
        } else if (minBar != null && maxBar != null && minBar >= maxBar) {
            errors.add(
                ValidationError(
                    field = "${fieldPrefix}SidewallPressure",
                    message = "Minimum sidewall pressure must be lower than maximum.",
                    code = ValidationErrorCode.SIDEWALL_MIN_GE_MAX
                )
            )
        }

        return errors
    }

    fun validate(input: PressureCalculationInput): ValidationResult {
        val errors = mutableListOf<ValidationError>()

        validateRiderWeightKg(input.riderWeightKg)?.let { errors.add(it) }
        validateBikeWeightKg(input.bikeWeightKg)?.let { errors.add(it) }
        validateLuggageWeightKg(input.luggageWeightKg)?.let { errors.add(it) }
        errors.addAll(validateWheelBounds("front", input.frontTire, input.frontWheel))
        errors.addAll(validateWheelBounds("rear", input.rearTire, input.rearWheel))

        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }
}
