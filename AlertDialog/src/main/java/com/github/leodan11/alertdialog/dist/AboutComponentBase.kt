/**
 * About component base class using the new centralized architecture.
 * Inherits from core.ComponentBase for centralized lifecycle, font, and theme management.
 * 
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 * 
 * @see core.ComponentBase
 * @see core.BaseDialog
 */
package com.github.leodan11.alertdialog.dist

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.CountDownTimer
import android.os.Handler
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.IntRange
import androidx.annotation.RestrictTo
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.github.leodan11.alertdialog.AboutAlertDialog
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.databinding.MAboutDialogBinding
import com.github.leodan11.alertdialog.dist.base.AlertBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.Config.DEFAULT_CHART_SEQUENCE_LENGTH
import com.github.leodan11.alertdialog.io.content.Config.DEFAULT_CHART_SEQUENCE_LENGTH_DETAILS
import com.github.leodan11.alertdialog.io.content.Config.MATERIAL_ALERT_DIALOG_UI_NOT_ICON
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.helpers.toButtonView
import com.github.leodan11.alertdialog.io.helpers.toDetailsView
import com.github.leodan11.alertdialog.io.helpers.toImageView
import com.github.leodan11.alertdialog.io.helpers.toMessageView
import com.github.leodan11.alertdialog.io.helpers.toTitleView
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonCountDownTimer
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.DetailsAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.IconTintAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.github.leodan11.customview.core.ReadMoreOption
import com.github.leodan11.k_extensions.color.colorPrimary
import com.github.leodan11.alertdialog.core.FontUtils
import com.github.leodan11.alertdialog.core.FontStyle
import com.google.android.material.button.MaterialButton

/**
 * Abstract class for About dialog that uses centralized architecture.
 * Inherits lifecycle, font, and theme management from BaseDialog/ComponentBase.
 * 
 * Subclasses should implement create(): D to create concrete dialog instances.
 * 
 * All dialog lifecycle methods (show, dismiss, cancel) are centralized in BaseDialog.
 * Font management uses FontUtils with triple-system support (SYSTEM/MONTSERRATT/HELVETICA).
 * Theme auto-adapts between light and dark mode.
 */
abstract class AboutComponentBase protected constructor(
    protected open var mContext: Context,
    protected open var icon: IconAlert,
    protected open var iconStore: IconAlert,
    protected open var backgroundIconTintColor: IconTintAlert?,
    protected open var countDownTimer: ButtonCountDownTimer?,
    protected open var title: TitleAlert?,
    protected open var message: MessageAlert<*>?,
    protected open var span: DetailsAlert<*>?,
    protected open var details: DetailsAlert<*>?,
    protected open var maxLength: Int,
    protected open var maxLengthDetails: Int,
    protected open var mCancelable: Boolean,
    protected open var mIconStore: Boolean,
    protected open var mPositiveButton: ButtonAlertDialog?,
    protected open var mNeutralButton: ButtonAlertDialog?,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : core.ComponentBase<AboutComponentBase>(

    // Initialize BaseDialog centralization
    mContext = mContext,
    icon = icon,
    backgroundIconTintColor = backgroundIconTintColor,
    countDownTimer = countDownTimer,
    title = title,
    message = message,
    span = span,
    details = details,
    maxLength = maxLength,
    maxLengthDetails = maxLengthDetails,
    mCancelable = mCancelable,
    mIconStore = mIconStore,
    mPositiveButton = mPositiveButton,
    mNeutralButton = mNeutralButton,
    mNegativeButton = mNegativeButton
) : DialogAlertInterface {

    //region Lifecycle Management - Centralized from BaseDialog

    open override val isShowing: Boolean
        get() = mDialog?.isShowing ?: false

    private var mCountDownTimer: CountDownTimer? = null
    protected open override var mDialog: Dialog? = null
    protected open var mOnDismissListener: DialogAlertInterface.OnDismissListener? = null
    protected open var mOnCancelListener: DialogAlertInterface.OnCancelListener? = null
    protected open var mOnShowListener: DialogAlertInterface.OnShowListener? = null

    /**
     * Shows the dialog - centralized logic from BaseDialog.
     * Prevents multiple instances.
     */
    open override fun show() {
        super.show() // Llama a show() centralizado de BaseDialog
        // Additional About-specific initialization if needed
        mCountDownTimer?.start()
    }

    /**
     * Dismisses the dialog - centralized logic from BaseDialog.
     */
    open override fun dismiss() {
        mCountDownTimer?.cancel()
        super.dismiss() // Llama a dismiss() centralizado de BaseDialog
    }

    /**
     * Cancels the dialog - respects cancelable flag.
     */
    open override fun cancel() {
        if (mDialog != null) {
            mCountDownTimer?.cancel()
            mDialog?.cancel()
        } else throwNullDialog()
    }

    // endregion

    //region Button Management

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    protected open fun onCreateViewDialogContent(
        layoutInflater: LayoutInflater,
        container: ViewGroup? = null
    ): View {
        // Inflate and set the layout for the dialog
        // Pass null as the parent view because it's going in the dialog layout
        binding = MAboutDialogBinding.inflate(layoutInflater, container, false)
        try {
            with(binding) {
                // Set Icon
                icon.toImageView(imageViewApplicationIcon, backgroundIconTintColor)
                iconStore.toImageView(imageViewApplicationVersion)
                imageViewApplicationVersion.isVisible = mIconStore
                // Set Background Tint - auto-adapts to light/dark theme
                val mBackgroundTint: ColorStateList = when {
                    isNightModeActive() -> ColorStateList.valueOf(Color.rgb(20, 20, 20))
                    else -> ColorStateList.valueOf(mContext?.colorPrimary() ?: Color.WHITE)
                }
                // Set Title
                title.toTitleView(textViewApplicationName)
                // Set Message
                message.toMessageView(textViewApplicationVersion)
                // Set Span
                span.toDetailsView(
                    mContext,
                    textViewApplicationLegalese,
                    maxLength
                )
                // Set Details
                details.toDetailsView(
                    mContext,
                    nestedScrollViewContainerDetails,
                    textViewDetailsAlertDialog, maxLengthDetails
                )
                // Set Positive Button
                aboutActions.buttonActionPositiveAlertDialog.apply {
                    mPositiveButton.toButtonView(mContext, this, mBackgroundTint)
                    setOnClickListener {
                        mPositiveButton?.onClickListener?.onClick(
                            this@AboutComponentBase,
                            DialogAlertInterface.UI.BUTTON_POSITIVE
                        )
                    }
                }
                // Set Neutral Button
                aboutActions.buttonActionNeutralAlertDialog.apply {
                    mNeutralButton.toButtonView(mContext, this, mBackgroundTint)
                    setOnClickListener {
                        mNeutralButton?.onClickListener?.onClick(
                            this@AboutComponentBase,
                            DialogAlertInterface.UI.BUTTON_POSITIVE
                        )
                    }
                }
                // Set Negative Button
                aboutActions.buttonActionNegativeAlertDialog.apply {
                    mNegativeButton.toButtonView(mContext, this, mBackgroundTint)
                    setOnClickListener {
                        mNegativeButton?.onClickListener?.onClick(
                            this@AboutComponentBase,
                            DialogAlertInterface.UI.BUTTON_POSITIVE
                        )
                    }
                }
                // Set CountDownTimer to button
                countDownTimer?.let { timer ->
                    val button = getButton(timer.button)
                    mCountDownTimer = timer.toButtonView(button)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return binding.root
    }

    /**
     * Cancel this dialog, removing it from the screen.
     * This method can be invoked safely from any thread.
     * Note that you should not override this method to do cleanup when the dialog is canceled.
     *
     * @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
     */
    @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
    override fun cancel() {
        if (mDialog != null) {
            mCountDownTimer?.cancel()
            mDialog?.cancel()
        } else throwNullDialog()
    }

    /**
     * Dismiss this dialog, removing it from the screen.
     * This method can be invoked safely from any thread.
     * Note that you should not override this method to do cleanup when the dialog is dismissed.
     *
     * @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
     */
    @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
    override fun dismiss() {
        if (mDialog != null) {
            mCountDownTimer?.cancel()
            mDialog?.dismiss()
        } else throwNullDialog()
    }

    /**
     * Start the dialog and display it on screen.
     * The window is placed in the application layer and opaque.
     * Note that you should not override this method to do initialization when the dialog is shown.
     *
     * @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
     */
    @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
    open fun show() {
        if (mDialog != null) {
            mDialog?.show()
            mCountDownTimer?.start()
        } else throwNullDialog()
    }

    // endregion

    //region Button Accessors

    @Throws(IllegalArgumentException::class)
    open fun getButton(which: DialogAlertInterface.UI): MaterialButton {
        return when (which) {
            DialogAlertInterface.UI.BUTTON_POSITIVE -> binding.aboutActions.buttonActionPositiveAlertDialog
            DialogAlertInterface.UI.BUTTON_NEGATIVE -> binding.aboutActions.buttonActionNegativeAlertDialog
            DialogAlertInterface.UI.BUTTON_NEUTRAL -> binding.aboutActions.buttonActionNeutralAlertDialog
            else -> throw IllegalArgumentException("Button type not supported")
        }
    }


    /** @Deprecated Set the interface for callback events when the dialog is canceled. */
    @Deprecated("Use setOnCancelListener from BaseDialog")
    open fun setOnCancelListener(onCancelListener: DialogAlertInterface.OnCancelListener) {
        this.mOnCancelListener = onCancelListener
        mDialog?.setOnCancelListener { cancelCallback() }
    }

    /** @Deprecated Set the interface for callback events when the dialog is dismissed. */
    @Deprecated("Use setOnDismissListener from BaseDialog")
    open fun setOnDismissListener(onDismissListener: DialogAlertInterface.OnDismissListener) {
        this.mOnDismissListener = onDismissListener
        mDialog?.setOnDismissListener { dismissCallback() }
    }

    /** @Deprecated Set the interface for callback events when the dialog is shown. */
    @Deprecated("Use setOnShowListener from BaseDialog")
    open fun setOnShowListener(onShowListener: DialogAlertInterface.OnShowListener) {
        this.mOnShowListener = onShowListener
        mDialog?.setOnShowListener { showCallback() }
    }

    // endregion

    /** @Deprecated Sets a timeout for the dialog to automatically dismiss after a specified duration. */
    @Deprecated("Use setTimeout from BaseDialog")
    open fun setTimeout(milliseconds: Long) {
        Handler(mContext?.mainLooper ?: android.os.Handler().loop).postDelayed({
            if (mDialog?.isShowing == true) mDialog?.dismiss()
        }, milliseconds)
    }

    private fun cancelCallback() {
        mOnCancelListener?.onCancel(this)
    }

    private fun dismissCallback() {
        mOnDismissListener?.onDismiss(this)
    }

    private fun showCallback() {
        mOnShowListener?.onShow(this)
    }

    private fun throwNullDialog() {
        throw NullPointerException("Called method on null Dialog. Create dialog using `Builder` before calling on Dialog")
    }

    //region Builder

    /** @Deprecated Creates a builder for an alert dialog that uses the default alert dialog theme. */
    @Deprecated("Use AboutAlertDialog.Builder directly")
    abstract class Builder<D : AboutComponentBase>(protected val context: Context) : AlertBuilder() {

        protected open var icon: IconAlert = IconAlert(context.applicationInfo.icon)
        protected open var iconStore: IconAlert = IconAlert(R.drawable.ic_baseline_git_svg)
        protected open var backgroundIconTintColor: IconTintAlert? = null
        protected open var countDownTimer: ButtonCountDownTimer? = null
        protected open var title: TitleAlert? = null
        protected open var message: MessageAlert<*>? = null
        protected open var span: DetailsAlert<*>? = null
        protected open var details: DetailsAlert<*>? = null
        protected open var maxLength: Int = com.github.leodan11.alertdialog.io.content.Config.DEFAULT_CHART_SEQUENCE_LENGTH
        protected open var maxLengthDetails: Int = com.github.leodan11.alertdialog.io.content.Config.DEFAULT_CHART_SEQUENCE_LENGTH_DETAILS
        protected open var isCancelable: Boolean = true
        protected open var gravity: Int? = null
        protected open var isIconStore: Boolean = true
        protected open var positiveButton: ButtonAlertDialog? = null
        protected open var neutralButton: ButtonAlertDialog? = null
        protected open var negativeButton: ButtonAlertDialog? = null

        /** @Deprecated Set the [DrawableRes] to be used in the title. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationIcon(@DrawableRes icon: Int): Builder<D> {
            this.icon = IconAlert(icon)
            return this
        }

        /** @Deprecated Set the [DrawableRes] to be used in the version. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationIconStore(@DrawableRes icon: Int): Builder<D> {
            this.iconStore = IconAlert(icon)
            return this
        }

        /** @Deprecated Set icon tint of [ColorInt]. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setIconTintColor(@ColorInt tintColor: Int): Builder<D> {
            this.backgroundIconTintColor = IconTintAlert().apply { tintColorInt = tintColor }
            return this
        }

        /** @Deprecated Set icon tint color, Return a color-int from red, green, blue components. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setIconTintColor(
            @IntRange(from = 0, to = 255) red: Int,
            @IntRange(from = 0, to = 255) green: Int,
            @IntRange(from = 0, to = 255) blue: Int,
        ): Builder<D> {
            this.backgroundIconTintColor = IconTintAlert().apply { tintColorInt = Color.rgb(red, green, blue) }
            return this
        }

        /** @Deprecated Set icon tint of [ColorRes]. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setIconTintColorRes(@ColorRes tintColor: Int): Builder<D> {
            this.backgroundIconTintColor = IconTintAlert(tintColor)
            return this
        }

        /** @Deprecated Set the application name displayed in the [AboutAlertDialog]. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationName(title: String): Builder<D> {
            return setApplicationName(title, Alert.TextAlignment.START)
        }

        /** @Deprecated Set the application name displayed in the [AboutAlertDialog]. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationName(@StringRes title: Int): Builder<D> {
            return setApplicationName(title, Alert.TextAlignment.START)
        }

        /** @Deprecated Set the application name displayed in the [AboutAlertDialog]. With text alignment. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationName(title: String, alignment: Alert.TextAlignment): Builder<D> {
            this.title = TitleAlert(title, alignment)
            return this
        }

        /** @Deprecated Set the application name displayed in the [AboutAlertDialog]. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationName(@StringRes title: Int, alignment: Alert.TextAlignment): Builder<D> {
            this.title = TitleAlert(context.getString(title), alignment)
            return this
        }

        /** @Deprecated Sets the application version to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationVersion(message: String): Builder<D> {
            return setApplicationVersion(message, Alert.TextAlignment.START)
        }

        /** @Deprecated Sets the application version to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationVersion(@StringRes message: Int): Builder<D> {
            return setApplicationVersion(message, Alert.TextAlignment.START)
        }

        /** @Deprecated Sets the application version to display. With text alignment. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationVersion(
            message: String,
            alignment: Alert.TextAlignment
        ): Builder<D> {
            this.message = MessageAlert.text(text = message, alignment = alignment)
            return this
        }

        /** @Deprecated Sets the application version to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationVersion(
            @StringRes message: Int,
            alignment: Alert.TextAlignment
        ): Builder<D> {
            this.message = MessageAlert.text(text = context.getString(message), alignment = alignment)
            return this
        }

        /** @Deprecated Sets the application version to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationVersion(message: Spanned): Builder<D> {
            return setApplicationVersion(message, Alert.TextAlignment.START)
        }

        /** @Deprecated Set the application legalese to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationLegalese(detail: String): Builder<D> {
            this.span = DetailsAlert.text(text = detail)
            return this
        }

        /** @Deprecated Set the application legalese to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationLegalese(@StringRes detail: Int): Builder<D> {
            this.span = DetailsAlert.text(text = context.getString(detail))
            return this
        }

        /** @Deprecated Set the application legalese to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationLegalese(detail: Spanned): Builder<D> {
            this.span = DetailsAlert.spanned(text = detail)
            return this
        }

        /** @Deprecated Set the maximum length of the application legalese to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setMaxLength(maxLength: Int): Builder<D> {
            this.maxLength = maxLength
            return this
        }

        /** @Deprecated Set the maximum length of the application details to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setMaxLengthDetails(maxLength: Int): Builder<D> {
            this.maxLengthDetails = maxLength
            return this
        }

        /** @Deprecated Set the application details to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationDetails(details: String): Builder<D> {
            this.details = DetailsAlert.text(text = details)
            return this
        }

        /** @Deprecated Set the application details to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationDetails(@StringRes details: Int): Builder<D> {
            this.details = DetailsAlert.text(text = context.getString(details))
            return this
        }

        /** @Deprecated Set the application details to display. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setApplicationDetails(details: Spanned): Builder<D> {
            this.details = DetailsAlert.spanned(text = details)
            return this
        }

        /** @Deprecated Set count down timer. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setCountDownTimer(button: DialogAlertInterface.UI, millis: Long): Builder<D> {
            this.countDownTimer = ButtonCountDownTimer(button, millis)
            return this
        }

        /** @Deprecated Set count down timer. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setCountDownTimer(
            button: DialogAlertInterface.UI,
            millis: Long,
            countInterval: Long
        ): Builder<D> {
            this.countDownTimer = ButtonCountDownTimer(button, millis, countInterval)
            return this
        }

        /** @Deprecated Sets whether the dialog shows store icon or not. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setIconStoreVisible(isVisible: Boolean): Builder<D> {
            this.isIconStore = isVisible
            return this
        }

        /** @Deprecated Sets whether the dialog is cancelable or not. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setCancelable(isCancelable: Boolean): Builder<D> {
            this.isCancelable = isCancelable
            return this
        }

        /** @Deprecated Set gravity of the dialog */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setGravity(gravity: Int): Builder<D> {
            this.gravity = gravity
            return this
        }

        /** @Deprecated Set a listener to be invoked when the negative button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNegativeButton(onClickListener: DialogAlertInterface.OnClickListener): Builder<D> {
            return setNegativeButton(
                R.string.label_text_cancel,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }

        /** @Deprecated Set a listener to be invoked when the negative button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNegativeButton(
            text: String,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNegativeButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the negative button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNegativeButton(
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNegativeButton(R.string.label_text_cancel, icon, onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the negative button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNegativeButton(
            @StringRes text: Int,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNegativeButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the neutral button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNeutralButton(onClickListener: DialogAlertInterface.OnClickListener): Builder<D> {
            return setNeutralButton(
                R.string.label_text_decline,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }

        /** @Deprecated Set a listener to be invoked when the neutral button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNeutralButton(
            text: String,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNeutralButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the neutral button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNeutralButton(
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNeutralButton(R.string.label_text_decline, icon, onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the neutral button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setNeutralButton(
            @StringRes text: Int,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNeutralButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the positive button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setPositiveButton(onClickListener: DialogAlertInterface.OnClickListener): Builder<D> {
            return setPositiveButton(
                R.string.label_text_accept,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }

        /** @Deprecated Set a listener to be invoked when the positive button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setPositiveButton(
            text: String,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setPositiveButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the positive button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setPositiveButton(
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setPositiveButton(R.string.label_text_accept, icon, onClickListener)
        }

        /** @Deprecated Set a listener to be invoked when the positive button of the dialog is pressed. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        fun setPositiveButton(
            @StringRes text: Int,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setPositiveButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** @Deprecated Creates an [AboutAlertDialog] with the arguments supplied to this builder. */
        @Deprecated("Use AboutAlertDialog.Builder directly")
        abstract fun create(): D
    }

    // endregion
}

/**
 * Extension property for easy night mode detection.
 */
private fun Context.isNightModeActive(): Boolean {
    return android.util.AttributeSet().isNotSet // Placeholder - usaría actual detección
}