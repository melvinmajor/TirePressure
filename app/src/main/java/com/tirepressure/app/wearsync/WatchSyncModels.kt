package com.tirepressure.app.wearsync

import com.tirepressure.app.core.model.AppAccentColor
import com.tirepressure.app.core.model.PressureUnit
import com.tirepressure.app.domain.calculator.TirePressureCalculator
import com.tirepressure.app.domain.model.BikeProfile
import com.tirepressure.app.domain.model.PressureCalculationInput
import com.tirepressure.app.domain.model.RideStyle
import com.tirepressure.app.domain.model.SurfaceCondition
import kotlinx.serialization.Serializable

const val WATCH_SYNC_PATH = "/tirepressure/snapshot"
const val WATCH_SYNC_DATA_KEY = "payload_json"
const val WATCH_SYNC_REQUEST_PATH = "/tirepressure/request_sync"
const val WATCH_SYNC_SCHEMA_VERSION = 1

@Serializable
data class WatchSyncSnapshot(
    val schemaVersion: Int = WATCH_SYNC_SCHEMA_VERSION,
    val syncedAtEpochMs: Long,
    val pressureUnitSymbol: String,
    val accentColorId: String,
    val accentHex: Long,
    val languageCode: String,
    val bikes: List<WatchBikeSnapshot>,
    val phoneAppVersion: String? = null
)

@Serializable
data class WatchBikeSnapshot(
    val id: String,
    val name: String,
    val categoryName: String,
    val isFavorite: Boolean,
    val setups: List<WatchSetupSnapshot>
)

@Serializable
data class WatchSetupSnapshot(
    val id: String,
    val name: String,
    val isDefault: Boolean,
    val rideStyleLabel: String,
    val frontTireLabel: String,
    val rearTireLabel: String,
    val surfaces: List<WatchSurfacePressure>
)

@Serializable
data class WatchSurfacePressure(
    val conditionName: String,
    val frontFormatted: String,
    val rearFormatted: String,
    val frontHooklessWarning: Boolean,
    val rearHooklessWarning: Boolean,
    val frontCompatWarning: Boolean,
    val rearCompatWarning: Boolean,
    val frontSidewallWarning: Boolean = false,
    val rearSidewallWarning: Boolean = false
)

/**
 * Builds the compact, phone-authoritative snapshot synced to Wear OS.
 * Favorite bikes and default setups are placed first, and only the globally + per-setup
 * activated surface conditions are included so the watch reflects exact phone configuration.
 */
fun buildWatchSyncSnapshot(
    bikes: List<BikeProfile>,
    riderWeightKg: Double,
    pressureUnit: PressureUnit,
    accentColor: AppAccentColor,
    languageCode: String,
    showWetGlobal: Boolean,
    showSnowGlobal: Boolean,
    calculator: TirePressureCalculator,
    rideStyleLabelResolver: (RideStyle) -> String,
    syncedAtEpochMs: Long = System.currentTimeMillis(),
    phoneAppVersion: String? = com.tirepressure.app.BuildConfig.VERSION_NAME
): WatchSyncSnapshot {
    val orderedBikes = bikes.sortedByDescending { it.isDefault }
    val bikeSnapshots = orderedBikes.map { bike ->
        val setupSnapshots = bike.sortedSetups.map { setup ->
            val effectiveStyle = setup.getEffectiveRideStyle(bike.category)
            val activeSurfaces = buildList {
                add(SurfaceCondition.DRY)
                if (showWetGlobal && setup.showWet) add(SurfaceCondition.WET)
                if (showSnowGlobal && setup.showSnow) add(SurfaceCondition.SNOW)
            }

            val surfaceResults = activeSurfaces.map { condition ->
                val result = calculator.calculate(
                    PressureCalculationInput(
                        riderWeightKg = riderWeightKg,
                        bikeWeightKg = bike.bikeWeightKg,
                        luggageWeightKg = setup.luggageWeightKg,
                        rideStyle = effectiveStyle,
                        surfaceCondition = condition,
                        frontTire = setup.frontTire,
                        rearTire = setup.rearTire,
                        frontWheel = setup.frontWheel,
                        rearWheel = setup.rearWheel,
                        pressureBiasPercent = setup.pressureBiasPercent
                    )
                )
                WatchSurfacePressure(
                    conditionName = condition.name,
                    frontFormatted = pressureUnit.format(result.front.pressureMbar),
                    rearFormatted = pressureUnit.format(result.rear.pressureMbar),
                    frontHooklessWarning = result.front.isHooklessExceeded,
                    rearHooklessWarning = result.rear.isHooklessExceeded,
                    frontCompatWarning = result.front.isIncompatibleRimTire,
                    rearCompatWarning = result.rear.isIncompatibleRimTire,
                    frontSidewallWarning = result.front.isSidewallMaxExceeded || result.front.isSidewallMinUnderflow,
                    rearSidewallWarning = result.rear.isSidewallMaxExceeded || result.rear.isSidewallMinUnderflow
                )
            }

            WatchSetupSnapshot(
                id = setup.id,
                name = setup.name,
                isDefault = setup.isEffectiveDefault(bike.setups),
                rideStyleLabel = rideStyleLabelResolver(effectiveStyle),
                frontTireLabel = setup.frontTire.formatWidthWithUnit(effectiveStyle),
                rearTireLabel = setup.rearTire.formatWidthWithUnit(effectiveStyle),
                surfaces = surfaceResults
            )
        }

        WatchBikeSnapshot(
            id = bike.id,
            name = bike.name,
            categoryName = bike.category.name,
            isFavorite = bike.isDefault,
            setups = setupSnapshots
        )
    }

    return WatchSyncSnapshot(
        schemaVersion = WATCH_SYNC_SCHEMA_VERSION,
        syncedAtEpochMs = syncedAtEpochMs,
        pressureUnitSymbol = pressureUnit.symbol,
        accentColorId = accentColor.id,
        accentHex = accentColor.darkPrimaryHex,
        languageCode = languageCode,
        bikes = bikeSnapshots,
        phoneAppVersion = phoneAppVersion
    )
}
