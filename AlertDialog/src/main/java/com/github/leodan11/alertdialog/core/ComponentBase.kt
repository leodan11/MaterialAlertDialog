/**
 * Core ComponentBase that inherits from BaseDialog.
 * Provides centralized dialog lifecycle, font management, and theme handling.
 * Existing ComponentBase classes in dist/ can extend this or continue working as before.
 * 
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 * 
 * @param T  The concrete type that inherits from this class
 */
package com.github.leodan11.alertdialog.core

import android.app.Dialog
import android.content.Context
import android.graphics.Typeface
import android.widget.Button
import android.widget.TextView
import androidx.annotation.RestrictTo

/**
 * Base class for dialog components that uses BaseDialog centralization.
 * 
 * Subclasses should:
 * 1. Extend this class instead of DialogAlertInterface directly
 * 2. Implement onCreateViewDialogContent() for their specific layout
 * 3. Use applyFontTo() for font management
 * 4. Use the lifecycle methods shown()/dismiss()/cancel() from BaseDialog
 * 
 * @param T  Concrete type parameter for type-safe references
 */
@RestrictTo(RestrictTo.Scope.LIBRARY)
abstract class ComponentBase<T : ComponentBase> : BaseDialog<T>() {

    // Convenience property for context - can be overridden by subclasses
    @Volatile
    open var mContext: android.content.Context? = null

    /**
     * Gets the safe context, delegating to the BaseDialog implementation.
     * Subclasses can override if they need custom context handling.
     * 
     * @return Application context
     */
    @Suppress("UNCHECKED_CAST")
    open override fun getSafeContext(): Context {
        return mContext ?: super.getSafeContext()
    }

    /**
     * Applies font to a TextView using the default font style for this dialog type.
     * 
     * @param view TextView to apply font to
     * @param fontStyle Font style (defaults to MONTSERRATT for Material dialogs)
     */
    open fun applyFontTo(view: TextView, fontStyle: android.graphics.Typeface? = null) {
        if (view.typeface != fontStyle) {
            // Use default Montserrat if no font specified
            val typeface = if (fontStyle == null) {
                com.github.leodan11.alertdialog.core.FontUtils.getTypeface(
                    mContext ?: android.content.ContextThemeWrapper(mContext, android.R.style.Theme_Material),
                    com.github.leodan11.alertdialog.core.FontStyle.MONTSERRATT
                )
            } else {
                fontStyle
            }
            view.typeface = typeface
        }
    }

    /**
     * Gets the color primary adapted to current theme (light/dark).
     * 
     * @return Color primary integer
     */
    open fun getAdaptedPrimaryColor(): Int {
        return if (isNightModeActive()) {
            // Dark mode adaptation
            mContext?.colorError
                ?: android.R.color.holo_red_dark
        } else {
            // Light mode
            mContext?.colorPrimary
                ?: android.R.color.holo_blue_bright
        }
    }

    /**
     * Checks if the dialog should show animations based on theme.
     * 
     * @return True if animations should be applied
     */
    open fun shouldUseAnimations(): Boolean {
        // In v2.0.0, animations are used by default but can be disabled
        return true
    }

    /**
     * Gets a recommended animation duration based on theme.
     * 
     * @param defaultDuration Default duration in milliseconds
     * @return Recommended duration
     */
    open fun getRecommendedAnimationDuration(defaultDuration: Long = 200L): Long {
        return if (isNightModeActive()) {
            // Slightly slower animations for dark mode for readability
            defaultDuration + 50
        } else {
            defaultDuration
        }
    }
}

/**
 * Mixin-style extension for BaseDialog lifecycle management.
 * Can be used by classes that already have their own base class hierarchy.
 * 
 * Provides the core lifecycle methods without requiring a complete inheritance change.
 */
trait BaseDialogLifecycle {

    /** Whether the dialog is currently showing */
    @Volatile
    var isShowing: Boolean = false

    /** Reference to the dialog */
    @Volatile
    var mDialog: Dialog? = null

    /**
     * Show the dialog - centralized logic.
     * Safe to call multiple times - won't create multiple instances.
     */
    fun show() {
        if (isShowing) return // Prevent multiple instances

        // Create and show dialog - to be implemented by subclass
        // this.createAndShowDialog()
        isShowing = true
    }

    /**
     * Dismiss the dialog - safe to call from any state.
     */
    fun dismiss() {
        mDialog?.dismiss()
        mDialog = null
        isShowing = false
    }

    /**
     * Cancel the dialog - respects the cancelable flag.
     */
    fun cancel() {
        mDialog?.let { dialog ->
            if (dialog.isCancelable) {
                dialog.cancel()
            }
        }
        isShowing = false
    }

    /**
     * Called when dialog is shown - hook for subclasses.
     */
    open fun onShow() {
        // Subclasses can override
    }

    /**
     * Called when dialog is dismissed - hook for subclasses.
     */
    open fun onDismiss() {
        // Subclasses can override
    }

    /**
     * Called when dialog is canceled - hook for subclasses.
     */
    open fun onCancel() {
        // Subclasses can override
    }
}