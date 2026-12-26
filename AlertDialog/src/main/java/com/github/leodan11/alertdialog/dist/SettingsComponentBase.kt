package com.github.leodan11.alertdialog.dist

import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.Spanned
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.DrawableRes
import androidx.annotation.RestrictTo
import androidx.annotation.StringRes
import androidx.core.graphics.ColorUtils
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.SettingsAlertDialog
import com.github.leodan11.alertdialog.core.ComponentBase
import com.github.leodan11.alertdialog.databinding.MSettingsDialogBinding
import com.github.leodan11.alertdialog.dist.base.DialogBuilder
import com.github.leodan11.alertdialog.dist.base.IconBuilder
import com.github.leodan11.alertdialog.dist.base.TitleBuilder
import com.github.leodan11.alertdialog.dist.base.MessageBuilder
import com.github.leodan11.alertdialog.dist.base.NegativeButtonBuilder
import com.github.leodan11.alertdialog.dist.base.NeutralButtonBuilder
import com.github.leodan11.alertdialog.dist.base.PositiveButtonBuilder
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.content.Config.MATERIAL_ALERT_DIALOG_UI_NOT_ICON
import com.github.leodan11.alertdialog.io.helpers.toButtonView
import com.github.leodan11.alertdialog.io.helpers.toImageView
import com.github.leodan11.alertdialog.io.helpers.toMessageView
import com.github.leodan11.alertdialog.io.helpers.toTitleView
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert

abstract class SettingsComponentBase(
    context: Context,
    protected open var icon: IconAlert,
    protected open var title: TitleAlert,
    protected open var message: MessageAlert<*>,
    protected open var launch: ActivityResultLauncher<Intent>,
    protected open var openOnNewTask: Boolean,
    protected open var mCancelable: Boolean,
    protected open var mPositiveButton: ButtonAlertDialog?,
    protected open var mNeutralButton: ButtonAlertDialog?,
    protected open var mNegativeButton: ButtonAlertDialog?,
) : ComponentBase<SettingsComponentBase>(), DialogAlertInterface, DialogInterface.OnClickListener {

    private lateinit var binding: MSettingsDialogBinding

    init {
        dialogContext = context
    }

    /**
     * Inflates the custom settings layout and applies the library theme
     * colors, fonts and button configuration.
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY)
    protected open fun onCreateViewDialogContent(
        layoutInflater: LayoutInflater,
        container: ViewGroup? = null
    ): View {
        binding = MSettingsDialogBinding.inflate(layoutInflater, container, false)
        val context = requireNotNull(dialogContext) { "Context is not available" }
        val primaryColor = getColorPrimary()
        val primaryTint = ColorStateList.valueOf(primaryColor)

        with(binding) {
            // Icon badge
            cardIconSettingsDialog.setCardBackgroundColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(primaryColor, ICON_BADGE_ALPHA)))
            icon.toImageView(imageViewIconSettingsDialog)
            // Tint vector/resource icons; full-color drawables keep their own colors
            if (icon.drawable == null) {
                imageViewIconSettingsDialog.imageTintList = primaryTint
            }

            // Title and message
            title.toTitleView(textViewTitleSettingsDialog)
            message.toMessageView(textViewMessageSettingsDialog)

            // Triple font system
            applyFontTo(textViewTitleSettingsDialog)
            textViewTitleSettingsDialog.setTypeface(
                textViewTitleSettingsDialog.typeface,
                Typeface.BOLD
            )
            applyFontTo(textViewMessageSettingsDialog)

            // Actions
            settingsActions.buttonActionPositiveAlertDialog.apply {
                mPositiveButton.toButtonView(context, this, primaryTint)
                applyFontTo(this)
                setOnClickListener {
                    mPositiveButton?.onClickListener?.onClick(
                        this@SettingsComponentBase,
                        DialogAlertInterface.UI.BUTTON_POSITIVE
                    )
                    // Keep the original settings-intent behavior
                    onClick(null, DialogInterface.BUTTON_POSITIVE)
                }
            }
            settingsActions.buttonActionNegativeAlertDialog.apply {
                mNegativeButton.toButtonView(context, this, primaryTint)
                applyFontTo(this)
                setOnClickListener {
                    val listener = mNegativeButton?.onClickListener
                    if (listener != null) {
                        listener.onClick(
                            this@SettingsComponentBase,
                            DialogAlertInterface.UI.BUTTON_NEGATIVE
                        )
                    } else {
                        onClick(null, DialogInterface.BUTTON_NEGATIVE)
                    }
                }
            }
            settingsActions.buttonActionNeutralAlertDialog.apply {
                mNeutralButton.toButtonView(context, this, primaryTint)
                applyFontTo(this)
                setOnClickListener {
                    val listener = mNeutralButton?.onClickListener
                    if (listener != null) {
                        listener.onClick(
                            this@SettingsComponentBase,
                            DialogAlertInterface.UI.BUTTON_NEUTRAL
                        )
                    } else {
                        onClick(null, DialogInterface.BUTTON_NEUTRAL)
                    }
                }
            }
        }

        return binding.root.also { registerDialogContent(context, it) }
    }

    /**
     * Plays the entrance animation once the dialog is visible.
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY)
    protected open fun playShowAnimation() {
        if (!::binding.isInitialized) return
        fadeIn(binding.root)
        slideInFromBottom(binding.settingsActions.root)
    }

    /**
     * Creates a builder for an alert dialog that uses the default alert dialog theme.
     * The default alert dialog theme is defined by [android.R.attr.alertDialogTheme] within the parent context's theme.
     *
     * @param context – the parent context
     *
     * @return [Builder] object to allow for chaining of calls to set methods
     *
     */
    abstract class Builder<D : SettingsComponentBase>(context: Context) :
        DialogBuilder<Builder<D>>(context), IconBuilder<Builder<D>>, TitleBuilder<Builder<D>>, MessageBuilder<Builder<D>>, NegativeButtonBuilder<Builder<D>>, NeutralButtonBuilder<Builder<D>>, PositiveButtonBuilder<Builder<D>> {

        protected open lateinit var launch: ActivityResultLauncher<Intent>
        protected open var openOnNewTask: Boolean = false

        init {
            configuration.icon = IconAlert(R.drawable.ic_baseline_shield_key)
            configuration.title = TitleAlert(
                context.getString(R.string.label_text_title_settings_dialog),
                Alert.TextAlignment.CENTER
            )
            configuration.message = MessageAlert.text(
                text = context.getString(R.string.label_text_rationale_ask_again),
                alignment = Alert.TextAlignment.START
            )
        }


        /**
         * Set launcher for intent
         *
         * @param launch A launcher for a previously registered [Intent].
         *
         * @return [Builder] object to allow for chaining of calls to set methods
         */
        fun setLaunch(launch: ActivityResultLauncher<Intent>): Builder<D> {
            this.launch = launch
            return this
        }






        /**
         * Sets whether the intent will open in a new task or not.
         *
         * @param openOnNewTask is [Boolean] value. Default is false.
         * @return [Builder] object to allow for chaining of calls to set methods
         */
        fun setOpenOnNewTask(openOnNewTask: Boolean): Builder<D> {
            this.openOnNewTask = openOnNewTask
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
         */
        protected abstract fun createDialog(): D

        fun create(): D = applyCommonConfiguration(createDialog())

    }

    companion object {
        /**
         * Alpha applied to the primary color used as the icon badge background.
         */
        private const val ICON_BADGE_ALPHA = 0x1F
    }

}
