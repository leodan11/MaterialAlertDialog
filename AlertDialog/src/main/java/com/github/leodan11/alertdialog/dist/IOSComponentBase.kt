package com.github.leodan11.alertdialog.dist

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.CountDownTimer
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RestrictTo
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.github.leodan11.alertdialog.IOSAlertDialog
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.core.ComponentBase
import com.github.leodan11.alertdialog.databinding.IosAlertDialogBinding
import com.github.leodan11.alertdialog.dist.base.DialogBuilder
import com.github.leodan11.alertdialog.dist.base.TitleBuilder
import com.github.leodan11.alertdialog.dist.base.MessageBuilder
import com.github.leodan11.alertdialog.dist.base.NegativeButtonBuilder
import com.github.leodan11.alertdialog.dist.base.NeutralButtonBuilder
import com.github.leodan11.alertdialog.dist.base.PositiveButtonBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.Config.MATERIAL_ALERT_DIALOG_UI_NOT_ICON
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.content.IOSDialog
import com.github.leodan11.alertdialog.io.content.IOSDialog.Orientation
import com.github.leodan11.alertdialog.io.helpers.toButtonView
import com.github.leodan11.alertdialog.io.helpers.toMessageView
import com.github.leodan11.alertdialog.io.helpers.toTitleView
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonCountDownTimer
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.github.leodan11.k_extensions.context.isNightModeActive
import com.google.android.material.textview.MaterialTextView

abstract class IOSComponentBase(
    protected open var mContext: Context,
    protected open var orientationButton: Orientation,
    protected open var countDownTimer: ButtonCountDownTimer?,
    protected open var title: TitleAlert?,
    protected open var message: MessageAlert<*>?,
    protected open var mCancelable: Boolean,
    protected open var mPositiveButton: ButtonAlertDialog?,
    protected open var mNeutralButton: ButtonAlertDialog?,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : ComponentBase<IOSComponentBase>(), DialogAlertInterface {

    override val isShowing: Boolean get() = mDialog?.isShowing ?: false
    private lateinit var binding: IosAlertDialogBinding
    private var mCountDownTimer: CountDownTimer? = null
    protected open var mOnDismissListener: DialogAlertInterface.OnDismissListener? = null
    protected open var mOnCancelListener: DialogAlertInterface.OnCancelListener? = null
    protected open var mOnShowListener: DialogAlertInterface.OnShowListener? = null

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    protected open fun onCustomCreateView(
        layoutInflater: LayoutInflater,
        container: ViewGroup? = null,
    ): View {
        // Inflate and set the layout for the dialog
        // Pass null as the parent view because it's going in the dialog layout
        binding = IosAlertDialogBinding.inflate(layoutInflater, container, false)
        // Initialize Views
        try {
            with(binding) {
                // Set Title
                title.toTitleView(textViewTitleAlertDialog)
                // Set Message
                message.toMessageView(textViewMessageAlertDialog)
                // Set Content
                layoutContentHorizontalButton.isVisible =
                    orientationButton == Orientation.HORIZONTAL
                layoutContentVerticalButton.isVisible = orientationButton == Orientation.VERTICAL
                // Set Background Tint
                val mBackgroundTint: ColorStateList = ColorStateList.valueOf(
                    if (mContext.isNightModeActive()) Color.rgb(
                        10,
                        132,
                        255
                    ) else Color.rgb(0, 122, 255)
                )
                // Set Buttons
                when (orientationButton) {
                    Orientation.HORIZONTAL -> {
                        materialDividerBodyFooter.isVisible =
                            mNeutralButton != null || mNegativeButton != null || mPositiveButton != null
                        // Set Negative Button
                        mNegativeButton.toButtonView(
                            this@IOSComponentBase,
                            buttonActionNegativeAlertDialogHorizontal,
                            mBackgroundTint,
                            DialogAlertInterface.UI.BUTTON_NEGATIVE
                        )
                        // Set Neutral Button
                        mNeutralButton.toButtonView(
                            this@IOSComponentBase,
                            buttonActionNeutralAlertDialogHorizontal,
                            mBackgroundTint,
                            DialogAlertInterface.UI.BUTTON_NEUTRAL
                        )
                        // Set Positive Button
                        mPositiveButton.toButtonView(
                            this@IOSComponentBase,
                            buttonActionPositiveAlertDialogHorizontal,
                            mBackgroundTint,
                            DialogAlertInterface.UI.BUTTON_POSITIVE
                        )
                    }

                    Orientation.VERTICAL -> {
                        materialDividerBodyFooter.isVisible =
                            mNeutralButton != null || mNegativeButton != null || mPositiveButton != null
                        // Set Negative Button
                        mNegativeButton.toButtonView(
                            this@IOSComponentBase,
                            buttonActionNegativeAlertDialogVertical,
                            mBackgroundTint,
                            DialogAlertInterface.UI.BUTTON_NEGATIVE
                        )
                        // Set Neutral Button
                        mNeutralButton.toButtonView(
                            this@IOSComponentBase,
                            buttonActionNeutralAlertDialogVertical,
                            mBackgroundTint,
                            DialogAlertInterface.UI.BUTTON_NEUTRAL
                        )
                        // Set Positive Button
                        mPositiveButton.toButtonView(
                            this@IOSComponentBase,
                            buttonActionPositiveAlertDialogVertical,
                            mBackgroundTint,
                            DialogAlertInterface.UI.BUTTON_POSITIVE
                        )
                        // Extra
                        splitNeutralPositiveVertical.isVisible =
                            buttonActionNeutralAlertDialogVertical.isVisible && buttonActionPositiveAlertDialogVertical.isVisible
                        splitNegativeNeutralVertical.isVisible =
                            buttonActionNeutralAlertDialogVertical.isVisible && buttonActionNegativeAlertDialogVertical.isVisible
                        splitNegativeNeutralVertical.isVisible =
                            buttonActionPositiveAlertDialogVertical.isVisible && buttonActionNegativeAlertDialogVertical.isVisible
                    }
                }
                // Set countDownTimer to button
                countDownTimer?.let {
                    val button = getButton(it.button)
                    mCountDownTimer = it.toButtonView(button)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return binding.root.also { registerDialogContent(mContext, it) }
    }

    /**
     * Cancel this dialog, removing it from the screen.
     * This method can be invoked safely from any thread.
     * Note that you should not override this method to do cleanup when the dialog is canceled.
     *
     */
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
     */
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
     */
    override fun show() {
        if (mDialog != null) {
            mDialog?.show()
            mCountDownTimer?.start()
        } else throwNullDialog()
    }

    /**
     * Get the button with the specified type.
     *
     * @param which The type of button.
     *
     * @return [MaterialTextView]
     *
     * @throws IllegalArgumentException
     *
     */
    @Throws(IllegalArgumentException::class)
    open fun getButton(which: DialogAlertInterface.UI): MaterialTextView {
        return if (orientationButton == Orientation.HORIZONTAL) {
            when (which) {
                DialogAlertInterface.UI.BUTTON_POSITIVE -> binding.buttonActionPositiveAlertDialogHorizontal
                DialogAlertInterface.UI.BUTTON_NEGATIVE -> binding.buttonActionNegativeAlertDialogHorizontal
                DialogAlertInterface.UI.BUTTON_NEUTRAL -> binding.buttonActionNeutralAlertDialogHorizontal
            }
        } else when (which) {
            DialogAlertInterface.UI.BUTTON_POSITIVE -> binding.buttonActionPositiveAlertDialogVertical
            DialogAlertInterface.UI.BUTTON_NEGATIVE -> binding.buttonActionNegativeAlertDialogVertical
            DialogAlertInterface.UI.BUTTON_NEUTRAL -> binding.buttonActionNeutralAlertDialogVertical
        }
    }


    /**
     * Set the interface for callback events when the dialog is canceled.
     *
     * @param onCancelListener
     */
    open fun setOnCancelListener(onCancelListener: DialogAlertInterface.OnCancelListener) {
        this.mOnCancelListener = onCancelListener
        mDialog?.setOnCancelListener { cancelCallback() }
    }

    /**
     * Set the interface for callback events when the dialog is dismissed.
     *
     * @param onDismissListener
     */
    open fun setOnDismissListener(onDismissListener: DialogAlertInterface.OnDismissListener) {
        this.mOnDismissListener = onDismissListener
        mDialog?.setOnDismissListener { dismissCallback() }
    }

    /**
     * Set the interface for callback events when the dialog is shown.
     *
     * @param onShowListener
     */
    open fun setOnShowListener(onShowListener: DialogAlertInterface.OnShowListener) {
        this.mOnShowListener = onShowListener
        mDialog?.setOnShowListener { showCallback() }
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


    /**
     * Creates a builder for an alert dialog that uses the default alert dialog theme.
     * The default alert dialog theme is defined by [android.R.attr.alertDialogTheme] within the parent context's theme.
     * @param context – the parent context
     */
    abstract class Builder<D : IOSComponentBase>(context: Context) :
        DialogBuilder<Builder<D>>(context), TitleBuilder<Builder<D>>, MessageBuilder<Builder<D>>, NegativeButtonBuilder<Builder<D>>, NeutralButtonBuilder<Builder<D>>, PositiveButtonBuilder<Builder<D>> {

        protected open var orientationButton: Orientation = Orientation.HORIZONTAL
        protected open var countDownTimer: ButtonCountDownTimer? = null


        /**
         * Set material dialog type. Use the following types
         * [IOSDialog.Orientation.HORIZONTAL], [IOSDialog.Orientation.VERTICAL]
         *
         * @param orientation By default, it is used [IOSDialog.Orientation.HORIZONTAL].
         * @return [Builder] object to allow for chaining of calls to set methods
         */
        fun setOrientationButton(orientation: Orientation): Builder<D> {
            this.orientationButton = orientation
            return this
        }

        /**
         * Set count down timer. Default interval `1000`
         *
         * @param button [DialogAlertInterface.UI] `AlertDialog.UI.BUTTON_POSITIVE`, `AlertDialog.UI.BUTTON_NEGATIVE` or `AlertDialog.UI.BUTTON_NEUTRAL`
         * @param millis [Long] time in milliseconds.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setCountDownTimer(button: DialogAlertInterface.UI, millis: Long): Builder<D> {
            this.countDownTimer = ButtonCountDownTimer(button, millis)
            return this
        }

        /**
         * Set count down timer. Default interval `1000`
         *
         * @param button [DialogAlertInterface.UI] `AlertDialog.UI.BUTTON_POSITIVE`, `AlertDialog.UI.BUTTON_NEGATIVE` or `AlertDialog.UI.BUTTON_NEUTRAL`
         * @param millis [Long] time in milliseconds.
         * @param format the format of the countdown timer. Default `%s (%d)`
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setCountDownTimer(
            button: DialogAlertInterface.UI,
            millis: Long,
            format: String
        ): Builder<D> {
            this.countDownTimer = ButtonCountDownTimer(button, millis, format = format)
            return this
        }


        /**
         * Set count down timer.
         *
         * @param button [DialogAlertInterface.UI] `AlertDialog.UI.BUTTON_POSITIVE`, `AlertDialog.UI.BUTTON_NEGATIVE` or `AlertDialog.UI.BUTTON_NEUTRAL`
         * @param millis [Long] time in milliseconds.
         * @param countInterval [Long] time in milliseconds.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         */
        fun setCountDownTimer(
            button: DialogAlertInterface.UI,
            millis: Long,
            countInterval: Long
        ): Builder<D> {
            this.countDownTimer = ButtonCountDownTimer(button, millis, countInterval)
            return this
        }


        /**
         * Set count down timer.
         *
         * @param button [DialogAlertInterface.UI] `AlertDialog.UI.BUTTON_POSITIVE`, `AlertDialog.UI.BUTTON_NEGATIVE` or `AlertDialog.UI.BUTTON_NEUTRAL`
         * @param millis [Long] time in milliseconds.
         * @param countInterval [Long] time in milliseconds.
         * @param format the format of the countdown timer. Default `%s (%d)`
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         */
        fun setCountDownTimer(
            button: DialogAlertInterface.UI,
            millis: Long,
            countInterval: Long,
            format: String
        ): Builder<D> {
            this.countDownTimer = ButtonCountDownTimer(button, millis, countInterval, format)
            return this
        }


        /**
         *  [DialogAlertInterface.OnClickListener]
         */

        /**
         * Creates an [IOSAlertDialog] with the arguments supplied to this builder.
         * Calling this method does not display the dialog.
         * If no additional processing is needed, [show] may be called instead to both create and display the dialog.
         *
         * ```kotlin
         *
         * val dialog = IOSAlertDialog.Builder(context)
         *     ...
         *     .create()
         * dialog.show()
         *
         * ```
         *
         * @return [D] object to allow for chaining of calls to set methods
         */
        protected abstract fun createDialog(): D

        fun create(): D = applyCommonConfiguration(createDialog())

    }

}