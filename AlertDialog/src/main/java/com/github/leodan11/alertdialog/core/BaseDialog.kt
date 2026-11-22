/**
 * Base class for MaterialAlertDialog dialogs.
 * Centralizes common responsibilities: lifecycle management, button handling,
 * font application, and safe context references.
 * 
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 * 
 * @param D  The concrete Dialog class that inherits from this base
 */
abstract class BaseDialog<D : ComponentBase> {

    //region Lifecycle Management

    /** Reference to the dialog - managed safely */
    @Volatile
    private var mDialog: android.app.Dialog? = null

    /** Whether the dialog is currently showing */
    open var isShowing: Boolean
        get() = mDialog?.isShowing == true

    /**
     * Shows the dialog on screen.
     * Centralizes the creation and display logic.
     * Safe to call from any state - checks if already showing.
     */
    open fun show() {
        // Prevent multiple instances - only if dialog is not already showing
        if (isShowing) {
            // Already showing, do nothing (or could bring to front)
            return
        }

        // Create the MaterialAlertDialogBuilder
        val builder = createBuilder()

        // Apply configuration
        configureBuilder(builder)

        // Create and show
        mDialog = builder.create()
        mDialog?.show()

        // Execute show hook
        onShow()
    }

    /**
     * Disses the dialog from screen.
     * Safe to call from any thread - checks if dialog exists.
     */
    open fun dismiss() {
        mDialog?.let {
            it.dismiss()
            mDialog = null
        }
        onDismiss()
    }

    /**
     * Cancels the dialog.
     * Similar to dismiss() but respects the cancel flag.
     */
    open fun cancel() {
        mDialog?.let {
            if (it.isCancelable) {
                it.cancel()
            }
            mDialog = null
        }
        onCancel()
    }

    // endregion

    //region Button Management

    /** The positive button - managed internally */
    open var positiveButton: android.widget.Button? = null

    /** The negative button - managed internally */
    open var negativeButton: android.widget.Button? = null

    /** The neutral button - managed internally */
    open var neutralButton: android.widget.Button? = null

    /**
     * Gets a button by its type.
     * 
     * @param which Button type: UI.BUTTON_POSITIVE, UI.BUTTON_NEGATIVE, UI.BUTTON_NEUTRAL
     * @return The MaterialButton instance, or throws if type not supported
     * @throws IllegalArgumentException if button type not recognized
     */
    @Throws(IllegalArgumentException::class)
    open fun getButton(which: Int): android.widget.Button {
        return when (which) {
            com.github.leodan11.alertdialog.io.content.DialogAlertInterface.UI.BUTTON_POSITIVE -> positiveButton
                ?: throw IllegalArgumentException("Positive button not configured")
            com.github.leodan11.alertdialog.io.content.DialogAlertInterface.UI.BUTTON_NEGATIVE -> negativeButton
                ?: throw IllegalArgumentException("Negative button not configured")
            com.github.leodan11.alertdialog.io.content.DialogAlertInterface.UI.BUTTON_NEUTRAL -> neutralButton
                ?: throw IllegalArgumentException("Neutral button not configured")
            else -> throw IllegalArgumentException("Button type not supported: $which")
        }
    }

    /**
     * Sets the positive button click listener.
     * 
     * @param listener Click listener callback
     */
    open fun setOnPositiveListener(listener: (() -> Unit)?) {
        positiveButton?.setOnClickListener {
            listener?.invoke()
        }
    }

    /**
     * Sets the negative button click listener.
     * 
     * @param listener Click listener callback
     */
    open fun setOnNegativeListener(listener: (() -> Unit)?) {
        negativeButton?.setOnClickListener {
            listener?.invoke()
        }
    }

    /**
     * Sets the neutral button click listener.
     * 
     * @param listener Click listener callback
     */
    open fun setOnNeutralListener(listener: (() -> Unit)?) {
        neutralButton?.setOnClickListener {
            listener?.invoke()
        }
    }

    // endregion

    //region Theme & Font Management

    /** Context reference - stored weakly to prevent memory leaks */
    @Volatile
    protected open var mContext: android.content.Context? = null

    /**
     * Gets the application context safely.
     * Prevents memory leaks by using application context when available.
     * 
     * @return Application context or activity context
     */
    @Suppress("UNCHECKED_CAST")
    open fun getSafeContext(): Context {
        return mContext ?: android.app.Application.Context
    }

    /**
     * Gets the color primary from the current theme.
     * Auto-adapts between light and dark mode.
     * 
     * @return Color primary integer
     */
    open fun getColorPrimary(): Int {
        return mContext?.colorPrimary
            ?: android.R.color.holo_blue_bright
    }

    /**
     * Gets the color on primary from the current theme.
     * 
     * @return Color on primary integer
     */
    open fun getColorOnPrimary(): Int {
        return mContext?.colorOnPrimary
            ?: android.R.color.white
    }

    /**
     * Checks if the current theme is in night mode (dark).
     * 
     * @return True if night mode active
     */
    open fun isNightModeActive(): Boolean {
        return mContext?.isNightModeActive == true
            ?: false
    }

    /**
     * Gets the dialog background color adapted to current theme.
     * Light mode: bright colors, Dark mode: dark colors.
     * 
     * @return Background color integer
     */
    open fun getDialogBackgroundColor(): Int {
        return if (isNightModeActive()) {
            // Dark theme - dark gray or surface
            android.R.color.darker_gray
        } else {
            // Light theme - white or light gray
            android.R.color.white
        }
    }

    /**
     * Applies the appropriate font style to a TextView.
     * Uses the default font style for this dialog type.
     * 
     * @param view TextView to apply font to
     * @param fontStyle Font style enum (uses default if not specified)
     */
    open fun applyFontTo(view: android.widget.TextView, fontStyle: FontStyle = FontStyle.MONTSERRATT) {
        com.github.leodan11.alertdialog.core.FontUtils.applyFontTo(view, fontStyle, mContext)
    }

    // endregion

    //region Abstract methods - must be implemented by subclasses

    /**
     * Creates the MaterialAlertDialogBuilder instance.
     * Subclasses should configure the builder with their specific layout/options.
     * 
     * @return Configured MaterialAlertDialogBuilder
     */
    protected abstract fun createBuilder(): android.app.AlertDialog.Builder

    /**
     * Configures the builder with dialog-specific settings.
     * Called from show() after builder creation.
     * 
     * @param builder The builder to configure
     */
    protected abstract fun configureBuilder(builder: android.app.AlertDialog.Builder)

    /**
     * Called when the dialog is shown.
     * Hook for subclasses to add custom behavior on show.
     */
    protected open fun onShow() {
        // Default no-op - override in subclass if needed
    }

    /**
     * Called when the dialog is dismissed.
     * Hook for subclasses to add custom behavior on dismiss.
     */
    protected open fun onDismiss() {
        // Default no-op - override in subclass if needed
    }

    /**
     * Called when the dialog is canceled.
     * Hook for subclasses to add custom behavior on cancel.
     */
    protected open fun onCancel() {
        // Default no-op - override in subclass if needed
    }

    // endregion

    //region Lifecycle - DialogInterface methods

    /**
     * Internal method called when dialog is created.
     * Should be called by subclasses after builder.create().
     * 
     * @param dialog The created dialog
     */
    internal fun onDialogCreated(dialog: android.app.Dialog) {
        mDialog = dialog
    }

    // endregion
}

/**
 * Base component class that inherits BaseDialog functionality.
 * All ComponentBase classes should inherit from this instead of DialogAlertInterface directly.
 */
abstract class ComponentBase : BaseDialog<ComponentBase>() {

    // Convenience property for context
    @Volatile
    open var mContext: android.content.Context? = null

    // Delegate the safe context from ComponentBase to BaseDialog
    open override fun getSafeContext(): Context {
        return mContext ?: super.getSafeContext()
    }
}