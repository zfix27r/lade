package app.lade.calendar.internal.main

import java.time.LocalDate
import java.time.YearMonth

data class CalendarActions(
    val onSwipe: (CalendarDateMode, Boolean) -> Unit,
    val onSelectedDateChange: (LocalDate) -> Unit,
    val onVisibleDateChange: (LocalDate) -> Unit,
    val onDraftOpen: (Long) -> Unit,

    val navToAgendaByEntryId: (Long) -> Unit,

    val onEntryLongPress: (LocalDate, CalendarDataFullAgendaModel) -> Unit,
    val onToggleDone: (Long, LocalDate) -> Unit,
    val onGoalToggle: (Long, LocalDate, Long) -> Unit,
    val onGoalValueChange: (Long, LocalDate, Long, Int) -> Unit = { _, _, _, _ -> },
    val onStartTimer: (Long, LocalDate) -> Unit = { _, _ -> },
    val onFinishTimer: (Long, LocalDate, Int) -> Unit = { _, _, _ -> },
    val onOpenDay: (LocalDate) -> Unit,
    val onOpenMonth: (YearMonth) -> Unit,
    val onTimelineScroll: (LocalDate) -> Unit = {},
)