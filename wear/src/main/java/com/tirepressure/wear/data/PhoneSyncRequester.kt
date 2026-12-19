package com.tirepressure.wear.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.concurrent.futures.await
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.tasks.await

/**
 * Triggers sync requests to connected phone nodes and supports opening the companion phone app.
 */
class PhoneSyncRequester(context: Context) {

    private val appContext = context.applicationContext ?: context
    private val remoteHelper = RemoteActivityHelper(appContext, Dispatchers.IO.asExecutor())

    suspend fun isPhoneConnected(): Boolean {
        return runCatching {
            Wearable.getNodeClient(appContext).connectedNodes.await().isNotEmpty()
        }.getOrDefault(false)
    }

    suspend fun requestSync(): Boolean {
        return runCatching {
            val nodes = Wearable.getNodeClient(appContext).connectedNodes.await()
            if (nodes.isEmpty()) return@runCatching false
            val msgClient = Wearable.getMessageClient(appContext)
            nodes.forEach { node ->
                msgClient.sendMessage(node.id, WATCH_SYNC_REQUEST_PATH, ByteArray(0)).await()
            }
            true
        }.getOrDefault(false)
    }

    suspend fun openPhoneAppOrListing(): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW)
                .addCategory(Intent.CATEGORY_BROWSABLE)
                .setData(Uri.parse("https://play.google.com/store/apps/details?id=com.mcc.tirepressure"))
            remoteHelper.startRemoteActivity(intent).await()
            true
        }.getOrDefault(false)
    }
}
