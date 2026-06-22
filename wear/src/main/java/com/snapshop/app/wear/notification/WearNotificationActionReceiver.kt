package com.snapshop.app.wear.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.snapshop.wear.shared.WearSyncContract

class WearNotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val resultId = intent?.getStringExtra(WearSyncContract.EXTRA_RESULT_ID)
        WearNotificationActionReceiverHelper.handleOpenPhone(context, resultId)
    }
}
