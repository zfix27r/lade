package app.lade.domain.labels

import androidx.annotation.StringRes
import app.lade.domain.R
import app.lade.domain.models.EntryKind

@StringRes
fun EntryKind.label(): Int = when (this) {
    EntryKind.NULL -> R.string.entry_kind_null
    EntryKind.NOTE -> R.string.entry_kind_note
    EntryKind.TASK -> R.string.entry_kind_task
    EntryKind.EVENT -> R.string.entry_kind_event
    EntryKind.HABIT -> R.string.entry_kind_habit
    EntryKind.SCHEDULE -> R.string.entry_kind_schedule
}