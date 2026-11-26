package app.lade.domain.mappers

import app.lade.domain.models.EntryKind
import app.lade.domain.models.EntryKind.NULL
import app.lade.domain.models.EntryKind.entries

fun String?.toEntryKind(): EntryKind =
    entries.find { it.storage == this } ?: NULL
