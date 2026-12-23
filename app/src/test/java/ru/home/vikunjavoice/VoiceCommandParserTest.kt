package ru.home.vikunjavoice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class VoiceCommandParserTest {

    private val zone = ZoneId.of("Europe/Moscow")
    private val now: ZonedDateTime = ZonedDateTime.of(2026, 11, 15, 12, 0, 0, 0, zone)

    @Test
    fun `выполни задачу`() {
        val c = VoiceCommandParser.parse("выполни позвонить в налоговую", now)
        assertEquals(VoiceCommand.Complete("позвонить в налоговую"), c)
    }

    @Test
    fun `закрой задачу с префиксом`() {
        val c = VoiceCommandParser.parse("закрой задачу купить молоко", now)
        assertEquals(VoiceCommand.Complete("купить молоко"), c)
    }

    @Test
    fun `удали задачу`() {
        val c = VoiceCommandParser.parse("удали задачу старое дело", now)
        assertEquals(VoiceCommand.Remove("старое дело"), c)
    }

    @Test
    fun `перенеси на завтра`() {
        val c = VoiceCommandParser.parse("перенеси отчёт на завтра в 10", now)
        assertEquals(
            VoiceCommand.Move(
                query = "отчёт",
                dueIso = "2026-11-16T07:00:00Z",
                dueLabel = "16 ноября, 10:00",
            ),
            c,
        )
    }

    @Test
    fun `что на сегодня`() {
        assertEquals(VoiceCommand.ListToday, VoiceCommandParser.parse("что на сегодня", now))
    }

    @Test
    fun `список задач на сегодня`() {
        assertEquals(
            VoiceCommand.ListToday,
            VoiceCommandParser.parse("список задач на сегодня", now),
        )
    }

    @Test
    fun `обычная фраза - не команда`() {
        assertNull(VoiceCommandParser.parse("купить хлеб завтра", now))
    }

    @Test
    fun `перенос без даты - не команда`() {
        assertNull(VoiceCommandParser.parse("перенеси отчёт на когда-нибудь", now))
    }

    @Test
    fun `команда не зависит от регистра`() {
        val c = VoiceCommandParser.parse("ВЫПОЛНИ Отчёт", now)
        assertTrue(c is VoiceCommand.Complete)
        assertEquals("отчёт", (c as VoiceCommand.Complete).query)
    }
}
