package com.tirepressure.wear.data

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
    val bikes: List<WatchBikeSnapshot>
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
    val rearCompatWarning: Boolean
) {
    val hasAnyWarning: Boolean
        get() = frontHooklessWarning || rearHooklessWarning || frontCompatWarning || rearCompatWarning

    val hasFrontWarning: Boolean
        get() = frontHooklessWarning || frontCompatWarning

    val hasRearWarning: Boolean
        get() = rearHooklessWarning || rearCompatWarning
}

data class WatchSelectionState(
    val selectedBikeId: String? = null,
    val selectedSetupId: String? = null,
    val selectedSurfaceCondition: String = "DRY"
)

fun resolveActiveBike(
    snapshot: WatchSyncSnapshot?,
    selectedBikeId: String?
): WatchBikeSnapshot? {
    val bikes = snapshot?.bikes ?: return null
    if (bikes.isEmpty()) return null
    return bikes.firstOrNull { it.id == selectedBikeId }
        ?: bikes.firstOrNull { it.isFavorite }
        ?: bikes.first()
}

fun resolveActiveSetup(
    bike: WatchBikeSnapshot?,
    selectedSetupId: String?
): WatchSetupSnapshot? {
    val setups = bike?.setups ?: return null
    if (setups.isEmpty()) return null
    return setups.firstOrNull { it.id == selectedSetupId }
        ?: setups.firstOrNull { it.isDefault }
        ?: setups.first()
}

fun resolveActiveSurface(
    setup: WatchSetupSnapshot?,
    selectedCondition: String?
): WatchSurfacePressure? {
    val surfaces = setup?.surfaces ?: return null
    if (surfaces.isEmpty()) return null
    return surfaces.firstOrNull { it.conditionName == selectedCondition }
        ?: surfaces.firstOrNull { it.conditionName == "DRY" }
        ?: surfaces.first()
}

fun nextActiveSurface(
    setup: WatchSetupSnapshot?,
    currentCondition: String?
): WatchSurfacePressure? {
    val surfaces = setup?.surfaces ?: return null
    if (surfaces.isEmpty()) return null
    val currentIndex = surfaces.indexOfFirst { it.conditionName == currentCondition }
    val nextIndex = if (currentIndex == -1) 0 else (currentIndex + 1) % surfaces.size
    return surfaces[nextIndex]
}

fun orderBikesForPicker(
    bikes: List<WatchBikeSnapshot>,
    selectedBikeId: String?
): List<WatchBikeSnapshot> {
    if (selectedBikeId == null || bikes.size <= 1) return bikes
    return bikes.sortedByDescending { it.id == selectedBikeId }
}

fun orderSetupsForPicker(
    setups: List<WatchSetupSnapshot>,
    selectedSetupId: String?
): List<WatchSetupSnapshot> {
    if (selectedSetupId == null || setups.size <= 1) return setups
    return setups.sortedByDescending { it.id == selectedSetupId }
}
