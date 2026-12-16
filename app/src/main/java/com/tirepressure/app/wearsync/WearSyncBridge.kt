package com.tirepressure.app.wearsync

import android.content.Context

interface WearSyncBridge {
    fun scheduleSync(context: Context)
    fun trimPendingWork()
}

object WearSyncManager {
    private val bridge: WearSyncBridge by lazy { createWearSyncBridge() }

    fun scheduleSync(context: Context) {
        bridge.scheduleSync(context)
    }

    fun trimPendingWork() {
        bridge.trimPendingWork()
    }
}
