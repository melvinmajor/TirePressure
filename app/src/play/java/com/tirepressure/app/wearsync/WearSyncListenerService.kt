package com.tirepressure.app.wearsync

import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService

/**
 * Responds to explicit sync requests sent from the paired Wear OS watch app.
 */
class WearSyncListenerService : WearableListenerService() {
    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == WATCH_SYNC_REQUEST_PATH) {
            WearSyncManager.scheduleSync(applicationContext)
        }
    }
}
