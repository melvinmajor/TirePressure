package com.tirepressure.app.wearsync

import android.content.Context

internal fun createWearSyncBridge(): WearSyncBridge = NoOpWearSyncBridge

private object NoOpWearSyncBridge : WearSyncBridge {
    override fun scheduleSync(context: Context) = Unit
    override fun trimPendingWork() = Unit
}
