package com.github.leodan11.alertdialog.dist.base

import androidx.annotation.FontRes
import com.github.leodan11.alertdialog.core.ComponentBase
import com.github.leodan11.alertdialog.core.FontStyle

/**
 * Shared v2 builder infrastructure.
 *
 * Concrete builders keep only dialog-specific options. Cross-cutting
 * configuration is stored here and applied exactly once by `create`.
 */
abstract class DialogBuilder<SELF : DialogBuilder<SELF>> : AlertBuilder() {

    protected val configuration = DialogConfiguration()

    @Suppress("UNCHECKED_CAST")
    private fun self(): SELF = this as SELF

    fun setFontStyle(fontStyle: FontStyle): SELF {
        configuration.fontStyle = fontStyle
        configuration.customFontRes = null
        return self()
    }

    fun setCustomFont(@FontRes fontRes: Int): SELF {
        configuration.customFontRes = fontRes
        configuration.fontStyle = FontStyle.CUSTOM_RESOURCE
        return self()
    }

    protected fun <D : ComponentBase<*>> applyCommonConfiguration(dialog: D): D {
        configuration.customFontRes?.let(dialog::setCustomFont)
            ?: configuration.fontStyle?.let(dialog::setFontStyle)
        return dialog
    }
}
