package app.lade.parser

import app.lade.parser.api.ParserContract
import app.lade.parser.api.ParserEntryModel
import app.lade.parser.api.ParserModel
import app.lade.parser.internal.rule.ParserOrchestrator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.fail
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class ChatParserTest {

    private val today: LocalDate = LocalDate.of(2026, 9, 23)
    private val orchestrator = ParserOrchestrator()
    private val catalog = TestParserMatchCatalog()

    @Test
    fun parsePhrases() = runBlocking {
        val json = javaClass.classLoader!!
            .getResourceAsStream("phrases.json")
            .bufferedReader(Charsets.UTF_8)
            .readText()
        val cases = PhraseLoader.load(json)
        val failures = mutableListOf<String>()

        cases.forEach { case ->
            try {
                val model = ParserModel(
                    raw = case.input,
                    entry = ParserEntryModel(
                        kind = ParserContract.find(),
                        title = ParserContract.find(),
                        dateFrom = ParserContract.find(),
                        dateTo = ParserContract.find(),
                        timeFrom = ParserContract.find(),
                        timeTo = ParserContract.find(),
                        rrule = ParserContract.find(),
                    ),
                )
                val actual = orchestrator.run(model, catalog.activeEntries(), today)
                assertCase(case, actual, today)
            } catch (e: AssertionError) {
                failures += "${case.input} → ${e.message}"
            }
        }

        if (failures.isNotEmpty()) {
            fail("${failures.size} из ${cases.size} фраз упали:\n\n${failures.joinToString("\n")}")
        }
    }

    private fun assertCase(case: PhraseCase, result: ParserModel, today: LocalDate) {
        val entry = result.entry

        case.kind?.let { expectedKind ->
            val actualKind = entry?.kind?.uppercase()
            assertEquals("kind", expectedKind, actualKind)
        }
        case.title?.let { expectedTitle ->
            val actualTitle = entry?.title
            val normalizedTitle = expectedTitle.replaceFirstChar { it.lowercase() }
            assertEquals("title", normalizedTitle, actualTitle)
        }
        case.dateFrom?.let {
            assertEquals("dateFrom", resolveDate(it, today).toString(), entry?.dateFrom)
        }
        case.dateTo?.let {
            assertEquals("dateTo", resolveDate(it, today).toString(), entry?.dateTo)
        }
        case.timeFrom?.let {
            assertEquals("timeFrom", it, entry?.timeFrom)
        }
        case.timeEnd?.let {
            assertEquals("timeEnd", it, entry?.timeTo)
        }
        case.rrule?.let {
            assertEquals("rrule", it, entry?.rrule)
        }
        case.remaining?.let {
            assertEquals("remaining", it, result.remaining)
        }
    }

    private fun assertEquals(field: String, expected: Any?, actual: Any?) {
        if (expected != actual) {
            throw AssertionError("$field: expected=$expected actual=$actual")
        }
    }

    private fun resolveDate(value: String, today: LocalDate): LocalDate =
        when (value) {
            "today" -> today
            "tomorrow" -> today.plusDays(1)
            "afterTomorrow" -> today.plusDays(2)
            "yesterday" -> today.minusDays(1)
            "dayAfterYesterday" -> today.minusDays(2)
            "monday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY))
            "tuesday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.TUESDAY))
            "wednesday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.WEDNESDAY))
            "thursday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.THURSDAY))
            "friday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
            "saturday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
            "sunday" -> today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            else -> LocalDate.parse(value)
        }
}