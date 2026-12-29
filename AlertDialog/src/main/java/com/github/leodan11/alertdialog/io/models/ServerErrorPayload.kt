package com.github.leodan11.alertdialog.io.models

import androidx.core.text.HtmlCompat
import java.net.URI
import java.net.URISyntaxException

/** Bounded response data. Pass only content suitable for the user to see. */
class ServerErrorPayload private constructor(
    val statusCode: Int,
    val format: Format,
    private val preview: String,
    val html: String?,
    val baseUrl: String?,
) {
    enum class Format { EMPTY, HTML, JSON, TEXT }

    /** Plain text for native dialogs, including the fallback when WebView is unavailable. */
    val body: String by lazy {
        if (format == Format.HTML) {
            HtmlCompat.fromHtml(preview, HtmlCompat.FROM_HTML_MODE_COMPACT)
                .toString().trim().take(MAX_LENGTH)
        } else preview
    }

    companion object {
        internal const val MAX_LENGTH = 16_384
        private const val MAX_HTML_LENGTH = 512 * 1024
        private val htmlStart = Regex("""^<(?:!doctype\s+html|!--|[a-z][\w:-]*\b)""", RegexOption.IGNORE_CASE)
        private val hiddenBlocks = Regex(
            """(?is)<(script|style|head)\b[^>]*>.*?(?:</\1\s*>|$)|<img\b[^>]*>"""
        )

        /**
         * Detects the format without making a request. A trusted HTTPS [baseUrl] opts in to
         * same-origin stylesheets and images when the dialog displays the HTML.
         */
        @JvmStatic
        @JvmOverloads
        fun from(
            statusCode: Int,
            contentType: String? = null,
            body: String? = null,
            baseUrl: String? = null,
        ): ServerErrorPayload {
            require(baseUrl == null || httpsOrigin(baseUrl) != null) {
                "Provide an absolute HTTPS base URL without credentials"
            }
            val source = body.orEmpty()
            val preview = source.take(MAX_HTML_LENGTH).trim { it.isWhitespace() || it == '\uFEFF' }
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
            if (format != Format.HTML) {
                return ServerErrorPayload(statusCode, format, preview.take(MAX_LENGTH), null, null)
            }
            // A long stylesheet must not consume the entire plain-text preview.
            val text = preview.replace(hiddenBlocks, " ").trim().take(MAX_LENGTH)
            val html = source.takeIf { it.length <= MAX_HTML_LENGTH }
            return ServerErrorPayload(statusCode, format, text, html, baseUrl)
        }
    }
}

/** Compare parsed origins, not URL prefixes. Default and explicit port 443 are equivalent. */
internal fun httpsOrigin(url: String): String? {
    val uri = try {
        URI(url).parseServerAuthority()
    } catch (_: URISyntaxException) {
        return null
    }
    val host = uri.host?.lowercase() ?: return null
    if (!uri.scheme.equals("https", true) || uri.rawUserInfo != null ||
        uri.rawAuthority.endsWith(':') || uri.port == 0 || uri.port !in -1..65535
    ) return null
    val port = if (uri.port == -1 || uri.port == 443) "" else ":${uri.port}"
    return "https://$host$port"
}
