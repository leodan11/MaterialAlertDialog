package com.github.leodan11.alertdialog.io.models

import androidx.core.text.HtmlCompat

/** A bounded, plain-text preview. Pass only response data suitable for the user to see. */
class ServerErrorPayload private constructor(
    val statusCode: Int,
    val format: Format,
    val body: String,
) {
    enum class Format { EMPTY, HTML, JSON, TEXT }

    companion object {
        private const val MAX_LENGTH = 16_384
        private val htmlStart = Regex("""^<(?:!doctype\s+html|!--|[a-z][\w:-]*\b)""", RegexOption.IGNORE_CASE)
        private val hiddenBlocks = Regex(
            """(?is)<(script|style|head)\b[^>]*>.*?(?:</\1\s*>|$)|<img\b[^>]*>"""
        )

        /** Detect the response format without making a request or loading external content. */
        @JvmStatic
        fun from(statusCode: Int, contentType: String? = null, body: String? = null): ServerErrorPayload {
            val preview = body.orEmpty().take(MAX_LENGTH).trim { it.isWhitespace() || it == '\uFEFF' }
            val mime = contentType.orEmpty().substringBefore(';').trim().lowercase()
            val format = when {
                preview.isEmpty() -> Format.EMPTY
                mime == "text/html" || mime == "application/xhtml+xml" -> Format.HTML
                mime == "application/json" || mime.endsWith("+json") -> Format.JSON
                mime.isNotEmpty() -> Format.TEXT
                htmlStart.containsMatchIn(preview) -> Format.HTML
                preview.startsWith('{') || preview.startsWith('[') -> Format.JSON
                else -> Format.TEXT
            }
            val text = if (format == Format.HTML) {
                // Discard all spans, including URLSpan. Never display the response in a WebView.
                HtmlCompat.fromHtml(preview.replace(hiddenBlocks, " "), HtmlCompat.FROM_HTML_MODE_COMPACT)
                    .toString().trim()
            } else preview
            return ServerErrorPayload(statusCode, format, text.take(MAX_LENGTH))
        }
    }
}
