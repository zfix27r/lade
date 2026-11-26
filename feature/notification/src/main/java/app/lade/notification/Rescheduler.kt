package app.lade.notification

import app.lade.notification.data.NotificationChannels
import app.lade.notification.data.NotificationScheduler
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Rescheduler @Inject constructor(
    //private val agendaApi: AgendaApi,
    private val scheduler: NotificationScheduler,
    private val channels: NotificationChannels,
) {
    suspend fun rescheduleAll() {
        /*channels.ensureCreated()

        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val to = today.plusDays(HORIZON_DAYS.toLong())
        val agendas = agendaApi.observeRange(today, to).first()

        for (agenda in agendas) {
            val entry = agenda.entry

            when (entry.entryKind) {
                EntryKind.NOTE -> TODO()
                EntryKind.HABIT -> scheduleHabit(agenda, zone)
                EntryKind.SCHEDULE, EntryKind.EVENT -> scheduleTimed(
                    agenda = agenda,
                    kind = ReminderKind.BLOCK,
                    zone = zone,
                )

                EntryKind.TASK -> {
                    val mode = NotificationMode.fromAlarmStorage(entry.alarmMode)
                    if (mode != null) {
                        scheduleTimed(
                            agenda = agenda,
                            kind = ReminderKind.HABIT,
                            mode = mode,
                            zone = zone,
                        )
                    }
                }
            }

            val notificationModel = NotificationModel(
                kind = ReminderKind.HABIT,
                entityId = entry.id,
                epochDay = agenda.date.toEpochDay(),
                triggerAt = epochMs,
                title = entry.title,
                mode = mode,
            )
            scheduler.schedule(notificationModel)
        }*/
    }

    /*private fun scheduleHabit(agenda: AgendaModel, zone: ZoneId) {
        val entry = agenda.entry
        val mode = NotificationMode.fromStorage(entry.alarmMode) ?: return

        val timeOfDay = entry.startTime ?: return
        val ahead = entry.reminderMinutesBefore ?: 0
        var trigger = LocalDateTime.of(agenda.date, timeOfDay).minusMinutes(ahead.toLong())
        if (trigger.toLocalDate().isBefore(agenda.date) && ahead > 0) {
            trigger = LocalDateTime.of(agenda.date, timeOfDay)
        }
        val epochMs = trigger.atZone(zone).toInstant().toEpochMilli()

        scheduler.schedule(
            NotificationModel(
                kind = ReminderKind.HABIT,
                entityId = entry.id,
                epochDay = agenda.date.toEpochDay(),
                triggerAt = epochMs,
                title = entry.title,
                mode = mode,
            ),
        )
    }

    private fun scheduleTimed(
        agenda: AgendaModel,
        kind: ReminderKind,
        zone: ZoneId,
        mode: NotificationMode = NotificationMode.NOTIFICATION,
    ) {
        val entry = agenda.entry
        val start = entry.startTime ?: return
        val trigger = LocalDateTime.of(agenda.date, start)
        val epochMs = trigger.atZone(zone).toInstant().toEpochMilli()
        scheduler.schedule(
            NotificationModel(
                kind = kind,
                entityId = entry.id,
                epochDay = agenda.date.toEpochDay(),
                triggerAt = epochMs,
                title = entry.title.ifBlank { start.toString() },
                mode = mode,
            ),
        )
    }

    companion object {
        private const val HORIZON_DAYS = 14
    }*/
}