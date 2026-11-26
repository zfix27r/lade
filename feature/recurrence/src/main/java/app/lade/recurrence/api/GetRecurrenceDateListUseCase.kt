package app.lade.recurrence.api

import biweekly.ICalVersion
import biweekly.io.ParseContext
import biweekly.io.scribe.property.RecurrenceRuleScribe
import biweekly.parameter.ICalParameters
import biweekly.property.RecurrenceRule
import biweekly.util.com.google.ical.compat.javautil.DateIterator
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Возвращает итоговый список epoch-дней повторений записи.
 *
 * На вход `invoke` принимает данные записи как есть:
 * - `rrule` — строка правила повторения (может быть `null`);
 * - `startEpochDay` — стартовый день записи в epoch-днях;
 * - `finishEpochDay` — день завершения записи в epoch-днях (может быть `null`);
 * - `horizonForwardDays` — горизонт разворачивания вперёд в днях.
 *
 * Внутри `invoke` последовательно:
 * - вычисляет `horizonEnd = startEpochDay + horizonForwardDays`;
 * - через `clampHorizonEnd` получает `to` как минимум из `horizonEnd` и `finishEpochDay`;
 * - через `isWithinHorizon` проверяет, что `to` не меньше `startEpochDay`;
 * - через `normalize` нормализует `rrule` (снимает префикс `RRULE:`, обрезает пробелы);
 * - через `parse` парсит правило с кешированием в `cache`;
 * - через `createIterator` строит итератор, привязанный к `startEpochDay`;
 * - через `advanceToLowerBound` переводит итератор на `startEpochDay`;
 * - через `collectDatesUntilUpperBound` собирает даты до `to` включительно;
 * - через `buildFinalOccurrenceList` подставляет `startEpochDay`, если список пуст.
 *
 * Если `rrule` пуст, не парсится или `to < startEpochDay`, возвращается `listOf(startEpochDay)`.
 *
 * API работает в epoch-днях в зоне `zone`. Верхняя граница `to` включительная:
 * внутри `collectDatesUntilUpperBound` она преобразуется в эксклюзивный момент
 * через `upperExclusiveInstant` (`to + 1 день, начало суток`).
 */
class GetRecurrenceDateListUseCase @Inject constructor(
    private val zone: ZoneId
) {
    private val scribe = RecurrenceRuleScribe()
    private val cache = ConcurrentHashMap<String, RecurrenceRule>()
    private val cacheLimit = 256
    private val tz: TimeZone by lazy { TimeZone.getTimeZone(zone) }

    fun invoke(
        rrule: String?,
        startEpochDay: Long,
        finishEpochDay: Long?,
        horizonForwardDays: Long,
    ): List<Long> {
        val horizonEnd = startEpochDay + horizonForwardDays
        val to = clampHorizonEnd(horizonEnd, finishEpochDay)

        if (!isWithinHorizon(startEpochDay, to)) return listOf(startEpochDay)

        val normalized = normalize(rrule) ?: return listOf(startEpochDay)
        val property = parse(normalized) ?: return listOf(startEpochDay)

        val iterator = createIterator(property, startEpochDay)
        advanceToLowerBound(iterator, startEpochDay)

        val expanded = collectDatesUntilUpperBound(iterator, to)
        return buildFinalOccurrenceList(expanded, startEpochDay)
    }

    private fun clampHorizonEnd(horizonEnd: Long, finishEpochDay: Long?): Long =
        finishEpochDay?.let { minOf(horizonEnd, it) } ?: horizonEnd

    private fun isWithinHorizon(from: Long, to: Long?): Boolean =
        to == null || to >= from

    private fun createIterator(property: RecurrenceRule, startEpochDay: Long): DateIterator {
        val startInstant = LocalDate.ofEpochDay(startEpochDay).atStartOfDay(zone).toInstant()
        return property.getDateIterator(Date.from(startInstant), tz)
    }

    private fun advanceToLowerBound(iterator: DateIterator, from: Long) {
        val fromInstant = LocalDate.ofEpochDay(from).atStartOfDay(zone).toInstant()
        iterator.advanceTo(Date.from(fromInstant))
    }

    private fun collectDatesUntilUpperBound(
        iterator: DateIterator,
        to: Long?,
    ): List<Long> {
        val toExclusive = to?.let { upperExclusiveInstant(it) }
        val result = mutableListOf<Long>()

        while (iterator.hasNext()) {
            val instant = iterator.next().toInstant()
            if (toExclusive != null && !instant.isBefore(toExclusive)) break
            result += instant.atZone(zone).toLocalDate().toEpochDay()
        }
        return result
    }

    private fun upperExclusiveInstant(to: Long) =
        LocalDate.ofEpochDay(to).plusDays(1).atStartOfDay(zone).toInstant()

    private fun buildFinalOccurrenceList(
        expanded: List<Long>,
        fallbackEpochDay: Long,
    ): List<Long> = expanded.ifEmpty { listOf(fallbackEpochDay) }

    private fun parse(normalized: String): RecurrenceRule? =
        cache[normalized] ?: try {
            val context = ParseContext().apply { version = ICalVersion.V2_0 }
            scribe.parseText(normalized, null, ICalParameters(), context)
                .also {
                    if (cache.size >= cacheLimit) cache.clear()
                    cache[normalized] = it
                }
        } catch (_: RuntimeException) {
            null
        }

    private fun normalize(rrule: String?): String? =
        rrule?.trim()
            ?.removePrefix("RRULE:")
            ?.removePrefix("rrule:")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
}