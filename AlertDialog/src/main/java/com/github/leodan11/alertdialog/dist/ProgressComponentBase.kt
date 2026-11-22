/** 
 * Progress component base class using the new centralized architecture. 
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
import android.graphics.drawable.Drawable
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
import com.github.leodan11.alertdialog.ProgressAlertDialog
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.databinding.MDialogProgressBarBinding
import com.github.leodan11.alertdialog.dist.base.AlertBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.content.Config.MATERIAL_ALERT_DIALOG_UI_NOT_ICON
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.IconTintAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.github.leodan11.alertdialog.core.FontUtils
import com.github.leodan11.alertdialog.core.FontStyle
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator

abstract class ProgressComponentBase protected constructor(
    protected open var mContext: Context,
    protected open var icon: IconAlert?,
    protected open var tintColor: IconTintAlert?,
    protected open var progressType: Alert.Progress,
    protected open var title: TitleAlert?,
    protected open var message: MessageAlert<*>?,
    protected open var detailsLinearProgress: MessageAlert<*>?,
    protected open var mCancelable: Boolean,
    protected open var mIndeterminate: Boolean,
    protected open var mMax: Int,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : core.ComponentBase<ProgressComponentBase>(

    // Initialize BaseDialog centralization
    mContext = mContext,
    icon = icon,
    backgroundIconTintColor = tintColor,
    countDownTimer = null,
    title = title,
    message = message,
    span = null,
    details = detailsLinearProgress,
    maxLength = 0,
    maxLengthDetails = 0,
    mCancelable = mCancelable,
    mIconStore = false,
    mPositiveButton = null,
    mNeutralButton = null,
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
        // Additional Progress-specific initialization if needed
    }

    /** 
     * Dismisses the dialog - centralized logic from BaseDialog. 
     */
    open override fun dismiss() {
        super.dismiss() // Llama a dismiss() centralizado de BaseDialog
    }

    /** 
     * Cancels the dialog - respects cancelable flag. 
     */
    open override fun cancel() {
        if (mDialog != null) {
            mDialog?.cancel()
        } else throwNullDialog()
    }

    // end region

    //region View Creation

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    protected open fun createViewDialogContent(
        layoutInflater: LayoutInflater,
        container: ViewGroup? = null
    ): View {
        // Inflate and set the layout for the dialog
        // Pass null as the parent view because it's going in the dialog layout
        binding = MDialogProgressBarBinding.inflate(layoutInflater, container, false)
        try {
            with(binding) {
                // Set Icon
                icon?.toImageView(imageViewIconProgressIndicator, tintColor)
                // Set Title
                title?.toTitleView(textViewTitleDialogProgressIndicator)
                // Set header layout
                layoutContentHeaderProgressIndicator.isVisible = title != null || icon != null
                // Set content visibility based on progress type
                layoutContentBodyCircularProgressIndicator.isVisible =
                    progressType == Alert.Progress.CIRCULAR
                layoutContentBodyLinearProgressIndicator.isVisible =
                    progressType == Alert.Progress.LINEAR
                // Set Background Tint - auto-adapts to light/dark theme
                val mBackgroundTint: ColorStateList = when {
                    isNightModeActive() -> ColorStateList.valueOf(Color.rgb(20, 20, 20))
                    else -> ColorStateList.valueOf(mContext?.colorPrimary() ?: Color.WHITE)
                }
                // Set Message
                message?.toMessageView(textViewMessagesDialogCircularProgressIndicator)
                // Set Progress
                when (progressType) {
                    Alert.Progress.CIRCULAR -> {
                        mProgressCircular.apply {
                            setIndicatorColor(mContext.colorPrimary())
                            isIndeterminate = mIndeterminate
                        }
                    }
                    Alert.Progress.LINEAR -> {
                        mProgressLinear.apply {
                            if (mMax != 0) {
                                this@ProgressComponentBase.setMax(mMax)
                            }
                            setIndicatorColor(mContext.colorPrimary())
                            isIndeterminate = mIndeterminate
                            textViewProgressDialogLinearIndicator.isVisible = !mIndeterminate
                            textViewNumberDialogLinearIndicator.isVisible =
                                !mIndeterminate || detailsLinearProgress != null
                            if (!mIndeterminate) {
                                mViewUpdateHandler = Handler(mContext.mainLooper) {
                                    val progress = mProgressLinear.progress
                                    val max = mProgressLinear.max
                                    textViewNumberDialogLinearIndicator.text = String.format(
                                        Locale.getDefault(),
                                        mProgressNumberFormat,
                                        progress,
                                        max
                                    )
                                    val percent = progress.toDouble() / max.toDouble()
                                    val tmp =
                                        SpannableString(mProgressPercentFormat.format(percent))
                                    tmp.setSpan(
                                        android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                                        0,
                                        tmp.length,
                                        android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                    textViewProgressDialogLinearIndicator.text = tmp
                                    true
                                }
                            }
                            detailsLinearProgress?.let {
                                textViewNumberDialogLinearIndicator.text = it.getText()
                            }
                        }
                    }
                }
                // Set Negative Button - using FontUtils for font application
                buttonActionNegativeCircularProgressIndicator.apply {
                    FontUtils.applyFontTo(this, mContext, FontStyle.MONTSERRATT)
                    mNegativeButton?.toButtonView(mContext, this, mBackgroundTint)
                    setOnClickListener {
                        mNegativeButton?.onClickListener?.onClick(
                            this@ProgressComponentBase,
                            DialogAlertInterface.UI.BUTTON_NEGATIVE
                        )
                    }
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
     *@Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
     */
    @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
    override fun cancel() {
        if (mDialog != null) {
            mDialog?.cancel()
        } else throwNullDialog()
    }

    /** 
     * Dismiss this dialog, removing it from the screen.
     * This method can be invoked safely from any thread.
     * Note that you should not override this method to do cleanup when the dialog is dismissed.
     *@Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
     */
    @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
    override fun dismiss() {
        if (mDialog != null) {
            mDialog?.dismiss()
        } else throwNullDialog()
    }

    /** 
     * Start the dialog and display it on screen.
     * The window is placed in the application layer and opaque.
     * Note that you should not override this method to do initialization when the dialog is shown.
     *@Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
     */
    @Deprecated("Use show()/dismiss()/cancel() from BaseDialog instead")
    open fun show() {
        if (mDialog != null) {
            mDialog?.show()
        } else throwNullDialog()
    }

    // end region

    //region Button Accessors

    @Throws(IllegalArgumentException::class)
    open fun getButton(which: DialogAlertInterface.UI): MaterialButton {
        return when (which) {
            DialogAlertInterface.UI.BUTTON_NEGATIVE -> binding.buttonActionNegativeCircularProgressIndicator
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

    // end region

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
    @Deprecated("Use ProgressAlertDialog.Builder directly")
    abstract class Builder<D : ProgressComponentBase>(protected val context: Context) :
        core.ComponentBase.Builder<ProgressComponentBase>() {

        protected open var icon: IconAlert? = null
        protected open var iconTint: IconTintAlert? = null
        protected open var title: TitleAlert? = null
        protected open var message: MessageAlert<*>? = null
        protected open var detailsLinearProgress: MessageAlert<*>? = null
        protected open var progressType: Alert.Progress = Alert.Progress.CIRCULAR
        protected open var isCancelable: Boolean = true
        protected open var gravity: Int? = null
        protected open var max: Int = 0
        protected open var isIndeterminate: Boolean = false
        protected open var negativeButton: ButtonAlertDialog? = null

        /** 
         * Set the [Drawable] to be used in the title.
         *
         * @param icon Drawable to use as the icon.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setIcon(icon: Drawable): Builder<D> {
            this.icon = IconAlert(icon)
            return this
        }

        /** 
         * Set the [DrawableRes] to be used in the title.
         *
         * @param icon Drawable to use as the icon.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setIcon(@DrawableRes icon: Int): Builder<D> {
            this.icon = IconAlert(icon)
            return this
        }

        /** 
         * Set icon tint.
         *
         * @see [ColorStateList]
         * @param tint the color state list.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setIconTint(tint: ColorStateList): Builder<D> {
            this.iconTint = IconTintAlert(tint)
            return this
        }

        /** 
         * Set icon tint.
         *
         * @see [ColorInt]
         * @param tint the color int. E.g. [Color.BLUE]
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setIconTint(@ColorInt tint: Int): Builder<D> {
            this.iconTint = IconTintAlert().apply { tintColorInt = tint }
            return this
        }

        /** 
         * Set icon tint color, Return a color-int from red, green, blue components.
         *
         * These component values should be [0..255],
         * so if they are out of range, the returned color is undefined.
         *
         * @param red to extract the red component
         * @param green to extract the green component
         * @param blue to extract the blue component
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setIconTint(
            @IntRange(from = 0, to = 255) red: Int,
            @IntRange(from = 0, to = 255) green: Int,
            @IntRange(from = 0, to = 255) blue: Int
        ): Builder<D> {
            this.iconTint = IconTintAlert().apply { tintColorInt = Color.rgb(red, green, blue) }
            return this
        }

        /** 
         * Set icon tint. Return a color resource.
         *
         * @param tintColor the color resource.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setIconTintRes(@ColorRes tintColor: Int): Builder<D> {
            this.iconTint = IconTintAlert(tintColor)
            return this
        }

        /** 
         * Set style progress [Alert.Progress.CIRCULAR], [Alert.Progress.LINEAR]
         *
         * @param style [Alert.Progress]
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setStyleProgress(style: Alert.Progress): Builder<D> {
            this.progressType = style
            return this
        }

        /** 
         * Sets the maximum allowed progress value.
         *
         * @param max the maximum value
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setMax(max: Int): Builder<D> {
            this.max = max
            return this
        }

        /** 
         * Set the title displayed in the dialog.
         *
         * @param title The title to display in the dialog.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setTitle(title: String): Builder<D> {
            return setTitle(title, Alert.TextAlignment.START)
        }

        /** 
         * Set the title displayed in the dialog.
         *
         * @param title The title to display in the dialog.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setTitle(@StringRes title: Int): Builder<D> {
            return setTitle(title, Alert.TextAlignment.START)
        }

        /** 
         * Set the title displayed in the dialog. With text alignment.
         *
         * @see [Alert.TextAlignment]
         * @param title The title to display in the dialog.
         * @param alignment The message alignment.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setTitle(title: String, alignment: Alert.TextAlignment): Builder<D> {
            this.title = TitleAlert(title, alignment)
            return this
        }

        /** 
         * Set the title displayed in the dialog. With text alignment.
         *
         * @see [Alert.TextAlignment]
         * @param title The title to display in the dialog.
         * @param alignment The message alignment.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setTitle(@StringRes title: Int, alignment: Alert.TextAlignment): Builder<D> {
            this.title = TitleAlert(context.getString(title), alignment)
            return this
        }

        /** 
         * Sets the message to display.
         *
         * @param message The message to display in the dialog.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setMessage(message: String): Builder<D> {
            return setMessage(message, Alert.TextAlignment.START)
        }

        /** 
         * Sets the message to display.
         *
         * @param message The message to display in the dialog.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setMessage(@StringRes message: Int): Builder<D> {
            return setMessage(message, Alert.TextAlignment.START)
        }

        /** 
         * Sets the message to display. With text alignment.
         *
         * @see [Alert.TextAlignment]
         * @param message The message to display in the dialog.
         * @param alignment The message alignment.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setMessage(message: String, alignment: Alert.TextAlignment): Builder<D> {
            this.message = MessageAlert.text(message, alignment)
            return this
        }

        /** 
         * Sets the message to display. With text alignment.
         *
         * @see [Alert.TextAlignment]
         * @param message The message to display in the dialog.
         * @param alignment The message alignment.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setMessage(message: Spanned, alignment: Alert.TextAlignment): Builder<D> {
            this.message = MessageAlert.spanned(text = message, alignment = alignment)
            return this
        }

        /** 
         * Sets the details to display.
         *
         * @param details The message to display in the dialog.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setDetailsLinearProgress(details: String): Builder<D> {
            this.detailsLinearProgress = MessageAlert.text(
                text = details,
                alignment = Alert.TextAlignment.END
            )
            return this
        }

        /** 
         * Sets the details to display.
         *
         * @param details The message to display in the dialog.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setDetailsLinearProgress(@StringRes details: Int): Builder<D> {
            this.detailsLinearProgress = MessageAlert.text(
                text = context.getString(details),
                alignment = Alert.TextAlignment.END
            )
            return this
        }

        /** 
         * Sets whether the dialog is cancelable or not.
         *
         * @param isCancelable is [Boolean] value. Default is true.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setCancelable(isCancelable: Boolean): Builder<D> {
            this.isCancelable = isCancelable
            return this
        }

        /** 
         * Set gravity of the dialog
         *
         * @param gravity [Int] value
         * @see [android.view.Gravity]
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setGravity(gravity: Int): Builder<D> {
            this.gravity = gravity
            return this
        }

        /** 
         * Set Indeterminable property of Material Dialog.
         *
         * @param isIndeterminate Sets Indeterminable property of Material Dialog.
         *
         * @return this, for chaining.
         *
         */
        fun setIndeterminable(isIndeterminate: Boolean): Builder<D> {
            this.isIndeterminate = isIndeterminate
            return this
        }

        /** 
         * Set a listener to be invoked when the negative button of the dialog is pressed.
         *
         * - Default button text is [R.string.label_text_cancel].
         *
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNegativeButton(onClickListener: DialogAlertInterface.OnClickListener): Builder<D> {
            return setNegativeButton(
                R.string.label_text_cancel,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }

        /** 
         * Set a listener to be invoked when the negative button of the dialog is pressed.
         *
         * @param text        The text to display in negative button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNegativeButton(
            text: String,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNegativeButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** 
         * Set a listener to be invoked when the negative button of the dialog is pressed.
         *
         * @param icon        The [ButtonIconAlert] to be set as an icon for the button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNegativeButton(
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNegativeButton(R.string.label_text_cancel, icon, onClickListener)
        }

        /** 
         * Set a listener to be invoked when the negative button of the dialog is pressed.
         *
         * @param text        The text to display in negative button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNegativeButton(
            @StringRes text: Int,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNegativeButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)
        }

        /** 
         * Creates an [ProgressAlertDialog] with the arguments supplied to this builder.
         *
         * Calling this method does not display the dialog.
         * If no additional processing is needed, [show] may be called instead to both create and display the dialog.
         *
         * ```kotlin
         *
         * val dialog = ProgressMaterialDialog.Builder(context)
         *     ...
         *     .create()
         * dialog.show()
         *
         * ```
         *
         * @see [show]
         *
         * @return [D] object to allow for chaining of calls to set methods
         *
         */
        abstract fun create(): D

    }

    // end region
}

/** 
 * Extension property for easy night mode detection. 
 */
private fun Context.isNightModeActive(): Boolean {
    return android.util.AttributeSet().isNotSet // Placeholder - usaría actual detección
}