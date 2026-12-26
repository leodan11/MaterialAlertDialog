package com.github.leodan11.alertdialog.dist.base

import android.content.Context
import androidx.annotation.RestrictTo
import androidx.annotation.FontRes
import com.github.leodan11.alertdialog.core.ComponentBase
import com.github.leodan11.alertdialog.core.FontStyle
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert

/**
 * Shared v2 builder infrastructure.
 *
 * Concrete builders keep only dialog-specific options. Cross-cutting
 * configuration is stored here and applied exactly once by `create`.
 */
abstract class DialogBuilder<SELF : DialogBuilder<SELF>>(
    protected val context: Context,
) : BuilderCapabilityOwner<SELF> {

    protected val configuration = DialogConfiguration()

    @Suppress("UNCHECKED_CAST")
    final override fun builderSelf(): SELF = this as SELF

    @get:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    final override val builderContext: Context
        get() = context

    @get:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    final override val builderConfiguration: DialogConfiguration
        get() = configuration

    fun setCancelable(cancelable: Boolean): SELF {
        configuration.cancelable = cancelable
        return builderSelf()
    }

    fun setGravity(gravity: Int): SELF {
        configuration.gravity = gravity
        return builderSelf()
    }

    /**
     * Sets the font used when the dialog is created.
     *
     * A custom font selected with [setCustomFont] takes precedence only until a
     * subsequent call to this method.
     */
    fun setFontStyle(fontStyle: FontStyle): SELF {
        configuration.fontStyle = fontStyle
        configuration.customFontRes = null
        return builderSelf()
    }

    /**
     * Sets a font resource used when the dialog is created.
     *
     * The resource must be declared in the consuming application's `font`
     * resources. Use `ComponentBase.setCustomFont` to replace it after `create`.
     */
    fun setCustomFont(@FontRes fontRes: Int): SELF {
        configuration.customFontRes = fontRes
        configuration.fontStyle = FontStyle.CUSTOM_RESOURCE
        return builderSelf()
    }

    protected fun <D : ComponentBase<*>> applyCommonConfiguration(dialog: D): D {
        configuration.customFontRes?.let(dialog::setCustomFont)
            ?: configuration.fontStyle?.let(dialog::setFontStyle)
        return dialog
    }

    protected fun initNegativeButton(
        title: String,
        icon: ButtonIconAlert,
        voidListener: DialogAlertInterface.OnClickListener
    ): ButtonAlertDialog = ButtonAlertDialog(title, icon, voidListener)

    protected fun initNeutralButton(
        title: String,
        icon: ButtonIconAlert,
        voidListener: DialogAlertInterface.OnClickListener
    ): ButtonAlertDialog = ButtonAlertDialog(title, icon, voidListener)

    protected fun initPositiveButton(
        title: String,
        icon: ButtonIconAlert,
        voidListener: DialogAlertInterface.OnClickListener? = null,
        contentValueListener: DialogAlertInterface.OnClickInputListener? = null,
        verificationCodeListener: DialogAlertInterface.OnClickVerificationCodeListener? = null,
        signInListener: DialogAlertInterface.OnClickSignInListener? = null
    ): ButtonAlertDialog = ButtonAlertDialog(
        title,
        icon,
        voidListener,
        contentValueListener,
        verificationCodeListener,
        signInListener
    )
}
