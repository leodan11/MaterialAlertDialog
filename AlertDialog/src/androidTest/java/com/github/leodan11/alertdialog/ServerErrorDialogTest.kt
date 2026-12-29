package com.github.leodan11.alertdialog

import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.leodan11.alertdialog.dist.ErrorPageClient
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface.UI
import com.github.leodan11.alertdialog.io.content.serverErrorAlertDialog
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class ServerErrorDialogTest {
    @Test
    fun htmlIsDetectedAndReducedToPlainText() {
        val html = """
            <!DOCTYPE html><html><head><title>Hidden</title></head>
            <body><STYLE>hidden</STYLE><script type="text/javascript">hidden()</script>
            <p>Service &amp; support</p><script>unfinished
        """.trimIndent()
        for (header in listOf(null, "TEXT/HTML; charset=UTF-8")) {
            val payload = ServerErrorPayload.from(503, header, html)
            assertEquals(ServerErrorPayload.Format.HTML, payload.format)
            assertEquals("Service & support", payload.body)
        }
    }

    @Test
    fun showsStatusMessageAndDetailsAndCloses() {
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            for (body in listOf("""{"error":"maintenance"}""", "Maintenance", null)) {
                lateinit var dialog: ServerErrorAlertDialog
                scenario.onActivity {
                    dialog = it.serverErrorAlertDialog {
                        setPayload(ServerErrorPayload.from(503, body = body))
                    }
                    dialog.show()
                }
                onView(withText(R.string.server_error_unavailable)).inRoot(isDialog()).check(matches(isDisplayed()))
                onView(isAssignableFrom(WebView::class.java)).inRoot(isDialog()).check(doesNotExist())
                if (body != null) onView(withText(body)).inRoot(isDialog()).check(matches(isDisplayed()))
                onView(withText(R.string.label_text_close)).inRoot(isDialog()).perform(click())
                scenario.onActivity { assertFalse(dialog.isShowing) }
            }
        }
    }

    @Test
    fun oversizedHtmlFallsBackToTextEvenAfterALongStyleBlock() {
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            lateinit var dialog: ServerErrorAlertDialog
            scenario.onActivity {
                val html = "<style>${"x".repeat(20_000)}</style><p>Maintenance</p>".padEnd(524_289)
                dialog = it.serverErrorAlertDialog {
                    setPayload(ServerErrorPayload.from(503, body = html))
                }
                dialog.show()
            }
            onView(withText(R.string.server_error_unavailable)).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(withText("Maintenance")).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(withText(R.string.label_text_close)).inRoot(isDialog()).perform(click())
            scenario.onActivity { assertFalse(dialog.isShowing) }
        }
    }

    @Test
    fun rendersStylesWithoutScriptsAndRecreatesRendererAfterDismissal() {
        val html = """
            <title>Maintenance</title>
            <style>body { min-height: 2400px; min-width: 860px }</style>
            <script>document.title = 'Executed'</script><p>Try later</p>
        """.trimIndent()
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            lateinit var dialog: ServerErrorAlertDialog
            scenario.onActivity {
                dialog = it.serverErrorAlertDialog {
                    setPayload(ServerErrorPayload.from(503, body = html))
                    setPositiveButton("Retry") { d, _ -> d.dismiss() }
                }
                dialog.show()
            }
            val ready = CountDownLatch(1)
            lateinit var first: WebView
            val web = onView(isAssignableFrom(WebView::class.java)).inRoot(isDialog())
            web.check { view, _ ->
                first = view as WebView
                assertFalse(first.settings.javaScriptEnabled)
                assertFalse(first.settings.allowFileAccess)
                assertFalse(first.settings.allowContentAccess)
                assertTrue(first.settings.blockNetworkLoads)
                fun awaitLayout() {
                    if (!first.isAttachedToWindow) return
                    if (first.progress == 100 && first.contentHeight >= 2400) ready.countDown()
                    else first.postOnAnimation { awaitLayout() }
                }
                awaitLayout()
            }
            assertTrue("CSS was not applied", ready.await(10, TimeUnit.SECONDS))
            scenario.onActivity {
                assertEquals("Maintenance", first.title)
                assertTrue(first.canScrollVertically(1))
                first.scrollTo(0, 800)
                assertEquals("Retry", dialog.getButton(UI.BUTTON_POSITIVE).text.toString())
            }
            onView(withText("Retry")).inRoot(isDialog()).check(matches(isCompletelyDisplayed())).perform(click())
            scenario.onActivity {
                assertFalse(dialog.isShowing)
                assertNull(first.parent)
                dialog.show()
            }
            web.check { view, _ ->
                val second = view as WebView
                assertNotSame(first, second)
                assertTrue(second.isAttachedToWindow)
                // The re-opened window may still be animating. Target its native action directly.
                assertTrue(dialog.getButton(UI.BUTTON_NEGATIVE).performClick())
                assertFalse(dialog.isShowing)
                assertNull(second.parent)
            }
        }
    }

    @Test
    fun onlySameOriginSubresourcesAreAllowed() {
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity {
                val web = WebView(it)
                try {
                    val client = ErrorPageClient("https://demo.example") {}
                    fun request(url: String, main: Boolean = false) = object : WebResourceRequest {
                        override fun getUrl() = Uri.parse(url)
                        override fun getMethod() = "GET"
                        override fun isForMainFrame() = main
                        override fun isRedirect() = false
                        override fun hasGesture() = false
                        override fun getRequestHeaders() = emptyMap<String, String>()
                    }
                    val css = request("https://demo.example:443/main.css")
                    assertNull(client.shouldInterceptRequest(web, css))
                    assertNotNull(ErrorPageClient(null) {}.shouldInterceptRequest(web, css))
                    for (url in listOf("http://demo.example", "https://demo.example.org/image.png",
                        "https://demo.example:8443", "file:///image.png", "content://example")) {
                        assertNotNull(client.shouldInterceptRequest(web, request(url)))
                    }
                    val navigation = request("https://demo.example/link", main = true)
                    assertTrue(client.shouldOverrideUrlLoading(web, navigation))
                    assertNotNull(client.shouldInterceptRequest(web, navigation))
                } finally {
                    web.destroy()
                }
            }
        }
    }
}
