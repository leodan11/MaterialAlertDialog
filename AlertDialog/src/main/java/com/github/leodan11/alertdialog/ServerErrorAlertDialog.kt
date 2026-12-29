package com.github.leodan11.alertdialog

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.WindowInsets
import android.view.WindowManager
import com.github.leodan11.alertdialog.databinding.MServerErrorDialogBinding
import com.github.leodan11.alertdialog.dist.EventsComponentBase
import com.github.leodan11.alertdialog.dist.ServerErrorPage
import com.github.leodan11.alertdialog.dist.base.DialogBuilder
import com.github.leodan11.alertdialog.dist.base.DialogConfiguration
import com.github.leodan11.alertdialog.dist.base.MessageBuilder
import com.github.leodan11.alertdialog.dist.base.NegativeButtonBuilder
import com.github.leodan11.alertdialog.dist.base.NeutralButtonBuilder
import com.github.leodan11.alertdialog.dist.base.PositiveButtonBuilder
import com.github.leodan11.alertdialog.dist.base.TitleBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.Config.DEFAULT_CHART_SEQUENCE_LENGTH
import com.github.leodan11.alertdialog.io.helpers.toMessageView
import com.github.leodan11.alertdialog.io.helpers.toTitleView
import com.github.leodan11.alertdialog.io.models.DetailsAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import com.github.leodan11.alertdialog.io.models.SpanLength
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.github.leodan11.customview.core.ReadMoreOption
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Renders a failed response supplied by the host app. Retry actions belong to the caller. */
class ServerErrorAlertDialog private constructor(
    context: Context,
    config: DialogConfiguration,
    payload: ServerErrorPayload,
) : EventsComponentBase(
    mContext = context,
    icon = IconAlert(R.drawable.ic_baseline_error),
    type = Alert.State.ERROR,
    backgroundColorSpanInt = null,
    backgroundColorSpanResource = null,
    countDownTimer = null,
    messageSpanLengthMax = DEFAULT_CHART_SEQUENCE_LENGTH,
    detailsSpanLengthMax = SpanLength(160, ReadMoreOption.TYPE_CHARACTER),
    title = config.title ?: TitleAlert(
        context.getString(R.string.server_error_title, payload.statusCode), Alert.TextAlignment.CENTER
    ),
    message = config.message ?: MessageAlert.text(
        context.getString(messageFor(payload.statusCode)), Alert.TextAlignment.CENTER
    ),
    details = if (payload.html == null && payload.body.isNotBlank()) DetailsAlert.text(payload.body) else null,
    mCancelable = config.cancelable,
    mPositiveButton = config.positiveButton,
    mNeutralButton = config.neutralButton,
    mNegativeButton = config.negativeButton,
) {
    init {
        if (payload.html == null) {
            createEventWindow(config.gravity)
        } else {
            val binding = MServerErrorDialogBinding.inflate(LayoutInflater.from(context))
            title.toTitleView(binding.errorTitle)
            message.toMessageView(binding.errorMessage)
            bindActions(binding.errorActions)
            registerDialogContent(context, binding.root)
            binding.errorTitle.setTextColor(getColorError())
            binding.errorPage.addOnAttachStateChangeListener(ServerErrorPage(binding, payload))

            val res = context.resources
            val inset = res.getDimensionPixelSize(R.dimen.dialog_spacing_m)
            var width = res.displayMetrics.widthPixels
            var height = (res.displayMetrics.heightPixels * 0.9f).toInt()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val metrics = context.getSystemService(WindowManager::class.java).currentWindowMetrics
                val bars = metrics.windowInsets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                )
                width = metrics.bounds.width() - bars.left - bars.right
                height = minOf(height, metrics.bounds.height() - bars.top - bars.bottom)
            }
            width = minOf(width, res.getDimensionPixelSize(R.dimen.server_error_max_width))
            height = minOf(height, res.getDimensionPixelSize(R.dimen.server_error_max_height))
            // AppCompat measures its custom panel with AT_MOST, even in a fixed-size window.
            binding.root.minimumHeight = height - 2 * inset
            mDialog = MaterialAlertDialogBuilder(context)
                .setBackgroundInsetStart(inset)
                .setBackgroundInsetEnd(inset)
                .setBackgroundInsetTop(inset)
                .setBackgroundInsetBottom(inset)
                .setView(binding.root)
                .setCancelable(mCancelable)
                .create().apply {
                    window?.setLayout(width, height)
                    config.gravity?.let { window?.setGravity(it) }
                }
        }
    }

    class Builder(context: Context) : DialogBuilder<Builder>(context),
        TitleBuilder<Builder>, MessageBuilder<Builder>, NegativeButtonBuilder<Builder>,
        NeutralButtonBuilder<Builder>, PositiveButtonBuilder<Builder> {

        override val defaultTitleAlignment = Alert.TextAlignment.CENTER
        private var payload: ServerErrorPayload? = null

        init {
            setNegativeButton(R.string.label_text_close) { dialog, _ -> dialog.dismiss() }
        }

        fun setPayload(payload: ServerErrorPayload) = apply { this.payload = payload }

        fun create(): ServerErrorAlertDialog {
            val response = checkNotNull(payload) { "Call setPayload before creating a server error dialog" }
            return applyCommonConfiguration(ServerErrorAlertDialog(context, configuration, response))
        }
    }
}

private fun messageFor(statusCode: Int) = when (statusCode) {
    401, 403 -> R.string.server_error_access
    404 -> R.string.server_error_not_found
    408, 504 -> R.string.server_error_timeout
    429 -> R.string.server_error_rate_limit
    in 500..599 -> R.string.server_error_unavailable
    else -> R.string.server_error_request
}
