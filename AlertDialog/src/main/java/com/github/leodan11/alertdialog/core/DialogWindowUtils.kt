package com.github.leodan11.alertdialog.core

import android.app.Dialog
import android.graphics.Rect
import android.view.WindowManager
import androidx.annotation.DimenRes
import androidx.annotation.RestrictTo
import com.github.leodan11.alertdialog.R

/**
 * Constrains a dialog window to a responsive width.
 *
 * The available width is the screen width minus the configured horizontal
 * margin, capped at [maxWidthRes] so dialogs do not stretch across tablets.
 *
 * @receiver Dialog to configure.
 * @param maxWidthRes Maximum dialog width.
 * @param horizontalMarginRes Margin kept free on each side of the dialog.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY)
internal fun Dialog.applyDialogResponsiveWidth(
    @DimenRes maxWidthRes: Int = R.dimen.dialog_max_width,
    @DimenRes horizontalMarginRes: Int = R.dimen.dialog_padding_horizontal,
) {
    val maxWidth = context.resources.getDimensionPixelSize(maxWidthRes)
    val margin = context.resources.getDimensionPixelSize(horizontalMarginRes)
    val screenWidth = context.resources.displayMetrics.widthPixels
    // Material already insets the surface. Do not charge that margin twice on
    // narrow windows, where it can force otherwise short actions onto two rows.
    val insets = Rect()
    window?.decorView?.background?.getPadding(insets)
    val minSurfaceWidth = context.resources.getDimensionPixelSize(R.dimen.dialog_min_surface_width)
    val availableWidth = maxOf(
        screenWidth - margin * 2,
        minOf(screenWidth, minSurfaceWidth + insets.left + insets.right)
    )
    if (availableWidth <= 0) return
    window?.setLayout(
        minOf(availableWidth, maxWidth),
        WindowManager.LayoutParams.WRAP_CONTENT
    )
}

/**
 * Keeps text fields visible while the software keyboard is open by letting
 * the dialog window shrink and its scrollable content move the focus into view.
 */
@Suppress("DEPRECATION")
@RestrictTo(RestrictTo.Scope.LIBRARY)
internal fun Dialog.applyKeyboardResize() {
    window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
}
