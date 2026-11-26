package app.lade.notification.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import app.lade.domain.models.EntryKind
import app.lade.notification.domain.NotificationMode
import app.lade.notification.domain.NotificationModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissions: NotificationPermissions,
) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(model: NotificationModel) {
        val am = alarmManager ?: return

        if (model.triggerAt <= System.currentTimeMillis()) return

        val pi = pendingIntent(model, PendingIntent.FLAG_UPDATE_CURRENT)

        when (model.mode) {
            NotificationMode.ALARM -> {
                if (permissions.canScheduleExactAlarms()) {
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(model.triggerAt, pi), pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, model.triggerAt, pi)
                }
            }

            NotificationMode.NOTIFICATION -> {
                if (permissions.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, model.triggerAt, pi)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, model.triggerAt, pi)
                }
            }
        }
    }

    fun cancel(entryKind: EntryKind, entryId: Long, entryDate: Long) {
        val am = alarmManager ?: return
        val model = NotificationModel(
            mode = NotificationMode.NOTIFICATION,
            triggerAt = 0L,
            entryId = entryId,
            entryKind = entryKind,
            entryTitle = "",
            entryDate = entryDate,
        )
        am.cancel(pendingIntent(model, PendingIntent.FLAG_NO_CREATE))
    }

    private fun pendingIntent(model: NotificationModel, newFlag: Int): PendingIntent {
        val requestCode = requestCode(model.entryId, model.entryKind, model.entryDate)

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            action = NotificationReceiver.ACTION_FIRE
            putExtra(NotificationReceiver.EXTRA_ENTRY_KIND_NAME, model.entryKind.name)
            putExtra(NotificationReceiver.EXTRA_ENTRY_ID_NAME, model.entryId)
            putExtra(NotificationReceiver.EXTRA_EPOCH_DAY, model.entryDate)
            putExtra(NotificationReceiver.EXTRA_TITLE, model.entryTitle)
            putExtra(NotificationReceiver.EXTRA_MODE, model.mode.name)
        }

        val flags = newFlag or PendingIntent.FLAG_IMMUTABLE

        return PendingIntent.getBroadcast(context, requestCode, intent, flags)
    }

    companion object {
        fun requestCode(entryId: Long, entryKind: EntryKind, entryDate: Long): Int {
            var h = 17
            h = 31 * h + entryKind.ordinal
            h = 31 * h + entryId.hashCode()
            h = 31 * h + entryDate.hashCode()
            return h
        }
    }
}