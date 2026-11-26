package app.lade.ui.entry

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import app.lade.domain.models.EntryKind

@Composable
fun EntryKind.color(): Color = when (this) {
    EntryKind.NULL -> TODO()
    EntryKind.NOTE -> MaterialTheme.colorScheme.onTertiaryFixed
    EntryKind.TASK -> MaterialTheme.colorScheme.primary
    EntryKind.EVENT -> MaterialTheme.colorScheme.tertiary
    EntryKind.HABIT -> MaterialTheme.colorScheme.secondary
    EntryKind.SCHEDULE -> MaterialTheme.colorScheme.error
}