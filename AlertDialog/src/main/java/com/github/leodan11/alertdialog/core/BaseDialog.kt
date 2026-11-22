package com.github.leodan11.alertdialog.core

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.WindowManager
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.annotation.DimenRes
import androidx.appcompat.R as AppCompatR
import androidx.core.content.ContextCompat
import com.github.leodan11.alertdialog.R
import com.google.android.material.R as MaterialR

/**
 * Base class for MaterialAlertDialog dialogs.
 *
 * Centralizes common responsibilities: lifecycle helpers, safe context access,
 * theme-aware colors and font application.
 *
 * This class is optional: existing dialog components can keep their own
 * implementations while new code may extend this class to reuse the helpers.
 *
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 *
 * @param T The concrete dialog type that inherits from this class.
 */
abstract class BaseDialog<T : BaseDialog<T>> {

    // region Lifecycle

    /** Context reference. Subclasses may override to expose their own context. */
    @Volatile
    protected open var mContext: Context? = null

    /** Dialog reference. Subclasses may override to expose their own dialog. */
    @Volatile
    protected open var mDialog: Dialog? = null

    /** Whether the dialog is currently showing. */
    open val isShowing: Boolean
        get() = mDialog?.isShowing == true

    /**
     * Shows the dialog if it has been created and is not already showing.
     */
    open fun show() {
        val dialog = mDialog ?: throwNullDialog()
        if (!dialog.isShowing) dialog.show()
    }

    /**
     * Dismisses the dialog if it exists.
     */
    open fun dismiss() {
        mDialog?.dismiss()
    }

    /**
     * Cancels the dialog if it exists.
     */
    open fun cancel() {
        mDialog?.cancel()
    }

    /**
     * Constrains the dialog window to a responsive width.
     *
     * The window uses the available screen width minus the configured horizontal
     * margin, capped at [maxWidthRes] so dialogs do not stretch across tablets.
     *
     * @param dialog            Dialog to configure. Defaults to the current dialog.
     * @param maxWidthRes       Maximum dialog width.
     * @param horizontalMarginRes Margin kept free on each side of the dialog.
     */
    protected open fun applyResponsiveMaxWidth(
        dialog: Dialog? = mDialog,
        @DimenRes maxWidthRes: Int = R.dimen.dialog_max_width,
        @DimenRes horizontalMarginRes: Int = R.dimen.dialog_padding_horizontal,
    ) {
        val target = dialog ?: return
        val context = target.context
        val maxWidth = context.resources.getDimensionPixelSize(maxWidthRes)
        val margin = context.resources.getDimensionPixelSize(horizontalMarginRes)
        val availableWidth = context.resources.displayMetrics.widthPixels - margin * 2
        if (availableWidth <= 0) return
        target.window?.setLayout(
            minOf(availableWidth, maxWidth),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    // endregion

    // region Theme helpers

    /**
     * Returns the context used by this dialog, if any.
     */
    open fun getSafeContext(): Context? = mContext

    /**
     * Checks whether the current configuration is in night (dark) mode.
     */
    open fun isNightModeActive(): Boolean {
        return FontUtils.isNightModeActive(mContext)
    }

    /**
     * Resolves the theme `colorError` value.
     */
    open fun getColorError(): Int {
        return resolveThemeColor(AppCompatR.attr.colorError, Color.RED)
    }

    /**
     * Resolves the primary color, preferring `materialDialogPrimaryColor`
     * and falling back to the theme `colorPrimary` value.
     */
    open fun getColorPrimary(): Int {
        return resolveThemeColorOrNull(R.attr.materialDialogPrimaryColor)
            ?: resolveThemeColor(AppCompatR.attr.colorPrimary, Color.BLUE)
    }

    /**
     * Resolves the theme `colorOnPrimary` value.
     */
    open fun getColorOnPrimary(): Int {
        return resolveThemeColor(MaterialR.attr.colorOnPrimary, Color.CYAN)
    }

    /**
     * Resolves the dialog background color, preferring `materialDialogBackgroundColor`
     * and falling back to `colorSurface` adapted to the current light/dark mode.
     */
    open fun getDialogBackgroundColor(): Int {
        val fallback = if (isNightModeActive()) Color.rgb(32, 32, 32) else Color.WHITE
        return resolveThemeColorOrNull(R.attr.materialDialogBackgroundColor)
            ?: resolveThemeColor(MaterialR.attr.colorSurface, fallback)
    }

    /**
     * Resolves the default font style declared by `materialDialogFontStyle`.
     *
     * @return The configured font style, or [FontStyle.MONTSERRATT] when the
     *         attribute is not declared.
     */
    open fun getDialogFontStyle(): FontStyle {
        val context = mContext ?: return FontStyle.MONTSERRATT
        val value = TypedValue()
        if (!context.theme.resolveAttribute(R.attr.materialDialogFontStyle, value, true)) {
            return FontStyle.MONTSERRATT
        }
        return when (value.data) {
            0 -> FontStyle.SYSTEM
            1 -> FontStyle.MONTSERRATT
            2 -> FontStyle.HELVETICA
            3 -> FontStyle.ROBOTO
            4 -> FontStyle.SECULAR_ONE
            5 -> FontStyle.CUSTOM_RESOURCE
            else -> FontStyle.MONTSERRATT
        }
    }

    /**
     * Resolves a theme attribute into a color integer.
     *
     * @param attr     Theme attribute to resolve.
     * @param fallback Color used when the attribute cannot be resolved.
     */
    protected open fun resolveThemeColor(@AttrRes attr: Int, fallback: Int): Int {
        return resolveThemeColorOrNull(attr) ?: fallback
    }

    /**
     * Resolves a theme attribute into a color integer, or null when it is not declared.
     */
    protected open fun resolveThemeColorOrNull(@AttrRes attr: Int): Int? {
        val context = mContext ?: return null
        val value = TypedValue()
        if (!context.theme.resolveAttribute(attr, value, true)) return null
        return if (value.resourceId != 0) {
            ContextCompat.getColor(context, value.resourceId)
        } else {
            value.data
        }
    }

    // endregion

    // region Font helpers

    /**
     * Applies a font style to a [TextView].
     *
     * @param view      TextView to style.
     * @param fontStyle Font style to apply.
     */
    open fun applyFontTo(view: TextView, fontStyle: FontStyle? = null) {
        FontUtils.applyFontTo(view, mContext, fontStyle ?: getDialogFontStyle())
    }

    // endregion

    // region Internal

    /**
     * Throws the standard exception used when lifecycle methods are called
     * before the dialog has been created.
     */
    protected fun throwNullDialog(): Nothing {
        throw NullPointerException(
            "Called method on null Dialog. Create dialog using `Builder` before calling it"
        )
    }

    // endregion
}