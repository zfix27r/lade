package app.lade.parser

import app.lade.domain.models.EntryKind
import app.lade.parser.internal.match.ParserMatchEntry
import app.lade.parser.internal.match.ParserMatchNeedle
import org.json.JSONObject

class TestParserMatchCatalog {

    data class CorpusJson(
        val fileName: String,
        val entryKind: EntryKind,
    )

    private val corpora = listOf(
        CorpusJson("corpus-habit.json", EntryKind.HABIT),
        CorpusJson("corpus-event.json", EntryKind.EVENT),
        CorpusJson("corpus-task.json", EntryKind.TASK),
        CorpusJson("corpus-schedule.json", EntryKind.SCHEDULE),
    )

    internal fun activeEntries(): List<ParserMatchEntry> {
        val classLoader = javaClass.classLoader!!
        return corpora.flatMap { corpus ->
            val json = classLoader
                .getResourceAsStream("chat/${corpus.fileName}")
                .bufferedReader(Charsets.UTF_8)
                .readText()
            val root = JSONObject(json)
            val entries = root.getJSONArray("entries")
            (0 until entries.length()).map { i ->
                val entry = entries.getJSONObject(i)
                val needlesArr = entry.getJSONArray("needles")
                val needles = (0 until needlesArr.length()).map { j ->
                    val needle = needlesArr.getJSONObject(j)
                    ParserMatchNeedle(
                        text = needle.getString("text"),
                        intent = needle.optString("intent").takeIf { it.isNotBlank() },
                    )
                }
                ParserMatchEntry(
                    systemKey = entry.getString("systemKey"),
                    entryKind = corpus.entryKind,
                    title = entry.getString("title"),
                    needles = needles,
                )
            }
        }
    }
}