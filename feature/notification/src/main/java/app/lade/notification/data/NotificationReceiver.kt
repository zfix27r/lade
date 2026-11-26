package app.lade.notification.data

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import app.lade.domain.labels.label
import app.lade.domain.models.EntryKind
import app.lade.notification.domain.NotificationMode
import app.lade.resources.R
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {
    @Inject
    lateinit var channels: NotificationChannels

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_FIRE) return
        channels.ensureCreated()

        val appName = intent.getStringExtra(EXTRA_TITLE) ?: context.getString(R.string.app_name)
        val notificationMode = getNotificationModeFrom(intent)

        val entryId = intent.getLongExtra(EXTRA_ENTRY_ID_NAME, 0L)
        val entryKind = getEntryKindFrom(intent)
        val entryDate = intent.getLongExtra(EXTRA_EPOCH_DAY, 0L)

        val requestCode = NotificationScheduler.requestCode(entryId, entryKind, entryDate)

        val contentTitle = context.getString(entryKind.label())

        val channel = when (notificationMode) {
            NotificationMode.ALARM -> NotificationChannels.CHANNEL_ALARM
            NotificationMode.NOTIFICATION -> NotificationChannels.CHANNEL_SOFT
        }

        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(contentTitle)
            .setContentText(appName)
            .setContentIntent(getNotificationCompatContentIntent(context, requestCode))
            .setAutoCancel(true)
            .setCategory(getNotificationCompatCategory(notificationMode))
            .setPriority(getNotificationCompatPriority(notificationMode))

        if (notificationMode == NotificationMode.ALARM) {
            builder.setDefaults(NotificationCompat.DEFAULT_ALL)
        }

        if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            NotificationManagerCompat.from(context).notify(requestCode, builder.build())
        }
    }

    private fun getNotificationModeFrom(intent: Intent): NotificationMode {
        val modeName = intent.getStringExtra(EXTRA_MODE)
        val mode = runCatching { NotificationMode.valueOf(modeName!!) }
            .getOrDefault(NotificationMode.NOTIFICATION)

        return mode
    }

    private fun getEntryKindFrom(intent: Intent): EntryKind {
        val entryKindName = intent.getStringExtra(EXTRA_ENTRY_KIND_NAME)
        val entryKind = runCatching { EntryKind.valueOf(entryKindName!!) }
            .getOrDefault(EntryKind.NOTE)

        return entryKind
    }

    private fun getNotificationCompatContentIntent(
        context: Context,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(Intent.ACTION_VIEW, "lade://open".toUri()).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        return PendingIntent.getActivity(context, requestCode, intent, flags)
    }

    private fun getNotificationCompatCategory(mode: NotificationMode) =
        if (mode == NotificationMode.ALARM) {
            NotificationCompat.CATEGORY_ALARM
        } else {
            NotificationCompat.CATEGORY_REMINDER
        }

    private fun getNotificationCompatPriority(mode: NotificationMode) =
        if (mode == NotificationMode.ALARM) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

    companion object {
        const val ACTION_FIRE = "app.lade.notification.FIRE"
        const val EXTRA_ENTRY_KIND_NAME = "kind"
        const val EXTRA_ENTRY_ID_NAME = "entityId"
        const val EXTRA_EPOCH_DAY = "epochDay"
        const val EXTRA_TITLE = "label"
        const val EXTRA_MODE = "mode"
    }
}