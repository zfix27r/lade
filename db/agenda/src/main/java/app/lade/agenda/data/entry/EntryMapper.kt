package app.lade.agenda.data.entry

/*
import app.lade.agenda.api.entry.EntryModel
import app.lade.agendastore.entry.EntryEntity
import app.lade.entry.EntryKind
import java.time.LocalDate
import java.time.LocalTime

fun EntryEntity.toUi(): EntryModel = EntryModel(
    id = id,
    entryKind = EntryKind.entries.find { it.storage == kind } ?: EntryKind.NOTE,
    title = title,
    templateId = templateId,
    dateFrom = dateFromEpochDay?.let(LocalDate::ofEpochDay),
    dateTo = dateToEpochDay?.let(LocalDate::ofEpochDay),
    startTime = startTimeMinutes?.let { LocalTime.ofSecondOfDay(it * 60L) },
    endTime = endTimeMinutes?.let { LocalTime.ofSecondOfDay(it * 60L) },
    durationMinutes = durationMinutes,
    rrule = rrule,
    alarmMode = alarmMode,
    reminderMinutesBefore = reminderMinutesBefore,
    archivedAtEpochMs = archivedAtEpochMs,
    pausedAtEpochMs = pausedAtEpochMs,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

fun EntryModel.toData(): EntryEntity = EntryEntity(
    id = id,
    kind = entryKind.storage,
    title = title,
    templateId = templateId,
    dateFromEpochDay = dateFrom?.toEpochDay(),
    dateToEpochDay = dateTo?.toEpochDay(),
    startTimeMinutes = startTime?.toMinuteOfDay(),
    endTimeMinutes = endTime?.toMinuteOfDay(),
    durationMinutes = durationMinutes,
    rrule = rrule,
    alarmMode = alarmMode,
    reminderMinutesBefore = reminderMinutesBefore,
    archivedAtEpochMs = archivedAtEpochMs,
    pausedAtEpochMs = pausedAtEpochMs,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
)

private fun LocalTime.toMinuteOfDay(): Int = hour * 60 + minute*/
