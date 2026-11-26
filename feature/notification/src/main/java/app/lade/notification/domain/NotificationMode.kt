package app.lade.notification.domain

enum class NotificationMode(val storage: String) {
    NOTIFICATION("notification"),
    ALARM("alarm"),
    ;

    companion object {
        fun fromStorage(value: String?): NotificationMode? =
            NotificationMode.entries.find { it.storage == value }
    }
}