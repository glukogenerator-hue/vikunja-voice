package ru.home.vikunjavoice

import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Голосовые команды над существующими задачами (не создание). */
sealed class VoiceCommand {
    data class Complete(val query: String) : VoiceCommand()
    data class Remove(val query: String) : VoiceCommand()
    data class Move(val query: String, val dueIso: String, val dueLabel: String) : VoiceCommand()
    object ListToday : VoiceCommand()
}

object VoiceCommandParser {

    private val DATE_LABEL: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM, HH:mm", Locale("ru"))

    fun parse(raw: String, now: ZonedDateTime = ZonedDateTime.now()): VoiceCommand? {
        val text = raw.trim().lowercase(Locale("ru"))
        if (text.isEmpty()) return null

        Regex("^(?:выполни|закрой|отметь выполненной|отметь выполненным|сделано)\\s+(?:задачу\\s+)?(.+)$")
            .find(text)?.let { m ->
                val query = cleanQuery(m.groupValues[1])
                if (query.isNotBlank()) return VoiceCommand.Complete(query)
            }

        Regex("^(?:удали|сотри|убери)\\s+(?:задачу\\s+)?(.+)$").find(text)?.let { m ->
            val query = cleanQuery(m.groupValues[1])
            if (query.isNotBlank()) return VoiceCommand.Remove(query)
        }

        Regex("^(?:перенеси|передвинь|отложи)\\s+(?:задачу\\s+)?(.+?)\\s+(?:на|к)\\s+(.+)$")
            .find(text)?.let { m ->
                val query = cleanQuery(m.groupValues[1])
                val parsed = RussianDateParser.parse(m.groupValues[2].trim(), now)
                val due = parsed.due
                if (query.isNotBlank() && due != null) {
                    return VoiceCommand.Move(
                        query = query,
                        dueIso = due.withZoneSameInstant(ZoneOffset.UTC).format(DateTimeFormatter.ISO_INSTANT),
                        dueLabel = due.format(DATE_LABEL),
                    )
                }
            }

        Regex("^(?:что|какие)\\s+(?:у\\s+меня\\s+)?(?:на\\s+)?(?:сегодня|сегодняшний\\s+день)(?:\\s+задачи)?\\s*\\??$")
            .let { if (it.matches(text)) return VoiceCommand.ListToday }
        Regex("^(?:задачи|список\\s+задач)\\s+на\\s+сегодня\\s*\\??$")
            .let { if (it.matches(text)) return VoiceCommand.ListToday }
        return null
    }

    private fun cleanQuery(s: String): String =
        s.trim().trim('?', '.', ',', '!', ' ')
}
