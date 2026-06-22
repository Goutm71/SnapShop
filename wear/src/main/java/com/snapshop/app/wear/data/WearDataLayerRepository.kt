package com.snapshop.app.wear.data

import android.content.Context
import android.net.Uri
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.PutDataRequest
import com.google.android.gms.wearable.Wearable
import com.snapshop.wear.shared.WearPayloadCodec
import com.snapshop.wear.shared.WearSearchHistoryPayload
import com.snapshop.wear.shared.WearSearchItem
import com.snapshop.wear.shared.WearSessionPayload
import com.snapshop.wear.shared.WearSyncContract
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

class WearDataLayerRepository(
    context: Context,
) {
    private val dataClient: DataClient = Wearable.getDataClient(context)

    fun observeRecentSearches(): Flow<WearSearchHistoryPayload> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { dataEvents ->
            dataEvents.forEach { event ->
                val item = event.dataItem
                if (item.uri.path == WearSyncContract.DATA_PATH_SEARCH_HISTORY) {
                    trySend(readSearchHistory(item))
                }
            }
        }
        dataClient.addListener(listener)
        runCatching {
            val uri = historyUri()
            val items = dataClient.getDataItems(uri).await()
            items.use { buffer ->
                for (i in 0 until buffer.count) {
                    val dataItem = buffer.get(i)
                    if (dataItem.uri.path == WearSyncContract.DATA_PATH_SEARCH_HISTORY) {
                        trySend(readSearchHistory(dataItem))
                    }
                }
            }
        }
        awaitClose { dataClient.removeListener(listener) }
    }.distinctUntilChanged()

    fun recentSearches(payload: WearSearchHistoryPayload): List<WearSearchItem> =
        payload.searches
            .sortedByDescending { it.timestamp }
            .take(WearSyncContract.MAX_RECENT_SEARCHES)

    fun observeSession(): Flow<WearSessionPayload> = callbackFlow {
        val listener = DataClient.OnDataChangedListener { dataEvents ->
            dataEvents.forEach { event ->
                val item = event.dataItem
                if (item.uri.path == WearSyncContract.DATA_PATH_SESSION) {
                    trySend(readSession(item))
                }
            }
        }
        dataClient.addListener(listener)
        awaitClose { dataClient.removeListener(listener) }
    }.distinctUntilChanged()

    private fun readSearchHistory(dataItem: com.google.android.gms.wearable.DataItem): WearSearchHistoryPayload {
        val raw = DataMapItem.fromDataItem(dataItem).dataMap.getString(WearSyncContract.DATA_KEY_PAYLOAD)
        return WearPayloadCodec.decodeSearchHistory(raw)
    }

    private fun readSession(dataItem: com.google.android.gms.wearable.DataItem): WearSessionPayload {
        val raw = DataMapItem.fromDataItem(dataItem).dataMap.getString(WearSyncContract.DATA_KEY_PAYLOAD)
        return WearPayloadCodec.decodeSession(raw)
    }

    private fun historyUri(): Uri =
        Uri.Builder()
            .scheme(PutDataRequest.WEAR_URI_SCHEME)
            .path(WearSyncContract.DATA_PATH_SEARCH_HISTORY)
            .build()
}
