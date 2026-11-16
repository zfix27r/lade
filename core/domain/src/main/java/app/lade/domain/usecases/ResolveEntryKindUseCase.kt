package app.lade.domain.usecases

import app.lade.domain.models.EntryKind
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject


class ResolveEntryKindUseCase @Inject constructor() {

    operator fun invoke(
        dateFrom: LocalDate?,
        dateTo: LocalDate?,
        timeFrom: LocalTime?,
        timeTo: LocalTime?,
        rrule: String?,
    ): EntryKind {
        return isEvent(timeFrom, timeTo)
            ?: isSchedule(dateFrom, dateTo)
            ?: isHabit(rrule)
            ?: isTask(rrule)
            ?: EntryKind.NOTE
    }

    private fun isEvent(timeFrom: LocalTime?, timeTo: LocalTime?): EntryKind? {
        val hasTimeRange = timeFrom != null && timeTo != null
        return if (hasTimeRange) EntryKind.EVENT else null
    }

    private fun isHabit(rrule: String?): EntryKind? {
        val hasRecurrence = rrule.isNullOrBlank()
        return if (hasRecurrence) EntryKind.HABIT else null
    }

    private fun isTask(rrule: String?): EntryKind? {
        val hasRecurrence = rrule.isNullOrBlank()
        return if (hasRecurrence) EntryKind.TASK else null
    }

    private fun isSchedule(dateFrom: LocalDate?, dateTo: LocalDate?): EntryKind? {
        val hasRange = dateFrom != null &&
                dateTo != null &&
                dateTo.isAfter(dateFrom)
        return if (hasRange) EntryKind.SCHEDULE else null
    }
}