package com.tirepressure.wear.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.wearDataStore by preferencesDataStore(name = "wear_tire_pressure_store")

class WatchSnapshotRepository(context: Context) {

    private val appContext = context.applicationContext ?: context
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    companion object {
        private val KEY_SNAPSHOT_JSON = stringPreferencesKey("watch_snapshot_json")
        private val KEY_SELECTED_BIKE_ID = stringPreferencesKey("watch_selected_bike_id")
        private val KEY_SELECTED_SETUP_ID = stringPreferencesKey("watch_selected_setup_id")
        private val KEY_SELECTED_SURFACE = stringPreferencesKey("watch_selected_surface")
        private val KEY_ACCENT_OVERRIDE_ID = stringPreferencesKey("watch_accent_override_id")
    }

    val snapshotLoadStateFlow: Flow<WatchSnapshotLoadState> = appContext.wearDataStore.data.map { prefs ->
        val raw = prefs[KEY_SNAPSHOT_JSON]
        val decoded = if (raw == null) null else runCatching { json.decodeFromString<WatchSyncSnapshot>(raw) }.getOrNull()
        WatchSnapshotLoadState.Loaded(decoded)
    }

    val snapshotFlow: Flow<WatchSyncSnapshot?> = snapshotLoadStateFlow.map { state ->
        (state as? WatchSnapshotLoadState.Loaded)?.snapshot
    }

    val selectionFlow: Flow<WatchSelectionState> = appContext.wearDataStore.data.map { prefs ->
        WatchSelectionState(
            selectedBikeId = prefs[KEY_SELECTED_BIKE_ID],
            selectedSetupId = prefs[KEY_SELECTED_SETUP_ID],
            selectedSurfaceCondition = prefs[KEY_SELECTED_SURFACE] ?: "DRY",
            accentOverrideId = prefs[KEY_ACCENT_OVERRIDE_ID]
        )
    }

    suspend fun getSnapshotOnce(): WatchSyncSnapshot? = snapshotFlow.first()

    suspend fun getSelectionOnce(): WatchSelectionState = selectionFlow.first()

    suspend fun saveSnapshotJson(rawJson: String) {
        val decoded = runCatching { json.decodeFromString<WatchSyncSnapshot>(rawJson) }.getOrNull() ?: return
        appContext.wearDataStore.edit { prefs ->
            prefs[KEY_SNAPSHOT_JSON] = json.encodeToString(decoded)
            val currentBike = resolveActiveBike(decoded, prefs[KEY_SELECTED_BIKE_ID])
            if (currentBike != null) {
                prefs[KEY_SELECTED_BIKE_ID] = currentBike.id
                val currentSetup = resolveActiveSetup(currentBike, prefs[KEY_SELECTED_SETUP_ID])
                if (currentSetup != null) {
                    prefs[KEY_SELECTED_SETUP_ID] = currentSetup.id
                    val currentSurface = resolveActiveSurface(currentSetup, prefs[KEY_SELECTED_SURFACE])
                    if (currentSurface != null) {
                        prefs[KEY_SELECTED_SURFACE] = currentSurface.conditionName
                    }
                }
            } else {
                prefs.remove(KEY_SELECTED_BIKE_ID)
                prefs.remove(KEY_SELECTED_SETUP_ID)
            }
        }
    }

    suspend fun clearSnapshot() {
        appContext.wearDataStore.edit { prefs ->
            prefs.remove(KEY_SNAPSHOT_JSON)
            prefs.remove(KEY_SELECTED_BIKE_ID)
            prefs.remove(KEY_SELECTED_SETUP_ID)
            prefs.remove(KEY_SELECTED_SURFACE)
        }
    }

    suspend fun selectBike(bikeId: String) {
        val snapshot = getSnapshotOnce()
        val targetBike = snapshot?.bikes?.firstOrNull { it.id == bikeId }
        val defaultSetup = resolveActiveSetup(targetBike, null)
        appContext.wearDataStore.edit { prefs ->
            prefs[KEY_SELECTED_BIKE_ID] = bikeId
            if (defaultSetup != null) {
                prefs[KEY_SELECTED_SETUP_ID] = defaultSetup.id
                val validSurface = resolveActiveSurface(defaultSetup, prefs[KEY_SELECTED_SURFACE])
                if (validSurface != null) {
                    prefs[KEY_SELECTED_SURFACE] = validSurface.conditionName
                }
            } else {
                prefs.remove(KEY_SELECTED_SETUP_ID)
            }
        }
    }

    suspend fun selectSetup(setupId: String) {
        val snapshot = getSnapshotOnce()
        val bike = resolveActiveBike(snapshot, getSelectionOnce().selectedBikeId)
        val targetSetup = bike?.setups?.firstOrNull { it.id == setupId }
        appContext.wearDataStore.edit { prefs ->
            prefs[KEY_SELECTED_SETUP_ID] = setupId
            val validSurface = resolveActiveSurface(targetSetup, prefs[KEY_SELECTED_SURFACE])
            if (validSurface != null) {
                prefs[KEY_SELECTED_SURFACE] = validSurface.conditionName
            }
        }
    }

    suspend fun selectSurface(conditionName: String) {
        appContext.wearDataStore.edit { prefs ->
            prefs[KEY_SELECTED_SURFACE] = conditionName
        }
    }

    suspend fun setAccentOverride(colorId: String?) {
        appContext.wearDataStore.edit { prefs ->
            if (colorId.isNullOrBlank()) {
                prefs.remove(KEY_ACCENT_OVERRIDE_ID)
            } else {
                prefs[KEY_ACCENT_OVERRIDE_ID] = colorId
            }
        }
    }

    suspend fun cycleSurface(): String? {
        val snapshot = getSnapshotOnce() ?: return null
        val selection = getSelectionOnce()
        val bike = resolveActiveBike(snapshot, selection.selectedBikeId) ?: return null
        val setup = resolveActiveSetup(bike, selection.selectedSetupId) ?: return null
        val next = nextActiveSurface(setup, selection.selectedSurfaceCondition) ?: return null
        selectSurface(next.conditionName)
        return next.conditionName
    }
}
