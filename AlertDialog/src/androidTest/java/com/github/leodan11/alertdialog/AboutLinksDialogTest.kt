package com.github.leodan11.alertdialog

import android.content.ActivityNotFoundException
import android.content.ContextWrapper
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.github.leodan11.alertdialog.io.models.AboutLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutLinksDialogTest {
    private val url = "https://example.org/docs"

    @Test
    fun customActionWorksWithoutDetailsAndLeavesDialogOpen() {
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            var clicked: String? = null
            lateinit var dialog: AboutAlertDialog
            scenario.onActivity { activity ->
                dialog = AboutAlertDialog.Builder(activity)
                    .addLink(R.string.label_text_help, url) { clicked = it }
                    .create()
                dialog.show()
            }
            onView(withText(R.string.label_text_help)).inRoot(isDialog()).perform(click())
            scenario.onActivity {
                assertEquals(url, clicked)
                assertTrue(dialog.isShowing)
                dialog.dismiss()
            }
        }
    }

    @Test
    fun sendsViewIntentAndHandlesMissingBrowser() {
        val context = object : ContextWrapper(InstrumentationRegistry.getInstrumentation().targetContext) {
            override fun startActivity(intent: Intent) {
                assertEquals(Intent.ACTION_VIEW, intent.action)
                assertEquals(url, intent.dataString)
                assertTrue(intent.hasCategory(Intent.CATEGORY_BROWSABLE))
                throw ActivityNotFoundException()
            }
        }
        assertFalse(AboutLink("Docs", url).open(context))
    }
}
