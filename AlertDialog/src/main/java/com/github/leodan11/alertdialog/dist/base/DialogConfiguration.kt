package com.github.leodan11.alertdialog.dist.base

import androidx.annotation.FontRes
import com.github.leodan11.alertdialog.core.FontStyle
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.IconTintAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert

/**
 * Shared state for all v2 dialog builders.
 *
 * Specific builders must keep only values that define their own interaction
 * model, such as OTP length, progress or Lottie configuration.
 */
data class DialogConfiguration(
    var icon: IconAlert? = null,
    var iconTint: IconTintAlert? = null,
    var title: TitleAlert? = null,
    var message: MessageAlert<*>? = null,
    var positiveButton: ButtonAlertDialog? = null,
    var neutralButton: ButtonAlertDialog? = null,
    var negativeButton: ButtonAlertDialog? = null,
    var cancelable: Boolean = true,
    var gravity: Int? = null,
    var fontStyle: FontStyle? = null,
    @FontRes var customFontRes: Int? = null,
)
