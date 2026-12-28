package com.github.leodan11.alertdialog

import android.content.Context
import com.github.leodan11.alertdialog.dist.EventsComponentBase
import com.github.leodan11.alertdialog.dist.base.DialogBuilder
import com.github.leodan11.alertdialog.dist.base.DialogConfiguration
import com.github.leodan11.alertdialog.dist.base.MessageBuilder
import com.github.leodan11.alertdialog.dist.base.NegativeButtonBuilder
import com.github.leodan11.alertdialog.dist.base.NeutralButtonBuilder
import com.github.leodan11.alertdialog.dist.base.PositiveButtonBuilder
import com.github.leodan11.alertdialog.dist.base.TitleBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.Config.DEFAULT_CHART_SEQUENCE_LENGTH
import com.github.leodan11.alertdialog.io.models.DetailsAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import com.github.leodan11.alertdialog.io.models.SpanLength
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.github.leodan11.customview.core.ReadMoreOption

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
    details = payload.body.takeIf { it.isNotBlank() }?.let { DetailsAlert.text(it) },
    mCancelable = config.cancelable,
    mPositiveButton = config.positiveButton,
    mNeutralButton = config.neutralButton,
    mNegativeButton = config.negativeButton,
) {
    init {
        createEventWindow(config.gravity)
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
