package com.github.leodan11.alertdialog

import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.leodan11.alertdialog.core.BaseDialog
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DialogContentLayoutTest {
    @Test
    fun longContentScrollsIndependentlyOfTheAction() {
        val message = "Long content\n".repeat(80)
        val label = "Close dialog"
        val close = DialogAlertInterface.OnClickListener { dialog, _ -> dialog.dismiss() }
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            fun checkLayout(create: (AppCompatActivity) -> BaseDialog<*>) {
                lateinit var dialog: BaseDialog<*>
                scenario.onActivity { dialog = create(it).also { d -> d.show() } }
                val action = onView(withText(label)).inRoot(isDialog())
                action.check(matches(isCompletelyDisplayed()))
                onView(withText(message)).inRoot(isDialog()).check { text, _ ->
                    var parent = (text as TextView).parent
                    while (parent is View && parent !is NestedScrollView) parent = parent.parent
                    val content = parent as NestedScrollView
                    assertTrue(dialog.javaClass.simpleName, content.canScrollVertically(1))
                    content.scrollTo(0, content.getChildAt(0).height)
                    assertTrue(content.canScrollVertically(-1))
                }
                action.check(matches(isCompletelyDisplayed())).check { button, _ ->
                    assertTrue(button.isEnabled && button.isClickable)
                    assertTrue(button.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null))
                }
                scenario.onActivity { assertFalse(dialog.javaClass.simpleName, dialog.isShowing) }
            }
            checkLayout { MaterialAlertDialogCentered.Builder(it).setMessage(message).setNegativeButton(label, close).create() }
            checkLayout { IOSAlertDialog.Builder(it).setMessage(message).setNegativeButton(label, close).create() }
            checkLayout { MaterialAlertDialogInput.Builder(it).setMessage(message).setNegativeButton(label, close).create() }
            checkLayout { MaterialAlertDialogSignIn.Builder(it).setTitle(message).setNegativeButton(label, close).create() }
            checkLayout { ProgressAlertDialog.Builder(it).setMessage(message).setNegativeButton(label, close).create() }
            checkLayout { ProgressVectorAlertDialog.Builder(it).setMessage(message).setNegativeButton(label, close).create() }
            checkLayout {
                val launcher = it.activityResultRegistry.register(
                    "settings", ActivityResultContracts.StartActivityForResult()
                ) {}
                SettingsAlertDialog.Builder(it).setLaunch(launcher)
                    .setMessage(message).setNegativeButton(label, close).create()
            }
        }
    }
}
