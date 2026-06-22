package com.snapshop.app.core.wear

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.snapshop.app.core.model.Snap
import com.snapshop.wear.shared.WearPayloadCodec
import com.snapshop.wear.shared.WearSearchHistoryPayload
import com.snapshop.wear.shared.WearSearchItem
import com.snapshop.wear.shared.WearSessionPayload
import com.snapshop.wear.shared.WearSyncContract
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Singleton
class WearSearchHistoryPublisher @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    suspend fun publish(snaps: List<Snap>, isAuthenticated: Boolean) {
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = WearSearchHistoryPayload(
                    searches = snaps
                        .take(WearSyncContract.MAX_RECENT_SEARCHES)
                        .map { snap ->
                            WearSearchItem(
                                id = snap.id,
                                title = snap.title,
                                productUrl = snap.productUrl,
                                timestamp = resolveTimestamp(snap),
                            )
                        },
                    isAuthenticated = isAuthenticated,
                )
                val request = PutDataMapRequest.create(WearSyncContract.DATA_PATH_SEARCH_HISTORY).apply {
                    dataMap.putString(
                        WearSyncContract.DATA_KEY_PAYLOAD,
                        WearPayloadCodec.encodeSearchHistory(payload),
                    )
                    dataMap.putLong(WearSyncContract.DATA_KEY_TIMESTAMP, System.currentTimeMillis())
                }.setUrgent().asPutDataRequest()

                Wearable.getDataClient(context).putDataItem(request).await()
            }
        }
    }

    suspend fun publishSession(isAuthenticated: Boolean, userName: String = "") {
        withContext(Dispatchers.IO) {
            runCatching {
                val payload = WearSessionPayload(
                    isAuthenticated = isAuthenticated,
                    userName = userName,
                )
                val request = PutDataMapRequest.create(WearSyncContract.DATA_PATH_SESSION).apply {
                    dataMap.putString(
                        WearSyncContract.DATA_KEY_PAYLOAD,
                        WearPayloadCodec.encodeSession(payload),
                    )
                    dataMap.putLong(WearSyncContract.DATA_KEY_TIMESTAMP, System.currentTimeMillis())
                }.setUrgent().asPutDataRequest()
                Wearable.getDataClient(context).putDataItem(request).await()
            }
        }
    }

    private fun resolveTimestamp(snap: Snap): Long {
        val searchedAt = snap.searchedAt
        if (searchedAt.isBlank()) return System.currentTimeMillis()
        searchedAt.toLongOrNull()?.let { return it }
        return System.currentTimeMillis()
    }
}
