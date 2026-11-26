package app.lade.domain.mappers

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

fun Long?.toLocalTime(): LocalTime? =
    this?.let {
        Instant.ofEpochSecond(it)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
    }
