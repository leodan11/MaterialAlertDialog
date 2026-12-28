package com.github.leodan11.alertdialog

import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.leodan11.alertdialog.core.BaseDialog
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DialogSmokeTest {
    @Test
    fun destroyingHostDismissesVisibleDialogBeforeTimeout() {
        lateinit var dialog: ProgressVectorAlertDialog
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                dialog = ProgressVectorAlertDialog.Builder(activity).setTimeout(5000).create()
                dialog.show()
                assertTrue(dialog.isShowing)
            }
        }
        assertFalse(dialog.isShowing)
    }

    @Test
    fun builtInDialogsShowAndDismiss() {
        ActivityScenario.launch(AppCompatActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val launcher = activity.activityResultRegistry.register(
                    "settings", ActivityResultContracts.StartActivityForResult()
                ) {}
                checkDialog(AboutAlertDialog.Builder(activity).setApplicationName("Demo").create())
                checkDialog(MaterialAlertDialogCentered.Builder(activity).setTitle("Title").create())
                checkDialog(MaterialAlertDialogEvents.Builder(activity).setDetails("Details").create())
                checkDialog(IOSAlertDialog.Builder(activity).setMessage("Message").create())
                checkDialog(MaterialAlertDialogInput.Builder(activity).setTitle("Input").create())
                checkDialog(MaterialAlertDialogSignIn.Builder(activity).setTitle("Sign in").create())
                checkDialog(MaterialAlertDialogVerificationCode.Builder(activity).setInputCodeLength(8).create())
                checkDialog(ProgressAlertDialog.Builder(activity).setIndeterminable(true).create())
                checkDialog(ProgressVectorAlertDialog.Builder(activity).setMessage("Loading").create())
                checkDialog(IOSProgressDialog.Builder(activity).setMessage("Loading").create())
                checkDialog(MaterialAlertDialogVector.Builder(activity).setMessage("Loading").create())
                checkDialog(LottieAlertDialog.Builder(activity).setAnimation(R.raw.animation_welcome).create())
                checkDialog(SettingsAlertDialog.Builder(activity).setLaunch(launcher).create())
                launcher.unregister()
            }
        }
    }

    private fun checkDialog(dialog: BaseDialog<*>) {
        val name = dialog.javaClass.simpleName
        assertFalse(name, dialog.isShowing)
        try {
            dialog.show()
            assertTrue(name, dialog.isShowing)
        } finally {
            dialog.dismiss()
        }
        assertFalse(name, dialog.isShowing)
    }
}
