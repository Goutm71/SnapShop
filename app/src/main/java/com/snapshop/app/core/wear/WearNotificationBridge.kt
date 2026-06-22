package com.snapshop.app.core.wear

import android.content.Context
import com.google.android.gms.wearable.Wearable
import com.snapshop.wear.shared.WearSyncContract
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Singleton
class WearNotificationBridge @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun notifySearchCompleted(resultId: String, title: String) {
        sendMessage(
            path = WearSyncContract.MESSAGE_SEARCH_COMPLETED,
            payload = encodePayload(resultId, title),
        )
    }

    suspend fun notifyProductFound(resultId: String, title: String) {
        sendMessage(
            path = WearSyncContract.MESSAGE_PRODUCT_FOUND,
            payload = encodePayload(resultId, title),
        )
    }

    suspend fun notifyRecommendation(title: String) {
        sendMessage(
            path = WearSyncContract.MESSAGE_RECOMMENDATION,
            payload = title,
        )
    }

    private fun encodePayload(resultId: String, title: String): String =
        listOf(resultId, title).joinToString("|")

    private suspend fun sendMessage(path: String, payload: String) {
        withContext(Dispatchers.IO) {
            runCatching {
                val nodeClient = Wearable.getNodeClient(context)
                val messageClient = Wearable.getMessageClient(context)
                val nodes = nodeClient.connectedNodes.await()
                val bytes = payload.toByteArray(Charsets.UTF_8)
                nodes.forEach { node ->
                    messageClient.sendMessage(node.id, path, bytes).await()
                }
            }
        }
    }
}
