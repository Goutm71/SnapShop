package com.snapshop.app.wear.phone

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.wear.remote.interactions.RemoteActivityHelper
import com.google.android.gms.wearable.Wearable
import com.snapshop.wear.shared.WearSyncContract
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class PhoneActionLauncher(
    private val context: Context,
) {
    private val remoteActivityHelper = RemoteActivityHelper(context)

    suspend fun openCameraOnPhone(): Boolean = withContext(Dispatchers.IO) {
        sendMessageToPhone(WearSyncContract.MESSAGE_OPEN_CAMERA, ByteArray(0)) ||
            openOnPhoneViaRemoteActivity(buildPhoneIntent(WearSyncContract.ACTION_OPEN_CAMERA))
    }

    suspend fun openSearchResultOnPhone(resultId: String): Boolean = withContext(Dispatchers.IO) {
        val payload = resultId.toByteArray(Charsets.UTF_8)
        sendMessageToPhone(WearSyncContract.MESSAGE_OPEN_SEARCH_RESULT, payload) ||
            openOnPhoneViaRemoteActivity(
                buildPhoneIntent(WearSyncContract.ACTION_OPEN_SEARCH_RESULT).apply {
                    putExtra(WearSyncContract.EXTRA_RESULT_ID, resultId)
                },
            )
    }

    suspend fun openAppOnPhone(): Boolean = withContext(Dispatchers.IO) {
        sendMessageToPhone(WearSyncContract.MESSAGE_OPEN_APP, ByteArray(0)) ||
            openOnPhoneViaRemoteActivity(buildPhoneIntent(WearSyncContract.ACTION_OPEN_APP))
    }

    private fun buildPhoneIntent(action: String): Intent =
        Intent(action).apply {
            setPackage(WearSyncContract.PHONE_APP_PACKAGE)
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
        }

    private suspend fun sendMessageToPhone(path: String, data: ByteArray): Boolean =
        runCatching {
            val nodes = Wearable.getNodeClient(context).connectedNodes.await()
            if (nodes.isEmpty()) {
                Log.w(TAG, "No connected phone nodes for path=$path")
                return false
            }
            val messageClient = Wearable.getMessageClient(context)
            nodes.forEach { node ->
                messageClient.sendMessage(node.id, path, data).await()
            }
            true
        }.onFailure { error ->
            Log.w(TAG, "Failed to send wear message path=$path", error)
        }.getOrDefault(false)

    private suspend fun openOnPhoneViaRemoteActivity(intent: Intent): Boolean =
        suspendCoroutine { continuation ->
            runCatching {
                remoteActivityHelper.startRemoteActivity(intent).addListener({
                    continuation.resume(true)
                }, context.mainExecutor)
            }.onFailure { error ->
                Log.w(TAG, "RemoteActivityHelper failed", error)
                continuation.resume(false)
            }
        }

    companion object {
        private const val TAG = "PhoneActionLauncher"
    }
}
