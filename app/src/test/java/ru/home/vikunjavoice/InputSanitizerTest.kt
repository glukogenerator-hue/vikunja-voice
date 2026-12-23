package ru.home.vikunjavoice

import org.junit.Assert.assertEquals
import org.junit.Test

class InputSanitizerTest {

    @Test
    fun `кириллица вырезается из токена`() {
        assertEquals("tk_abc123", InputSanitizer.cleanToken("tk_Вabc123"))
        assertEquals("tk_abc123", InputSanitizer.cleanToken("  tk_abc123\n"))
    }

    @Test
    fun `добавляется https если схемы нет`() {
        assertEquals("https://task.example.ru", InputSanitizer.normalizeServerUrl("task.example.ru/"))
        assertEquals("http://192.168.1.10:3456", InputSanitizer.normalizeServerUrl(" http://192.168.1.10:3456/ "))
        assertEquals("https://task.example.ru", InputSanitizer.normalizeServerUrl("https://task.example.ru/"))
    }
}
