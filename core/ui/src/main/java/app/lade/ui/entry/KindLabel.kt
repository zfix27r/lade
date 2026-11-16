package app.lade.ui.entry

import androidx.annotation.StringRes
import app.lade.domain.models.EntryKind
import app.lade.ui.R

@StringRes
fun EntryKind.label(): Int = when (this) {
    EntryKind.NOTE -> R.string.entry_kind_note
    EntryKind.TASK -> R.string.entry_kind_task
    EntryKind.EVENT -> R.string.entry_kind_event
    EntryKind.HABIT -> R.string.entry_kind_habit
    EntryKind.SCHEDULE -> R.string.entry_kind_schedule
}