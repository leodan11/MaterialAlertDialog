package com.github.leodan11.alertdialog

import androidx.appcompat.app.AppCompatActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.leodan11.alertdialog.io.content.serverErrorAlertDialog
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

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
            lateinit var dialog: ServerErrorAlertDialog
            scenario.onActivity {
                dialog = it.serverErrorAlertDialog {
                    setPayload(ServerErrorPayload.from(503, body = "<p>Maintenance</p>"))
                }
                dialog.show()
            }
            onView(withText(R.string.server_error_unavailable)).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(withText("Maintenance")).inRoot(isDialog()).check(matches(isDisplayed()))
            onView(withText(R.string.label_text_close)).inRoot(isDialog()).perform(click())
            scenario.onActivity { assertFalse(dialog.isShowing) }
        }
    }
}
