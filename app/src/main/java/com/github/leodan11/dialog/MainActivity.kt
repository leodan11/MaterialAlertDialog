package com.github.leodan11.dialog

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.github.leodan11.alertdialog.AboutAlertDialog
import com.github.leodan11.alertdialog.IOSAlertDialog
import com.github.leodan11.alertdialog.IOSProgressDialog
import com.github.leodan11.alertdialog.LottieAlertDialog
import com.github.leodan11.alertdialog.MaterialAlertDialogCentered
import com.github.leodan11.alertdialog.MaterialAlertDialogEvents
import com.github.leodan11.alertdialog.MaterialAlertDialogInput
import com.github.leodan11.alertdialog.MaterialAlertDialogVector
import com.github.leodan11.alertdialog.MaterialAlertDialogVerificationCode
import com.github.leodan11.alertdialog.ProgressAlertDialog
import com.github.leodan11.alertdialog.ProgressVectorAlertDialog
import com.github.leodan11.alertdialog.SettingsAlertDialog
import com.github.leodan11.alertdialog.api.chroma.ColorMode
import com.github.leodan11.alertdialog.api.chroma.ColorSelectListener
import com.github.leodan11.alertdialog.api.chroma.MaterialChromaDialog
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.content.materialAlertDialogSignIn
import com.github.leodan11.alertdialog.io.content.serverErrorAlertDialog
import com.github.leodan11.alertdialog.io.content.showError
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import com.github.leodan11.dialog.databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import com.github.leodan11.alertdialog.R as AlertDialogR

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val launchSettings =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            Toast.makeText(this, "Settings activity closed", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        with(binding.included) {

            buttonActionAbout.setOnClickListener {
                AboutAlertDialog.Builder(this@MainActivity)
                    .setApplicationIcon(R.mipmap.ic_launcher_round)
                    .setApplicationName(R.string.app_name)
                    .setCountDownTimer(DialogAlertInterface.UI.BUTTON_POSITIVE, 2000)
                    .setApplicationVersion("2.1.0")
                    .setApplicationLegalese("MaterialAlertDialog for Android")
                    .setApplicationDetails("Explore the source code or preview the documentation URL.")
                    .addLink("Source code", "https://github.com/leodan11/MaterialAlertDialog")
                    .addLink("Preview wiki URL", "https://github.com/leodan11/MaterialAlertDialog/wiki") { url ->
                        Toast.makeText(this@MainActivity, url, Toast.LENGTH_LONG).show()
                    }
                    .setCancelable(false)
                    .setPositiveButton { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionAlert.setOnClickListener {
                MaterialAlertDialogCentered.Builder(this@MainActivity)
                    .setIcon(R.mipmap.ic_launcher_round)
                    .setTitle("Lorem Ipsum")
                    .setMessage("What is Lorem Ipsum?")
                    .setCancelable(false)
                    .setCountDownTimer(DialogAlertInterface.UI.BUTTON_POSITIVE, 4000)
                    .setPositiveButton(
                        ButtonIconAlert(
                            R.drawable.ic_baseline_light_mode,
                            Alert.IconGravity.END
                        )
                    ) { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionAlertIOS.setOnClickListener {
                IOSAlertDialog.Builder(this@MainActivity)
                    .setTitle("Lorem Ipsum")
                    .setMessage("What is Lorem Ipsum?")
                    .setCancelable(false)
                    .setGravity(Gravity.TOP)
                    .setCountDownTimer(DialogAlertInterface.UI.BUTTON_POSITIVE, 6000)
                    .setPositiveButton { dialog, _ -> dialog.dismiss() }
                    .setNegativeButton { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionAlertPlus.setOnClickListener {
                MaterialAlertDialogEvents.Builder(this@MainActivity)
                    .setIcon(R.drawable.ic_baseline_light_mode)
                    .setBackgroundColorSpan(60, 100, 200)
                    .setCountDownTimer(DialogAlertInterface.UI.BUTTON_POSITIVE, 8000)
                    .setTitle("Lorem Ipsum")
                    .setMessage("What is Lorem Ipsum?")
                    .setDetails("Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Elettra sheets containing Lorem Ipsum passages, and more recently with desktop publishing software like Aldus PageMaker including versions of Lorem Ipsum.")
                    .setCancelable(false)
                    .setPositiveButton { dialog, _ -> dialog.dismiss() }
                    .setNeutralButton { dialog, _ -> dialog.dismiss() }
                    .setNegativeButton(ButtonIconAlert(R.drawable.ic_baseline_close)) { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionAutoError.setOnClickListener { chooseSampleError() }

            buttonActionServerError.setOnClickListener { showMaintenance(showDetails = true) }

            buttonActionServerErrorDebug.setOnClickListener {
                // Synthetic diagnostic page only. Never expose real debug traces in production.
                val html = resources.openRawResource(R.raw.server_error_debug).bufferedReader().use { it.readText() }
                serverErrorAlertDialog {
                    setPayload(ServerErrorPayload.from(500, "text/html", html))
                    setMessage("Sample trace. Pinch to zoom or scroll sideways.")
                }.show()
            }

            buttonActionServerErrorJson.setOnClickListener {
                val payload = ServerErrorPayload.from(
                    statusCode = 429,
                    contentType = "application/json",
                    body = """
                        {
                          "error": "rate_limit_exceeded",
                          "retry_after_seconds": 60
                        }
                    """.trimIndent()
                )
                serverErrorAlertDialog {
                    setPayload(payload)
                    setMessage("Too many requests. Try again in one minute.")
                }.show()
            }

            buttonActionCode.setOnClickListener {
                MaterialAlertDialogVerificationCode.Builder(this@MainActivity)
                    .setIcon(R.drawable.ic_baseline_light_mode)
                    .setTitle("Verification code")
                    .setInputCodeLength(8)
                    .setMessage("Enter the 8-character code sent to your phone.")
                    .setCancelable(false)
                    .setMessageOTPVisible(false)
                    .setNeedReason(false)
                    .setPositiveButton { dialog, code, reason, firstInput, secondInput ->
                        Toast.makeText(
                            this@MainActivity,
                            "Code: $code, Reason: $reason, First: $firstInput, Second: $secondInput",
                            Toast.LENGTH_LONG
                        ).show()
                        dialog.dismiss()
                    }
                    .setNegativeButton { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionLogin.setOnClickListener {
                materialAlertDialogSignIn {
                    setIcon(R.drawable.ic_baseline_light_mode)
                    setTitle("Lorem Ipsum")
                    setBoxCornerRadius(30f)
                    setCountDownTimer(DialogAlertInterface.UI.BUTTON_POSITIVE, 4000)
                    setCancelable(false)
                    setPositiveButton { dialog, _, _ -> dialog.dismiss() }
                    setNegativeButton(ButtonIconAlert(R.drawable.ic_baseline_close)) { dialog, _ -> dialog.dismiss() }
                }.show()
            }

            buttonActionProgress.setOnClickListener {
                ProgressVectorAlertDialog.Builder(this@MainActivity)
                    .setTitle("Lorem Ipsum")
                    .setMessage("What is Lorem Ipsum?")
                    .setTimeout(5000)
                    .create()
                    .show()
            }

            buttonActionProgressIOS.setOnClickListener {
                IOSProgressDialog.Builder(this@MainActivity)
                    .setMessage("What is Lorem Ipsum?")
                    .create()
                    .show()
            }

            buttonActionProgresLottie.setOnClickListener {
                LottieAlertDialog.Builder(this@MainActivity)
                    .setAnimation(AlertDialogR.raw.animation_welcome)
                    .setCancelable(false)
                    .setLayoutParams(200)
                    .setTimeout(10000)
                    .create()
                    .show()
            }

            buttonActionProgressSmall.setOnClickListener {
                MaterialAlertDialogVector.Builder(this@MainActivity)
                    .setMessage(AlertDialogR.string.label_text_charging_please)
                    .create()
                    .show()
            }

            buttonActionCircularProgress.setOnClickListener {
                ProgressAlertDialog.Builder(this@MainActivity)
                    .setIcon(R.drawable.ic_baseline_light_mode)
                    .setTitle("Lorem Ipsum")
                    .setMessage("What is Lorem Ipsum?")
                    .setIndeterminable(true)
                    .setCancelable(false)
                    .setNegativeButton(ButtonIconAlert(R.drawable.ic_baseline_close)) { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionInput.setOnClickListener {
                MaterialAlertDialogInput.Builder(this@MainActivity)
                    .setIcon(R.drawable.ic_baseline_light_mode)
                    .setTitle("Lorem Ipsum")
                    .setMessage("What is Lorem Ipsum?")
                    .setCountDownTimer(DialogAlertInterface.UI.BUTTON_POSITIVE, 6000)
                    .setCancelable(false)
                    .setNegativeButton { dialog, _ -> dialog.dismiss() }
                    .setPositiveButton { dialog, contentValue ->
                        Toast.makeText(this@MainActivity, contentValue, Toast.LENGTH_LONG).show()
                        dialog.dismiss()
                    }
                    .create()
                    .show()
            }

            buttonActionFragment.setOnClickListener {
                val dialog: BlankFragment = BlankFragment.newInstance()
                dialog.isCancelable = false
                dialog.show(supportFragmentManager, dialog.tag)
            }

            buttonActionSettings.setOnClickListener {
                SettingsAlertDialog.Builder(this@MainActivity)
                    .setLaunch(launchSettings)
                    .setCancelable(false)
                    .setPositiveButton(AlertDialogR.string.label_text_open_settings) { dialog, _ -> dialog.dismiss() }
                    .setNegativeButton(AlertDialogR.string.label_text_cancel) { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }

            buttonActionChroma.setOnClickListener {
                MaterialChromaDialog.Builder()
                    .initialColor(Color.BLUE)
                    .colorMode(ColorMode.HSV)
                    .onColorSelected(object : ColorSelectListener {
                        override fun onColorSelected(color: Int) {
                            buttonActionChroma.setBackgroundColor(color)
                        }
                    })
                    .create()
                    .show(supportFragmentManager, "ChromaDialog")
            }

        }

    }

    private fun showMaintenance(showDetails: Boolean) {
        val html = resources.openRawResource(R.raw.server_error).bufferedReader().use { it.readText() }
        showError(statusCode = 503, body = html, contentType = "text/html", showDetails = showDetails) {
            Toast.makeText(this, "Demo retry", Toast.LENGTH_SHORT).show()
        }
    }

    private fun chooseSampleError() {
        val samples = listOf<Pair<String, () -> Unit>>(
            "HTTP 503 · Message only" to { showMaintenance(showDetails = false) },
            "HTTP 503 · Styled page" to { showMaintenance(showDetails = true) },
            "JSON · Custom message" to {
                showError(body = """{"message":"Internal order ID: 123"}""", userMessage = "Could not save your order.")
            },
            "Text · Show details" to {
                showError(body = "Choose a different name.", userMessage = "Name already taken.", showDetails = true)
            },
            "Connection failed" to { showError(UnknownHostException("demo.example")) },
            "Timeout · Retry" to {
                showError(SocketTimeoutException()) {
                    Toast.makeText(this, "Demo retry", Toast.LENGTH_SHORT).show()
                }
            },
            "Unexpected exception" to { showError(IllegalStateException("Internal state")) },
        )
        MaterialAlertDialogBuilder(this)
            .setTitle("Choose a sample error")
            .setItems(samples.map { it.first }.toTypedArray()) { _, index -> samples[index].second() }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}