package com.snapshop.app.wear.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.snapshop.app.wear.MainActivity
import com.snapshop.app.wear.R
import com.snapshop.app.wear.phone.PhoneActionLauncher
import com.snapshop.wear.shared.WearSyncContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WearCompanionListenerService : WearableListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        when (messageEvent.path) {
            WearSyncContract.MESSAGE_SEARCH_COMPLETED,
            WearSyncContract.MESSAGE_PRODUCT_FOUND,
            WearSyncContract.MESSAGE_RECOMMENDATION,
            -> {
                val payload = String(messageEvent.data, Charsets.UTF_8)
                showNotification(messageEvent.path, payload)
            }
        }
    }

    private fun showNotification(path: String, payload: String) {
        createChannel()
        val title = notificationTitle(path, payload)
        val body = notificationBody(path, payload)
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            path.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_launcher_foreground,
                getString(R.string.wear_details_continue_on_phone),
                buildOpenPhonePendingIntent(payload),
            )
            .build()
        NotificationManagerCompat.from(this).notify(path.hashCode(), notification)
    }

    private fun buildOpenPhonePendingIntent(payload: String): PendingIntent {
        val intent = Intent(this, WearNotificationActionReceiver::class.java).apply {
            putExtra(WearSyncContract.EXTRA_RESULT_ID, payload)
        }
        return PendingIntent.getBroadcast(
            this,
            payload.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun notificationTitle(path: String, payload: String): String =
        when (path) {
            WearSyncContract.MESSAGE_PRODUCT_FOUND -> getString(R.string.wear_notification_product_found)
            WearSyncContract.MESSAGE_RECOMMENDATION -> getString(R.string.wear_notification_recommendation)
            else -> getString(R.string.wear_notification_search_completed)
        }.let { base ->
            payload.takeIf { it.isNotBlank() } ?: base
        }

    private fun notificationBody(path: String, payload: String): String =
        when (path) {
            WearSyncContract.MESSAGE_PRODUCT_FOUND -> "Tap to continue on phone"
            WearSyncContract.MESSAGE_RECOMMENDATION -> "Open Snap Shop on your phone"
            else -> "Your search is ready on phone"
        }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.wear_notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "snapshop_wear"
    }
}

object WearNotificationActionReceiverHelper {
    fun handleOpenPhone(context: Context, payload: String?) {
        val launcher = PhoneActionLauncher(context)
        val resultId = payload
            ?.substringBefore("|")
            ?.takeIf { it.isNotBlank() }
        CoroutineScope(Dispatchers.IO).launch {
            if (!resultId.isNullOrBlank()) {
                launcher.openSearchResultOnPhone(resultId)
            } else {
                launcher.openAppOnPhone()
            }
        }
    }
}
