package com.github.leodan11.alertdialog.core

import android.graphics.Typeface
import android.view.View
import android.widget.TextView

/**
 * Core ComponentBase that inherits from BaseDialog.
 * Provides reusable helpers for dialogs: typeface application and
 * native animations.
 *
 * This class is optional. Existing dialog components in `dist/` keep their
 * own implementations and public API; new components can extend this class
 * to reuse the helpers.
 *
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 *
 * @param T The concrete type that inherits from this class.
 */
abstract class ComponentBase<T : ComponentBase<T>> : BaseDialog<T>() {

    /**
     * Applies a font style to a [TextView].
     *
     * @param view      TextView to style.
     * @param fontStyle Font style to apply.
     */
    override fun applyFontTo(view: TextView, fontStyle: FontStyle?) {
        FontUtils.applyFontTo(view, mContext, fontStyle ?: getDialogFontStyle())
    }

    /**
     * Applies a previously resolved [Typeface] to a [TextView].
     *
     * @param view     TextView to style.
     * @param typeface Typeface to apply. Ignored when null.
     */
    open fun applyTypeface(view: TextView, typeface: Typeface?) {
        if (typeface != null) {
            view.typeface = typeface
        }
    }

    /**
     * Resolves the [Typeface] for the given style using this dialog context.
     */
    open fun resolveTypeface(fontStyle: FontStyle? = null): Typeface {
        return FontUtils.getTypeface(mContext, fontStyle ?: getDialogFontStyle())
    }

    // region Animation helpers

    /** Slides a view in from the bottom. */
    open fun slideInFromBottom(view: View, duration: Long = 200) {
        AnimatorUtils.slideInFromBottom(view, duration)
    }

    /** Slides a view out towards the bottom. */
    open fun slideOutToBottom(view: View, duration: Long = 200) {
        AnimatorUtils.slideOutToBottom(view, duration)
    }

    /** Fades a view in. */
    open fun fadeIn(view: View, duration: Long = 200) {
        AnimatorUtils.fadeIn(view, duration)
    }

    /** Fades a view out. */
    open fun fadeOut(view: View, duration: Long = 200) {
        AnimatorUtils.fadeOut(view, duration)
    }

    /** Scales a view. */
    open fun scale(
        view: View,
        duration: Long = 200,
        fromScale: Float = 0.8f,
        toScale: Float = 1.0f
    ) {
        AnimatorUtils.scale(view, duration, fromScale, toScale)
    }

    /** Shakes a view. */
    open fun shake(view: View, duration: Long = 500) {
        AnimatorUtils.shake(view, duration)
    }

    // endregion
}