package app.lade.domain.mappers

import app.lade.domain.models.EntryState.ACTIVE
import app.lade.domain.models.EntryState.entries
import app.lade.domain.models.EntryState

fun Int.toEntryState(): EntryState =
    entries.find { it.storage == this } ?: ACTIVE
