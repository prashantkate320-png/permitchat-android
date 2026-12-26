package com.permitchat.service

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.concurrent.ConcurrentHashMap

data class IncomingNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val canReply: Boolean
)

private data class CachedReplyAction(
    val pendingIntent: PendingIntent,
    val remoteInputs: Array<RemoteInput>
)

class ReplyNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val notification = sbn.notification ?: return

        // Skip ongoing or group summary notifications
        if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return
        if (sbn.packageName == packageName) return

        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))
            ?.toString()
            ?.trim()
            .orEmpty()

        if (title.isEmpty() && text.isEmpty()) return

        val replyAction = findReplyAction(notification)
        if (replyAction != null) {
            replyActions[sbn.key] = replyAction
        } else {
            replyActions.remove(sbn.key)
        }

        val item = IncomingNotification(
            key = sbn.key,
            packageName = sbn.packageName,
            title = title,
            text = text,
            postTime = sbn.postTime,
            canReply = replyAction != null
        )

        onNotificationCallback?.invoke(item)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        replyActions.remove(sbn.key)
    }

    override fun onListenerDisconnected() {
        replyActions.clear()
        instance = null
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        replyActions.clear()
        if (instance === this) instance = null
        super.onDestroy()
    }

    private fun findReplyAction(notification: Notification): CachedReplyAction? {
        val actions = notification.actions ?: return null
        for (action in actions) {
            val remoteInputs = action.remoteInputs ?: continue
            val pendingIntent = action.actionIntent ?: continue
            if (remoteInputs.any { it.allowFreeFormInput }) {
                return CachedReplyAction(
                    pendingIntent = pendingIntent,
                    remoteInputs = remoteInputs
                )
            }
        }
        return null
    }

    /**
     * Send a user-initiated reply to a cached notification by its key.
     */
    fun sendReply(notificationKey: String, replyText: String): Boolean {
        val trimmed = replyText.trim()
        if (trimmed.isEmpty()) return false
        val cached = replyActions[notificationKey] ?: return false

        return try {
            val intent = Intent()
            val resultsBundle = Bundle()
            for (remoteInput in cached.remoteInputs) {
                resultsBundle.putCharSequence(remoteInput.resultKey, trimmed)
            }
            RemoteInput.addResultsToIntent(cached.remoteInputs, intent, resultsBundle)
            cached.pendingIntent.send(this, 0, intent)
            true
        } catch (_: PendingIntent.CanceledException) {
            replyActions.remove(notificationKey)
            false
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        @Volatile
        var instance: ReplyNotificationListenerService? = null
            private set

        @Volatile
        var onNotificationCallback: ((IncomingNotification) -> Unit)? = null

        private val replyActions = ConcurrentHashMap<String, CachedReplyAction>()

        fun replyTo(notificationKey: String, replyText: String): Boolean {
            return instance?.sendReply(notificationKey, replyText) ?: false
        }
    }
}
