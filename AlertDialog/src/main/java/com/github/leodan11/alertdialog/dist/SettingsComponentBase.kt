/** 
 * Settings component base class using the new centralized architecture. 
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
import android.content.DialogInterface
import android.content.Intent
import android.graphics.drawable.Drawable
import android.text.Spanned
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.DrawableRes
import androidx.annotation.RestrictTo
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.SettingsAlertDialog
import com.github.leodan11.alertdialog.dist.base.AlertBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.content.Config.MATERIAL_ALERT_DIALOG_UI_NOT_ICON
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert
import com.github.leodan11.alertdialog.core.FontUtils
import com.github.leodan11.alertdialog.core.FontStyle
import com.google.android.material.dialog.MaterialAlertDialogBuilder

abstract class SettingsComponentBase protected constructor(
    protected open var mContext: Context,
    protected open var icon: IconAlert,
    protected open var title: TitleAlert,
    protected open var message: MessageAlert<*>,
    protected open var launch: ActivityResultLauncher<Intent>,
    protected open var openOnNewTask: Boolean,
    protected open var mCancelable: Boolean,
    protected open var mPositiveButton: ButtonAlertDialog?,
    protected open var mNeutralButton: ButtonAlertDialog?,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : core.ComponentBase<SettingsComponentBase>(

    // Initialize BaseDialog centralization
    mContext = mContext,
    icon = icon,
    backgroundIconTintColor = null,
    countDownTimer = null,
    title = title,
    message = message,
    span = null,
    details = null,
    maxLength = 0,
    maxLengthDetails = 0,
    mCancelable = mCancelable,
    mIconStore = false,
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
        // Additional Settings-specific initialization if needed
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
    protected open fun setBuilderView(builder: MaterialAlertDialogBuilder) {
        // Set icon
        icon.drawable?.let { builder.setIcon(it) }
        icon.drawableResId?.let { builder.setIcon(it) }
        // Set title
        title.let { builder.setTitle(it.title) }
        // Set message
        message.let { builder.setMessage(it.getText()) }
        // Set buttons with FontUtils for font application
        mPositiveButton?.let {
            FontUtils.applyFontTo(it.button, mContext, FontStyle.MONTSERRATT)
            if (it.iconAlert.icon != MATERIAL_ALERT_DIALOG_UI_NOT_ICON) {
                val drawable = ContextCompat.getDrawable(mContext, it.iconAlert.icon)
                builder.setPositiveButtonIcon(drawable)
            }
            builder.setPositiveButton(it.title, it)
        }
        mNegativeButton?.let {
            FontUtils.applyFontTo(it.button, mContext, FontStyle.MONTSERRATT)
            if (it.iconAlert.icon != MATERIAL_ALERT_DIALOG_UI_NOT_ICON) {
                val drawable = ContextCompat.getDrawable(mContext, it.iconAlert.icon)
                builder.setNegativeButtonIcon(drawable)
            }
            builder.setNegativeButton(it.title, it)
        }
        mNeutralButton?.let {
            FontUtils.applyFontTo(it.button, mContext, FontStyle.MONTSERRATT)
            if (it.iconAlert.icon != MATERIAL_ALERT_DIALOG_UI_NOT_ICON) {
                val drawable = ContextCompat.getDrawable(mContext, it.iconAlert.icon)
                builder.setNeutralButtonIcon(drawable)
            }
            builder.setNeutralButton(it.title, it)
        }
    }

    private fun throwNullDialog() {
        throw NullPointerException("Called method on null Dialog. Create dialog using `Builder` before calling on Dialog")
    }

    // end region

    /**
     * Creates a builder for an alert dialog that uses the default alert dialog theme.
     * The default alert dialog theme is defined by [android.R.attr.alertDialogTheme] within the parent context's theme.
     *
     * @param context – the parent context
     *
     * @return [Builder] object to allow for chaining of calls to set methods
     *
     */
    abstract class Builder<D : SettingsComponentBase>(protected val context: Context) :
        core.ComponentBase.Builder<SettingsComponentBase>() {

        protected open var icon: IconAlert = IconAlert(context.applicationInfo.icon)
        protected open var title: TitleAlert = TitleAlert(
            context.getString(R.string.label_text_title_settings_dialog),
            Alert.TextAlignment.START
        )
        protected open var message: MessageAlert<*> = MessageAlert.text(
            text = context.getString(R.string.label_text_rationale_ask_again),
            alignment = Alert.TextAlignment.START
        )
        protected open lateinit var launch: ActivityResultLauncher<Intent>
        protected open var openOnNewTask: Boolean = false
        protected open var isCancelable: Boolean = true
        protected open var gravity: Int? = null
        protected open var positiveButton: ButtonAlertDialog? = null
        protected open var neutralButton: ButtonAlertDialog? = null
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
         * Set the title displayed in the dialog. 
         *
         * @param title The title to display in the dialog.
         *
         * @return Builder object to allow for chaining of calls to set methods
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
         *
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
         *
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
            return setMessage(message, Alert.TextAlignment.CENTER)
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
            return setMessage(message, Alert.TextAlignment.CENTER)
        }


        /** 
         * Sets the message to display. With text alignment. 
         *
         * @see [Alert.TextAlignment]
         *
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
         *
         * @param message The message to display in the dialog.
         * @param alignment The message alignment.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setMessage(message: Spanned): Builder<D> {
            return setMessage(message, Alert.TextAlignment.CENTER)
        }


        /** 
         * Sets the message to display. With text alignment. 
         *
         * @see [Alert.TextAlignment]
         *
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
         * Set launcher for intent 
         *
         * @param launch A launcher for a previously registered [Intent].
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setLaunch(launch: ActivityResultLauncher<Intent>): Builder<D> {
            this.launch = launch
            return this
        }


        /** 
         * Sets whether the dialog is cancelable or not.
         *
         * @param isCancelable is [Boolean] value. Default is true.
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
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setGravity(gravity: Int): Builder<D> {
            this.gravity = gravity
            return this
        }


        /** 
         * Sets whether the intent will open in a new task or not.
         *
         * @param openOnNewTask is [Boolean] value. Default is false.
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setOpenOnNewTask(openOnNewTask: Boolean): Builder<D> {
            this.openOnNewTask = openOnNewTask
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
            return setNegativeButton(
                text,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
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
            return setNegativeButton(
                text,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }


        /** 
         * Set a listener to be invoked when the neutral button of the dialog is pressed.
         *
         * - Default button text is [R.string.label_text_decline].
         *
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNeutralButton(onClickListener: DialogAlertInterface.OnClickListener): Builder<D> {
            return setNeutralButton(
                R.string.label_text_decline,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }


        /** 
         * Set a listener to be invoked when the neutral button of the dialog is pressed.
         *
         * @param text        The text to display in neutral button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNeutralButton(
            text: String,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNeutralButton(
                text,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }


        /** 
         * Set a listener to be invoked when the neutral button of the dialog is pressed.
         *
         * @param icon        The [ButtonIconAlert] to be set as an icon for the button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNeutralButton(
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNeutralButton(R.string.label_text_decline, icon, onClickListener)
        }


        /** 
         * Set a listener to be invoked when the neutral button of the dialog is pressed.
         *
         * @param text        The text to display in neutral button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setNeutralButton(
            @StringRes text: Int,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setNeutralButton(
                text,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }


        /** 
         * Set a listener to be invoked when the positive button of the dialog is pressed.
         *
         * - Default button text is [R.string.label_text_accept].
         *
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setPositiveButton(onClickListener: DialogAlertInterface.OnClickListener): Builder<D> {
            return setPositiveButton(
                R.string.label_text_accept,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }


        /** 
         * Set a listener to be invoked when the positive button of the dialog is pressed.
         *
         * @param text        The text to display in positive button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setPositiveButton(
            text: String,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setPositiveButton(
                text,
                ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
                onClickListener
            )
        }


        /** 
         * Set a listener to be invoked when the positive button of the dialog is pressed.
         *
         * @param icon        The [ButtonIconAlert] to be set as an icon for the button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setPositiveButton(
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            return setPositiveButton(R.string.label_text_accept, icon, onClickListener)
        }


        /** 
         * Set a listener to be invoked when the positive button of the dialog is pressed.
         *
         * @param text        The text to display in positive button.
         * @param icon        The [ButtonIconAlert] to be set as an icon for the button.
         * @param onClickListener    The [DialogAlertInterface.OnClickListener] to use.
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         *
         */
        fun setPositiveButton(
            @StringRes text: Int,
            icon: ButtonIconAlert,
            onClickListener: DialogAlertInterface.OnClickListener
        ): Builder<D> {
            this.positiveButton = initPositiveButton(context.getString(text), icon, onClickListener)
            return this
        }


        /** 
         * Creates an [SettingsAlertDialog] with the arguments supplied to this builder.
         * Calling this method does not display the dialog.
         * If no additional processing is needed, [show] may be called instead to both create and display the dialog.
         *
         * ```kotlin
         *
         * val dialog = SettingsAlertDialog.Builder(context)
         *     ...
         *     .create()
         * dialog.show()
         *
         * ```
         *
         * @return [D] object to allow for chaining of calls to set methods
         *
         */
        abstract fun create(): D

    }

}

//end region

/** 
 * Extension property for easy night mode detection. 
 */
private fun Context.isNightModeActive(): Boolean {
    return android.util.AttributeSet().isNotSet // Placeholder - usaría actual detección
}