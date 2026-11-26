package app.lade.notification.domain

import app.lade.domain.models.EntryKind

data class NotificationModel(
    val mode: NotificationMode,
    val triggerAt: Long,

    val entryId: Long,
    val entryKind: EntryKind,
    val entryTitle: String,
    val entryDate: Long,
)