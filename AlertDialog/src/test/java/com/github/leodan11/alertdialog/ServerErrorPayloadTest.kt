package com.github.leodan11.alertdialog

import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload.Format
import com.github.leodan11.alertdialog.io.models.httpsOrigin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ServerErrorPayloadTest {
    @Test
    fun detectsJsonByHeaderOrPrefixAndRespectsExplicitText() {
        assertEquals(Format.JSON, ServerErrorPayload.from(400, "Application/Problem+JSON; charset=utf-8", "{}").format)
        assertEquals(Format.JSON, ServerErrorPayload.from(400, body = "\uFEFF [1]").format)
        assertEquals(Format.TEXT, ServerErrorPayload.from(400, "text/plain", "<p>literal</p>").format)
        assertEquals(Format.TEXT, ServerErrorPayload.from(400, body = "Bad request").format)
    }

    @Test
    fun emptyAndLargeBodiesAreBounded() {
        assertEquals(Format.EMPTY, ServerErrorPayload.from(404).format)
        assertEquals(Format.EMPTY, ServerErrorPayload.from(503, "text/html", " \n").format)
        assertEquals(16_384, ServerErrorPayload.from(500, body = "a".repeat(20_000)).body.length)
    }

    @Test
    fun retainsOnlyCompleteHtmlDocuments() {
        val page = "<p>ok</p>".padEnd(512 * 1024)
        val base = "https://example.org:8443/errors/"
        val payload = ServerErrorPayload.from(500, body = page, baseUrl = base)
        assertEquals(page, payload.html)
        assertEquals(base, payload.baseUrl)
        assertNull(ServerErrorPayload.from(500, body = page + "x").html)
        assertNull(ServerErrorPayload.from(500, "text/plain", page).html)
        assertNull(ServerErrorPayload.from(500, "application/json", "{}").html)
    }

    @Test
    fun acceptsOnlyAbsoluteHttpsOriginsWithoutCredentials() {
        assertEquals("https://example.org", httpsOrigin("HTTPS://EXAMPLE.ORG:443/a"))
        assertEquals("https://example.org:8443", httpsOrigin("https://example.org:8443/"))
        for (url in listOf("", "/path", "http://example.org", "file:///x", "https://",
            "https://user@example.org", "https://example.org:65536", "https://example.org:0")) {
            assertThrows(IllegalArgumentException::class.java) {
                ServerErrorPayload.from(404, baseUrl = url)
            }
        }
    }
}
