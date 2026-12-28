package com.github.leodan11.alertdialog

import com.github.leodan11.alertdialog.io.models.AboutLink
import org.junit.Assert.assertThrows
import org.junit.Test

class AboutLinkTest {
    @Test
    fun acceptsAbsoluteHttpsLinksOnly() {
        AboutLink("Docs", "HTTPS://example.org:8443/docs?q=1#intro")
        for (url in listOf(
            "http://example.org", "//example.org", "https:example.org", "https:///docs",
            "https://name@example.org", "https://example.org:70000", "https://bad host",
            "javascript:alert(1)", "file:///docs", "intent://example.org"
        )) {
            assertThrows(url, IllegalArgumentException::class.java) { AboutLink("Docs", url) }
        }
        assertThrows(IllegalArgumentException::class.java) { AboutLink(" ", "https://example.org") }
    }
}
