package com.snapshop.app.core.wear

import android.content.Intent
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.snapshop.app.MainActivity
import com.snapshop.wear.shared.WearSyncContract

class WearPhoneMessageListenerService : WearableListenerService() {

    override fun onMessageReceived(messageEvent: MessageEvent) {
        val action = when (messageEvent.path) {
            WearSyncContract.MESSAGE_OPEN_CAMERA -> WearSyncContract.ACTION_OPEN_CAMERA
            WearSyncContract.MESSAGE_OPEN_SEARCH_RESULT -> WearSyncContract.ACTION_OPEN_SEARCH_RESULT
            WearSyncContract.MESSAGE_OPEN_APP -> WearSyncContract.ACTION_OPEN_APP
            else -> return
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            this.action = action
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP,
            )
            if (action == WearSyncContract.ACTION_OPEN_SEARCH_RESULT) {
                val payload = messageEvent.data.decodeToString()
                val resultId = payload.substringBefore("|").ifBlank { payload }
                if (resultId.isNotBlank()) {
                    putExtra(WearSyncContract.EXTRA_RESULT_ID, resultId)
                }
            }
        }
        startActivity(intent)
    }
}
