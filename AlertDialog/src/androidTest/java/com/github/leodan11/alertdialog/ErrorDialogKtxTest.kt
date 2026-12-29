package com.github.leodan11.alertdialog

import android.view.View
import android.webkit.WebView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.doesNotExist
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.leodan11.alertdialog.dist.EventsComponentBase
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface.UI
import com.github.leodan11.alertdialog.io.content.showError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException
import java.util.concurrent.TimeoutException

@RunWith(AndroidJUnit4::class)
class ErrorDialogKtxTest {
    private fun EventsComponentBase.text(id: Int) =
        getButton(UI.BUTTON_NEGATIVE).rootView.findViewById<TextView>(id).text.toString()

    @Test
    fun httpHidesBodyAndIgnoresBaseUrlUntilDetailsAreAuthorized() {
        val html = "<h1>Maintenance</h1>"
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            lateinit var dialog: ServerErrorAlertDialog
            scenario.onActivity {
                dialog = it.showError(503, html, baseUrl = "ignored") as ServerErrorAlertDialog
                assertTrue(dialog.isShowing)
                assertEquals(it.getString(R.string.server_error_unavailable), dialog.text(R.id.textViewMessageAlertDialog))
                assertTrue(dialog.text(R.id.textViewDetailsAlertDialog).isEmpty())
                assertEquals(View.GONE, dialog.getButton(UI.BUTTON_POSITIVE).visibility)
            }
            val web = onView(isAssignableFrom(WebView::class.java)).inRoot(isDialog())
            web.check(doesNotExist())
            scenario.onActivity {
                dialog.dismiss()
                val fragment = Fragment()
                it.supportFragmentManager.beginTransaction().add(fragment, "error").commitNow()
                dialog = fragment.showError(503, html, showDetails = true) as ServerErrorAlertDialog
            }
            web.check(matches(isDisplayed()))
            scenario.onActivity { dialog.dismiss() }
        }
    }

    @Test
    fun jsonAndTextWithoutStatusNeverSupplyThePublicMessage() {
        val json = """{"message":"private diagnostic"}"""
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val fragment = Fragment()
                activity.supportFragmentManager.beginTransaction().add(fragment, "error").commitNow()
                for (body in listOf(json, "private diagnostic")) {
                    val hidden = activity.showError(body) as MaterialAlertDialogEvents
                    assertEquals(activity.getString(R.string.label_text_error), hidden.text(R.id.textViewTitleAlertDialog))
                    assertEquals(activity.getString(R.string.label_text_unknown_error), hidden.text(R.id.textViewMessageAlertDialog))
                    assertTrue(hidden.text(R.id.textViewDetailsAlertDialog).isEmpty())
                    hidden.dismiss()

                    val visible = fragment.showError(body, "Public message", showDetails = true) as MaterialAlertDialogEvents
                    assertEquals("Public message", visible.text(R.id.textViewMessageAlertDialog))
                    assertEquals(body, visible.text(R.id.textViewDetailsAlertDialog))
                    visible.dismiss()
                }
                val http = activity.showError(429, json, userMessage = "Try later") as ServerErrorAlertDialog
                assertEquals("Try later", http.text(R.id.textViewMessageAlertDialog))
                assertTrue(http.text(R.id.textViewDetailsAlertDialog).isEmpty())
                http.dismiss()
            }
        }
    }

    @Test
    fun exceptionsUseLocalizedMessagesAndNeverShowTechnicalDetails() {
        val cases = listOf(
            SocketTimeoutException("private") to R.string.server_error_timeout,
            TimeoutException("private") to R.string.server_error_timeout,
            ConnectException("private") to R.string.error_connection,
            UnknownHostException("private") to R.string.error_connection,
            IOException("private") to R.string.label_text_unknown_error,
            IllegalStateException("private") to R.string.label_text_unknown_error,
        )
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                for ((error, message) in cases) {
                    val dialog = activity.showError(error) as MaterialAlertDialogEvents
                    assertEquals(activity.getString(message), dialog.text(R.id.textViewMessageAlertDialog))
                    assertTrue(dialog.text(R.id.textViewDetailsAlertDialog).isEmpty())
                    dialog.getButton(UI.BUTTON_NEGATIVE).performClick()
                    assertFalse(dialog.isShowing)
                }
            }
        }
    }

    @Test
    fun cancellationIsRethrownEvenWhenDetached() {
        val cancelled = CancellationException("cancelled")
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity {
                assertSame(cancelled, assertThrows(CancellationException::class.java) { it.showError(cancelled) })
                assertSame(cancelled, assertThrows(CancellationException::class.java) { Fragment().showError(cancelled) })
            }
            onView(withText(R.string.label_text_error)).check(doesNotExist())
        }
    }

    @Test
    fun retryRunsOnceAfterDismissalAndNeverOnClose() {
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val fragment = Fragment()
                activity.supportFragmentManager.beginTransaction().add(fragment, "error").commitNow()
                var calls = 0
                lateinit var dialog: EventsComponentBase
                val retry: () -> Unit = {
                    assertFalse(dialog.isShowing)
                    calls++
                }
                dialog = fragment.showError(SocketTimeoutException(), onRetry = retry) as MaterialAlertDialogEvents
                val button = dialog.getButton(UI.BUTTON_POSITIVE)
                assertEquals(activity.getString(R.string.error_retry), button.text.toString())
                button.performClick()
                button.performClick()
                assertEquals(1, calls)
                dialog = activity.showError(404, onRetry = retry) as ServerErrorAlertDialog
                assertEquals(activity.getString(R.string.server_error_not_found), dialog.text(R.id.textViewMessageAlertDialog))
                assertEquals(View.VISIBLE, dialog.getButton(UI.BUTTON_POSITIVE).visibility)
                dialog.getButton(UI.BUTTON_NEGATIVE).performClick()
                assertFalse(dialog.isShowing)
                assertEquals(1, calls)
            }
        }
    }
}
