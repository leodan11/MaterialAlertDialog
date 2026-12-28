package com.github.leodan11.alertdialog.core

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.FontRes
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Core ComponentBase that inherits from BaseDialog.
 * Provides reusable helpers for dialogs: lifecycle, typeface application,
 * runtime font overrides and native animations.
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

    private var fontStyleOverride: FontStyle? = null

    @FontRes
    private var customFontOverride: Int? = null

    private var contentView: View? = null

    /**
     * Registers the dialog context and its active content view.
     *
     * Components should call this after inflating their ViewBinding so shared
     * services can apply theme and font changes without recreating the dialog.
     */
    protected fun registerDialogContent(context: Context, view: View) {
        dialogContext = context
        contentView = view
        applyActiveFontOverride()

        // Observe only visible windows: a dismissed dialog may be shown again.
        val owner = context as? LifecycleOwner ?: return
        view.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener,
            DefaultLifecycleObserver {
            override fun onViewAttachedToWindow(v: View) {
                owner.lifecycle.addObserver(this)
            }

            override fun onViewDetachedFromWindow(v: View) {
                owner.lifecycle.removeObserver(this)
            }

            override fun onDestroy(owner: LifecycleOwner) {
                if (isShowing) dismiss()
            }
        })
    }

    /**
     * Changes the dialog font immediately, including when it is already visible.
     */
    open fun setFontStyle(fontStyle: FontStyle) {
        fontStyleOverride = fontStyle
        if (fontStyle != FontStyle.CUSTOM_RESOURCE) {
            customFontOverride = null
        }
        applyActiveFontOverride()
    }

    /**
     * Changes the dialog font to an application font resource immediately.
     * Invalid resources safely fall back to the font defined by the dialog theme.
     */
    open fun setCustomFont(@FontRes fontRes: Int) {
        if (FontUtils.isFontResource(dialogContext, fontRes)) {
            fontStyleOverride = FontStyle.CUSTOM_RESOURCE
            customFontOverride = fontRes
        } else {
            fontStyleOverride = null
            customFontOverride = null
        }
        applyActiveFontOverride()
    }

    /**
     * Clears a runtime font override and restores the font defined by the theme.
     */
    open fun clearFontStyleOverride() {
        fontStyleOverride = null
        customFontOverride = null
        applyActiveFontOverride()
    }

    /**
     * Applies a font style to a [TextView].
     *
     * @param view      TextView to style.
     * @param fontStyle Font style to apply.
     */
    override fun applyFontTo(view: TextView, fontStyle: FontStyle?) {
        val textStyle = view.typeface?.style ?: Typeface.NORMAL
        view.typeface = Typeface.create(
            FontUtils.getTypeface(
                dialogContext,
                fontStyle ?: fontStyleOverride ?: getDialogFontStyle(),
                customFontOverride
            ),
            textStyle
        )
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
        return FontUtils.getTypeface(
            dialogContext,
            fontStyle ?: fontStyleOverride ?: getDialogFontStyle(),
            customFontOverride
        )
    }

    private fun applyActiveFontOverride() {
        contentView?.let(::applyFontRecursively)
    }

    private fun applyFontRecursively(view: View) {
        if (view is TextView) {
            applyFontTo(view)
        }
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                applyFontRecursively(view.getChildAt(index))
            }
        }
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