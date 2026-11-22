package com.github.leodan11.alertdialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import com.github.leodan11.alertdialog.core.applyDialogResponsiveWidth
import com.github.leodan11.alertdialog.core.applyKeyboardResize
import com.github.leodan11.alertdialog.dist.InputComponentBase
import com.github.leodan11.alertdialog.io.models.BoxCornerRadiusTextField
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonCountDownTimer
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.IconInputDialog
import com.github.leodan11.alertdialog.io.models.IconTintAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MaterialAlertDialogInput private constructor(
    mContext: Context,
    mIcon: IconAlert?,
    mTintColor: IconTintAlert?,
    mTitle: TitleAlert?,
    mMessage: MessageAlert<*>?,
    maskedFormatter: String?,
    mCountDownTimer: ButtonCountDownTimer?,
    mCounterMaxLength: Int?,
    mBoxCornerRadius: BoxCornerRadiusTextField?,
    mStartIcon: IconInputDialog?,
    mEndIcon: IconInputDialog?,
    inputTextHide: String,
    inputTextHelper: String?,
    inputTextError: String?,
    inputTextDefault: String?,
    mCancelable: Boolean,
    mGravity: Int?,
    mPositiveButton: ButtonAlertDialog?,
    mNegativeButton: ButtonAlertDialog?,
) : InputComponentBase(
    mContext = mContext,
    icon = mIcon,
    iconTintColor = mTintColor,
    title = mTitle,
    message = mMessage,
    maskedFormatter = maskedFormatter,
    counterMax = mCounterMaxLength,
    boxCornerRadius = mBoxCornerRadius,
    countDownTimer = mCountDownTimer,
    startIcon = mStartIcon,
    endIcon = mEndIcon,
    inputTextHide = inputTextHide,
    inputTextHelper = inputTextHelper,
    inputTextError = inputTextError,
    inputTextDefault = inputTextDefault,
    isCancelable = mCancelable,
    positiveButton = mPositiveButton,
    negativeButton = mNegativeButton
) {

    // Init Dialog
    init {
        val builder = MaterialAlertDialogBuilder(mContext)
        val inflater: LayoutInflater = LayoutInflater.from(mContext)
        val dialogView: View = createView(inflater)
        builder.setView(dialogView)
        // Set Cancelable property
        builder.setCancelable(mCancelable)
        // Create and show dialog
        mDialog = builder.create()
        mDialog?.applyDialogResponsiveWidth()
        mDialog?.applyKeyboardResize()
        mDialog?.window?.apply {
            mGravity?.let { setGravity(it) }
        }
    }

    /**
     * Creates a builder for a progress alert dialog that uses the default alert dialog theme.
     * The default alert dialog theme is defined by [android.R.attr.alertDialogTheme] within the parent context's theme.
     * @param context the parent context
     */
    class Builder(context: Context) :
        InputComponentBase.Builder<MaterialAlertDialogInput>(context = context) {

        override fun createDialog(): MaterialAlertDialogInput {
            return MaterialAlertDialogInput(
                mContext = context,
                mIcon = configuration.icon,
                mTintColor = iconTintColor,
                mTitle = configuration.title,
                mMessage = configuration.message,
                maskedFormatter = maskedFormatter,
                mCountDownTimer = countDownTimer,
                mCounterMaxLength = counterMaxLength,
                mBoxCornerRadius = boxCornerRadius,
                mStartIcon = startIcon,
                mEndIcon = endIcon,
                inputTextHide = inputTextHide,
                inputTextHelper = inputTextHelper,
                inputTextError = inputTextError,
                inputTextDefault = inputTextDefault,
                mCancelable = configuration.cancelable,
                mGravity = configuration.gravity,
                mPositiveButton = configuration.positiveButton,
                mNegativeButton = configuration.negativeButton
            )
        }

    }

}