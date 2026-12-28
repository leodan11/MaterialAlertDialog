package com.github.leodan11.alertdialog

import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload.Format
import org.junit.Assert.assertEquals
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
}
