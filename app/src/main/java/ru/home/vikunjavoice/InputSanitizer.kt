package ru.home.vikunjavoice

/** Приведение вводимых адреса сервера и токена к безопасному виду. */
object InputSanitizer {

    /** В токене допустима только печатная латиница/цифры/символы ASCII без пробелов. */
    fun cleanToken(raw: String): String = raw.filter { it.code in 33..126 }

    /** Убираем пробелы и добавляем схему, если её забыли. */
    fun normalizeServerUrl(raw: String): String {
        var url = raw.trim().filter { it.code in 33..126 }.trimEnd('/')
        if (url.isNotEmpty() && !url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        return url
    }
}
