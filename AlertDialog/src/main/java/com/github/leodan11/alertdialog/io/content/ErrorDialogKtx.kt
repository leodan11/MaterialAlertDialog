package com.github.leodan11.alertdialog.io.content

import android.content.Context
import androidx.annotation.MainThread
import androidx.fragment.app.Fragment
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.dist.base.PositiveButtonBuilder
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.CancellationException
import java.util.concurrent.TimeoutException

/**
 * Shows an HTTP error from an active UI context. Only [userMessage] and the HTTP status
 * are public by default. Enable [showDetails] only for responses safe to display.
 * A trusted HTTPS [baseUrl] additionally enables same-origin images and stylesheets.
 */
@MainThread
fun Context.showError(
    statusCode: Int,
    body: String? = null,
    contentType: String? = null,
    baseUrl: String? = null,
    userMessage: String? = null,
    showDetails: Boolean = false,
    onRetry: (() -> Unit)? = null,
): DialogAlertInterface = serverErrorAlertDialog {
    val payload = if (showDetails) {
        ServerErrorPayload.from(statusCode, contentType, body, baseUrl)
    } else {
        ServerErrorPayload.from(statusCode)
    }
    setPayload(payload)
    if (!userMessage.isNullOrBlank()) setMessage(userMessage)
    retryIfRequested(onRetry)
}.also { it.show() }

/** Shows a text or JSON error without assuming an HTTP status or trusting fields in [body]. */
@MainThread
fun Context.showError(
    body: String?,
    userMessage: String? = null,
    showDetails: Boolean = false,
    onRetry: (() -> Unit)? = null,
): DialogAlertInterface = showErrorEvent(
    message = userMessage,
    details = if (showDetails) body?.take(ServerErrorPayload.MAX_LENGTH) else null,
    onRetry = onRetry,
)

/** Shows a localized error without disclosing the exception message or stack trace. */
@MainThread
fun Context.showError(
    exception: Throwable,
    userMessage: String? = null,
    onRetry: (() -> Unit)? = null,
): DialogAlertInterface {
    if (exception is CancellationException) throw exception
    return showErrorEvent(userMessage, exception = exception, onRetry = onRetry)
}

private fun Context.showErrorEvent(
    message: String?,
    details: String? = null,
    exception: Throwable? = null,
    onRetry: (() -> Unit)?,
): DialogAlertInterface = materialAlertDialogEvents {
    val connectionFailure = exception is UnknownHostException || exception is SocketException
    setType(if (connectionFailure) Alert.State.WITHOUT_INTERNET else Alert.State.ERROR)
    setTitle(R.string.label_text_error)
    when {
        !message.isNullOrBlank() -> setMessage(message)
        exception is SocketTimeoutException || exception is TimeoutException -> setMessage(R.string.server_error_timeout)
        connectionFailure -> setMessage(R.string.error_connection)
        else -> setMessage(R.string.label_text_unknown_error)
    }
    if (!details.isNullOrBlank()) setDetails(details)
    setNegativeButton(R.string.label_text_close) { dialog, _ -> dialog.dismiss() }
    retryIfRequested(onRetry)
}.also { it.show() }

private fun PositiveButtonBuilder<*>.retryIfRequested(onRetry: (() -> Unit)?) {
    if (onRetry == null) return
    var consumed = false
    setPositiveButton(R.string.error_retry) { dialog, _ ->
        if (!consumed) {
            consumed = true
            dialog.dismiss()
            onRetry()
        }
    }
}

/** Shows an HTTP error from an attached fragment. See [Context.showError]. */
@MainThread
fun Fragment.showError(
    statusCode: Int,
    body: String? = null,
    contentType: String? = null,
    baseUrl: String? = null,
    userMessage: String? = null,
    showDetails: Boolean = false,
    onRetry: (() -> Unit)? = null,
): DialogAlertInterface =
    requireContext().showError(statusCode, body, contentType, baseUrl, userMessage, showDetails, onRetry)

/** Shows a non-HTTP text or JSON error from an attached fragment. */
@MainThread
fun Fragment.showError(
    body: String?,
    userMessage: String? = null,
    showDetails: Boolean = false,
    onRetry: (() -> Unit)? = null,
): DialogAlertInterface = requireContext().showError(body, userMessage, showDetails, onRetry)

/** Propagates cancellation even if the fragment has already detached. */
@MainThread
fun Fragment.showError(
    exception: Throwable,
    userMessage: String? = null,
    onRetry: (() -> Unit)? = null,
): DialogAlertInterface {
    if (exception is CancellationException) throw exception
    return requireContext().showError(exception, userMessage, onRetry)
}
