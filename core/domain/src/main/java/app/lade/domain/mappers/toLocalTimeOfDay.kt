package app.lade.domain.mappers

import java.time.LocalTime

fun Int?.toLocalTimeOfDay(): LocalTime? =
    this?.let { LocalTime.ofSecondOfDay(it.toLong()) }