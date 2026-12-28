package com.github.leodan11.alertdialog

import android.graphics.Rect
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.HorizontalScrollView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.github.leodan11.customview.widget.PinView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class VerificationCodeLayoutTest {
    @Test
    fun wideCharactersStayVisibleWhileTypingAndDeleting() {
        val input = InstrumentationRegistry.getInstrumentation()
        val code = "WM1234567890"
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity {
                MaterialAlertDialogVerificationCode.Builder(it)
                    .setInputCodeLength(code.length)
                    .setNeedReason(false)
                    .create().show()
            }
            lateinit var row: RecyclerView
            lateinit var viewport: HorizontalScrollView
            onView(withId(R.id.otp_scroll_view)).inRoot(isDialog()).check { view, _ ->
                viewport = view as HorizontalScrollView
                val pin = viewport.findViewById<PinView>(R.id.otpTextView)
                row = pin.getChildAt(0) as RecyclerView
                assertEquals(code.length, row.childCount)
                row.getChildAt(0).requestFocus()
            }

            fun checkFocus(index: Int) {
                val ready = CountDownLatch(1)
                scenario.onActivity {
                    val field = row.getChildAt(index)
                    val bounds = Rect()
                    fun awaitFocus() {
                        if (!field.isAttachedToWindow) return
                        field.getDrawingRect(bounds)
                        viewport.offsetDescendantRectToMyCoords(field, bounds)
                        if (field.hasFocus() && bounds.left >= viewport.scrollX &&
                            bounds.right <= viewport.scrollX + viewport.width
                        ) ready.countDown() else field.postOnAnimation { awaitFocus() }
                    }
                    field.postOnAnimation { awaitFocus() }
                }
                val reached = ready.await(2, TimeUnit.SECONDS)
                scenario.onActivity {
                    val field = row.getChildAt(index) as EditText
                    assertTrue("Field $index: focus=${row.indexOfChild(row.focusedChild)}, " +
                        "viewport=${viewport.scrollX}, field=${field.left}, scroll=${field.scrollX}", reached)
                    assertTrue(field.width >= field.resources.getDimensionPixelSize(R.dimen.dialog_otp_cell_width))
                }
            }

            for ((index, letter) in code.withIndex()) {
                checkFocus(index)
                scenario.onActivity {
                    val field = row.focusedChild as EditText
                    field.onCreateInputConnection(EditorInfo())!!.commitText(letter.toString(), 1)
                }
            }
            input.waitForIdleSync()
            scenario.onActivity {
                assertEquals(code, viewport.findViewById<PinView>(R.id.otpTextView).text)
            }
            for (index in code.indices.reversed()) {
                input.sendKeyDownUpSync(KeyEvent.KEYCODE_DEL)
                checkFocus(index)
                scenario.onActivity {
                    assertEquals(code.take(index), viewport.findViewById<PinView>(R.id.otpTextView).text.orEmpty())
                }
            }
        }
    }
}
