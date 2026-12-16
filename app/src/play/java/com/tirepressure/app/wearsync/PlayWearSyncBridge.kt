package com.tirepressure.app.wearsync

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.tirepressure.app.data.local.AppDatabase
import com.tirepressure.app.data.repository.PreferencesRepositoryImpl
import com.tirepressure.app.domain.calculator.PneumaticTirePressureCalculator
import com.tirepressure.app.widget.WidgetUpdateHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal object PlayWearSyncBridge : WearSyncBridge {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val calculator = PneumaticTirePressureCalculator()
    private val json = Json { encodeDefaults = true }

    @Volatile
    private var activeSyncJob: Job? = null

    override fun scheduleSync(context: Context) {
        val appContext = context.applicationContext ?: context
        activeSyncJob?.cancel()
        activeSyncJob = syncScope.launch {
            runCatching {
                val (localizedContext, locale) = WidgetUpdateHelper.getWidgetLocalizedContext(appContext)
                val database = AppDatabase.getInstance(appContext)
                val prefs = PreferencesRepositoryImpl(appContext)

                val bikes = database.bikeDao().getAllBikesList().map { it.toDomain() }
                val riderWeightKg = prefs.riderWeightFlow.first()
                val pressureUnit = prefs.pressureUnitFlow.first()
                val accentColor = prefs.accentColorFlow.first()
                val showWet = prefs.showWetSurfaceFlow.first()
                val showSnow = prefs.showSnowSurfaceFlow.first()

                val snapshot = buildWatchSyncSnapshot(
                    bikes = bikes,
                    riderWeightKg = riderWeightKg,
                    pressureUnit = pressureUnit,
                    accentColor = accentColor,
                    languageCode = locale.language,
                    showWetGlobal = showWet,
                    showSnowGlobal = showSnow,
                    calculator = calculator,
                    rideStyleLabelResolver = { style -> localizedContext.getString(style.labelRes) }
                )

                val payload = json.encodeToString(snapshot)
                val request = PutDataMapRequest.create(WATCH_SYNC_PATH).apply {
                    dataMap.putString(WATCH_SYNC_DATA_KEY, payload)
                }.asPutDataRequest().setUrgent()

                Wearable.getDataClient(appContext).putDataItem(request).await()
            }
        }
    }

    override fun trimPendingWork() {
        activeSyncJob?.cancel()
        activeSyncJob = null
    }
}
