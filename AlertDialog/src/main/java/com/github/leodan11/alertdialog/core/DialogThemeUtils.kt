package com.github.leodan11.alertdialog.core

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.appcompat.R as AppCompatR
import androidx.core.content.ContextCompat
import com.github.leodan11.alertdialog.R

/**
 * Resolves the library dialog accent color.
 *
 * Prefers the official [R.attr.materialDialogPrimaryColor] attribute and
 * falls back to the theme `colorPrimary` value.
 *
 * @receiver Context used to resolve the theme attributes.
 * @return The resolved accent color.
 */
@ColorInt
internal fun Context.dialogPrimaryColor(): Int {
    return resolveDialogThemeColorOrNull(R.attr.materialDialogPrimaryColor)
        ?: resolveDialogThemeColor(AppCompatR.attr.colorPrimary, Color.BLUE)
}

/**
 * Resolves a theme attribute into a color integer.
 *
 * @param attr     Theme attribute to resolve.
 * @param fallback Color used when the attribute cannot be resolved.
 */
@ColorInt
internal fun Context.resolveDialogThemeColor(@AttrRes attr: Int, @ColorInt fallback: Int): Int {
    return resolveDialogThemeColorOrNull(attr) ?: fallback
}

/**
 * Resolves a theme attribute into a color integer, or null when it is not declared.
 */
@ColorInt
internal fun Context.resolveDialogThemeColorOrNull(@AttrRes attr: Int): Int? {
    val value = TypedValue()
    if (!theme.resolveAttribute(attr, value, true)) return null
    return if (value.resourceId != 0) {
        ContextCompat.getColor(this, value.resourceId)
    } else {
        value.data
    }
}
