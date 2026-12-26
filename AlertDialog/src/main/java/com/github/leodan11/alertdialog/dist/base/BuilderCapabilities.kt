package com.github.leodan11.alertdialog.dist.base

import android.content.Context
import android.graphics.drawable.Drawable
import android.text.Spanned
import androidx.annotation.DrawableRes
import androidx.annotation.RestrictTo
import androidx.annotation.StringRes
import com.github.leodan11.alertdialog.R
import com.github.leodan11.alertdialog.io.content.Alert
import com.github.leodan11.alertdialog.io.content.Config.MATERIAL_ALERT_DIALOG_UI_NOT_ICON
import com.github.leodan11.alertdialog.io.content.DialogAlertInterface
import com.github.leodan11.alertdialog.io.models.ButtonAlertDialog
import com.github.leodan11.alertdialog.io.models.ButtonIconAlert
import com.github.leodan11.alertdialog.io.models.IconAlert
import com.github.leodan11.alertdialog.io.models.MessageAlert
import com.github.leodan11.alertdialog.io.models.TitleAlert

/**
 * Internal state access shared by the fluent builder capabilities.
 *
 * Concrete dialogs opt into only the capabilities their UI supports.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
interface BuilderCapabilityOwner<SELF> {
    val builderContext: Context
    val builderConfiguration: DialogConfiguration
    fun builderSelf(): SELF
}

/** Adds icon configuration to dialogs that render a header icon. */
interface IconBuilder<SELF> : BuilderCapabilityOwner<SELF> {
    fun setIcon(icon: Drawable): SELF {
        builderConfiguration.icon = IconAlert(icon)
        return builderSelf()
    }

    fun setIcon(@DrawableRes icon: Int): SELF {
        builderConfiguration.icon = IconAlert(icon)
        return builderSelf()
    }
}

/** Adds title configuration with an overridable default alignment. */
interface TitleBuilder<SELF> : BuilderCapabilityOwner<SELF> {
    val defaultTitleAlignment: Alert.TextAlignment
        get() = Alert.TextAlignment.START

    fun setTitle(title: String): SELF = setTitle(title, defaultTitleAlignment)

    fun setTitle(@StringRes title: Int): SELF = setTitle(title, defaultTitleAlignment)

    fun setTitle(title: String, alignment: Alert.TextAlignment): SELF {
        builderConfiguration.title = TitleAlert(title, alignment)
        return builderSelf()
    }

    fun setTitle(@StringRes title: Int, alignment: Alert.TextAlignment): SELF {
        builderConfiguration.title = TitleAlert(builderContext.getString(title), alignment)
        return builderSelf()
    }
}

/** Adds plain and spanned message configuration with an overridable default alignment. */
interface MessageBuilder<SELF> : BuilderCapabilityOwner<SELF> {
    val defaultMessageAlignment: Alert.TextAlignment
        get() = Alert.TextAlignment.CENTER

    fun setMessage(message: String): SELF = setMessage(message, defaultMessageAlignment)

    fun setMessage(@StringRes message: Int): SELF = setMessage(message, defaultMessageAlignment)

    fun setMessage(message: String, alignment: Alert.TextAlignment): SELF {
        builderConfiguration.message = MessageAlert.text(message, alignment)
        return builderSelf()
    }

    fun setMessage(@StringRes message: Int, alignment: Alert.TextAlignment): SELF {
        builderConfiguration.message = MessageAlert.text(builderContext.getString(message), alignment)
        return builderSelf()
    }

    fun setMessage(message: Spanned): SELF = setMessage(message, defaultMessageAlignment)

    fun setMessage(message: Spanned, alignment: Alert.TextAlignment): SELF {
        builderConfiguration.message = MessageAlert.spanned(message, alignment)
        return builderSelf()
    }
}

/** Adds standard negative-action button overloads. */
interface NegativeButtonBuilder<SELF> : BuilderCapabilityOwner<SELF> {
    fun setNegativeButton(onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNegativeButton(
            R.string.label_text_cancel,
            ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
            onClickListener,
        )

    fun setNegativeButton(text: String, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNegativeButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)

    fun setNegativeButton(icon: ButtonIconAlert, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNegativeButton(R.string.label_text_cancel, icon, onClickListener)

    fun setNegativeButton(@StringRes text: Int, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNegativeButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)

    fun setNegativeButton(
        text: String,
        icon: ButtonIconAlert,
        onClickListener: DialogAlertInterface.OnClickListener,
    ): SELF {
        builderConfiguration.negativeButton = ButtonAlertDialog(text, icon, onClickListener)
        return builderSelf()
    }

    fun setNegativeButton(
        @StringRes text: Int,
        icon: ButtonIconAlert,
        onClickListener: DialogAlertInterface.OnClickListener,
    ): SELF = setNegativeButton(builderContext.getString(text), icon, onClickListener)
}

/** Adds standard neutral-action button overloads. */
interface NeutralButtonBuilder<SELF> : BuilderCapabilityOwner<SELF> {
    fun setNeutralButton(onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNeutralButton(
            R.string.label_text_decline,
            ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
            onClickListener,
        )

    fun setNeutralButton(text: String, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNeutralButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)

    fun setNeutralButton(icon: ButtonIconAlert, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNeutralButton(R.string.label_text_decline, icon, onClickListener)

    fun setNeutralButton(@StringRes text: Int, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setNeutralButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)

    fun setNeutralButton(
        text: String,
        icon: ButtonIconAlert,
        onClickListener: DialogAlertInterface.OnClickListener,
    ): SELF {
        builderConfiguration.neutralButton = ButtonAlertDialog(text, icon, onClickListener)
        return builderSelf()
    }

    fun setNeutralButton(
        @StringRes text: Int,
        icon: ButtonIconAlert,
        onClickListener: DialogAlertInterface.OnClickListener,
    ): SELF = setNeutralButton(builderContext.getString(text), icon, onClickListener)
}

/** Adds standard positive-action button overloads. */
interface PositiveButtonBuilder<SELF> : BuilderCapabilityOwner<SELF> {
    fun setPositiveButton(onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setPositiveButton(
            R.string.label_text_accept,
            ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON),
            onClickListener,
        )

    fun setPositiveButton(text: String, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setPositiveButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)

    fun setPositiveButton(icon: ButtonIconAlert, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setPositiveButton(R.string.label_text_accept, icon, onClickListener)

    fun setPositiveButton(@StringRes text: Int, onClickListener: DialogAlertInterface.OnClickListener): SELF =
        setPositiveButton(text, ButtonIconAlert(MATERIAL_ALERT_DIALOG_UI_NOT_ICON), onClickListener)

    fun setPositiveButton(
        text: String,
        icon: ButtonIconAlert,
        onClickListener: DialogAlertInterface.OnClickListener,
    ): SELF {
        builderConfiguration.positiveButton = ButtonAlertDialog(text, icon, onClickListener)
        return builderSelf()
    }

    fun setPositiveButton(
        @StringRes text: Int,
        icon: ButtonIconAlert,
        onClickListener: DialogAlertInterface.OnClickListener,
    ): SELF = setPositiveButton(builderContext.getString(text), icon, onClickListener)
}
