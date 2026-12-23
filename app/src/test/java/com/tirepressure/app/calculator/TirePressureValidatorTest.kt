package com.tirepressure.app.calculator

import com.tirepressure.app.domain.calculator.TirePressureValidator
import com.tirepressure.app.domain.model.*
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TirePressureValidatorTest {

    @Test
    fun testValidConfigurationPasses() {
        val input = PressureCalculationInput(
            riderWeightKg = 75.0,
            bikeWeightKg = 8.0,
            luggageWeightKg = 2.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(28.0),
            rearTire = TireConfig(28.0),
            frontWheel = WheelConfig(innerRimWidthMm = 21.0),
            rearWheel = WheelConfig(innerRimWidthMm = 21.0)
        )

        val result = TirePressureValidator.validate(input)
        assertTrue("La configuration valide doit être acceptée", result.isValid)
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun testNegativeOrZeroWeightsRejected() {
        val input = PressureCalculationInput(
            riderWeightKg = 0.0,
            bikeWeightKg = -5.0,
            luggageWeightKg = -1.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(28.0),
            rearTire = TireConfig(28.0),
            frontWheel = WheelConfig(innerRimWidthMm = 21.0),
            rearWheel = WheelConfig(innerRimWidthMm = 21.0)
        )

        val result = TirePressureValidator.validate(input)
        assertFalse("Les poids négatifs ou nuls doivent être rejetés", result.isValid)
        assertTrue(result.errors.any { it.field == "riderWeight" })
        assertTrue(result.errors.any { it.field == "bikeWeight" })
        assertTrue(result.errors.any { it.field == "luggageWeight" })
    }

    @Test
    fun testRimWiderThanTireRejected() {
        // Une jante de 30mm avec un pneu de 25mm est dangereuse et physiquement impossible
        val input = PressureCalculationInput(
            riderWeightKg = 75.0,
            bikeWeightKg = 8.0,
            rideStyle = RideStyle.ROAD,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(25.0),
            rearTire = TireConfig(25.0),
            frontWheel = WheelConfig(innerRimWidthMm = 30.0),
            rearWheel = WheelConfig(innerRimWidthMm = 30.0)
        )

        val result = TirePressureValidator.validate(input)
        assertFalse(result.isValid)
        assertTrue(result.errors.any { it.field == "frontRimWidth" })
        assertTrue(result.errors.any { it.field == "rearRimWidth" })
    }

    @Test
    fun testUpdatedCargoAndLightweightBoundsAccepted() {
        val heavyCargoEbike = PressureCalculationInput(
            riderWeightKg = 25.0,
            bikeWeightKg = 45.0,
            luggageWeightKg = 10.0,
            rideStyle = RideStyle.COMMUTE,
            surfaceCondition = SurfaceCondition.DRY,
            frontTire = TireConfig(55.0),
            rearTire = TireConfig(55.0),
            frontWheel = WheelConfig(innerRimWidthMm = 25.0),
            rearWheel = WheelConfig(innerRimWidthMm = 25.0)
        )
        assertTrue(TirePressureValidator.validate(heavyCargoEbike).isValid)
    }

    @Test
    fun testSidewallLimitsAndSingleFieldHelpers() {
        assertTrue(TirePressureValidator.validateRiderWeightKg(24.9) != null)
        assertTrue(TirePressureValidator.validateRiderWeightKg(75.0) == null)
        assertTrue(TirePressureValidator.validateBikeWeightKg(0.5) != null)
        assertTrue(TirePressureValidator.validateBikeWeightKg(8.5) == null)
        assertTrue(TirePressureValidator.validateLuggageWeightKg(65.0) != null)
        assertTrue(TirePressureValidator.validateLuggageWeightKg(0.0) == null)

        val validSidewall = TirePressureValidator.validateWheelBounds(
            fieldPrefix = "front",
            tire = TireConfig(40.0, minPressureBar = 2.0, maxPressureBar = 4.5),
            wheel = WheelConfig(innerRimWidthMm = 23.0)
        )
        assertTrue(validSidewall.isEmpty())

        val invertedSidewall = TirePressureValidator.validateWheelBounds(
            fieldPrefix = "rear",
            tire = TireConfig(40.0, minPressureBar = 4.5, maxPressureBar = 4.0),
            wheel = WheelConfig(innerRimWidthMm = 23.0)
        )
        assertTrue(invertedSidewall.any { it.code == ValidationErrorCode.SIDEWALL_MIN_GE_MAX })

        val outOfRangeSidewall = TirePressureValidator.validateWheelBounds(
            fieldPrefix = "front",
            tire = TireConfig(40.0, minPressureBar = 0.05, maxPressureBar = 20.0),
            wheel = WheelConfig(innerRimWidthMm = 23.0)
        )
        assertTrue(outOfRangeSidewall.any { it.code == ValidationErrorCode.SIDEWALL_PRESSURE_INVALID })
    }
}

