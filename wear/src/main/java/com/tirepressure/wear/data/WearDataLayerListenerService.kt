package com.tirepressure.wear.data

import androidx.wear.tiles.TileService
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.WearableListenerService
import com.tirepressure.wear.tile.TirePressureTileService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Listens for synced bike pressure snapshots pushed by the companion phone app
 * and immediately refreshes the local cache + Wear OS Tile.
 */
class WearDataLayerListenerService : WearableListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        val repo = WatchSnapshotRepository(applicationContext)
        for (event in dataEvents) {
            if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == WATCH_SYNC_PATH) {
                val payload = DataMapItem.fromDataItem(event.dataItem)
                    .dataMap
                    .getString(WATCH_SYNC_DATA_KEY)
                if (!payload.isNullOrBlank()) {
                    serviceScope.launch {
                        repo.saveSnapshotJson(payload)
                        TileService.getUpdater(applicationContext)
                            .requestUpdate(TirePressureTileService::class.java)
                    }
                }
            }
        }
    }
}
