package app.lade.entrydetailsscreen.domain.resolver

import app.lade.domain.models.EntryKind

interface EntryKindRule {
    fun resolve(input: EntryKindInput): EntryKind?
}