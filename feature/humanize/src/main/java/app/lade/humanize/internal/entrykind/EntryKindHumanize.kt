package app.lade.humanize.internal.entrykind

import android.content.Context
import app.lade.domain.labels.label
import app.lade.domain.models.EntryKind
import app.lade.humanize.api.Humanized

internal class EntryKindHumanize(
    private val context: Context,
) {
    fun format(entryKind: EntryKind): Humanized {
        val text = context.getString(entryKind.label())
        return Humanized(short = text, long = text)
    }
}