package com.github.leodan11.alertdialog.core

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import android.util.TypedValue
import android.widget.TextView
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import com.github.leodan11.alertdialog.R

/**
 * Available font styles for dialogs.
 *
 * Triple system:
 * - SYSTEM: Android default font
 * - MONTSERRATT: Library default (bundled)
 * - HELVETICA: iOS style (bundled)
 * - ROBOTO: Material Design 2 (system)
 * - SECULAR_ONE: Material Design 3 alternative (falls back to system if not bundled)
 * - CUSTOM_RESOURCE: A custom font resource supplied by the caller
 */
enum class FontStyle {
    SYSTEM,
    MONTSERRATT,
    HELVETICA,
    ROBOTO,
    SECULAR_ONE,
    CUSTOM_RESOURCE
}

/**
 * Provides Typeface instances for the different [FontStyle] values.
 *
 * Uses only Android SDK / AndroidX resources - no third-party dependencies.
 * All fonts are either bundled in the library or provided by the Android system.
 *
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 */
object FontUtils {

    /**
     * Resolves a [Typeface] for the given [fontStyle].
     *
     * @param context       Context used to resolve resources. May be null (falls back to default).
     * @param fontStyle     Desired font style.
     * @param customFontRes Optional font resource used when [FontStyle.CUSTOM_RESOURCE] is selected.
     * @return A non-null [Typeface].
     */
    fun getTypeface(
        context: Context?,
        fontStyle: FontStyle,
        @FontRes customFontRes: Int? = null
    ): Typeface {
        if (context == null) return Typeface.DEFAULT

        return when (fontStyle) {
            FontStyle.SYSTEM -> Typeface.DEFAULT
            FontStyle.MONTSERRATT -> loadFont(context, R.font.montserrat_regular)
            FontStyle.ROBOTO -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            FontStyle.HELVETICA -> loadFont(context, R.font.helvetica)
            FontStyle.SECULAR_ONE -> loadFontByName(context, "secular_one")
            FontStyle.CUSTOM_RESOURCE -> customFontRes?.let { loadFont(context, it) }
                ?: Typeface.DEFAULT
        }
    }

    /**
     * Applies a font style to a [TextView].
     *
     * @param view          TextView to style.
     * @param context       Context used to resolve resources.
     * @param fontStyle     Desired font style.
     * @param customFontRes Optional font resource for [FontStyle.CUSTOM_RESOURCE].
     */
    fun applyFontTo(
        view: TextView,
        context: Context?,
        fontStyle: FontStyle = FontStyle.SYSTEM,
        @FontRes customFontRes: Int? = null
    ) {
        view.typeface = getTypeface(context, fontStyle, customFontRes)
    }

    /**
     * Checks whether a font resource with the given name exists in the app resources.
     *
     * @param context  Context used to resolve resources.
     * @param fontName Font resource name (without extension, e.g. "montserrat_regular").
     * @return True when the resource exists.
     */
    fun hasFontResource(context: Context, fontName: String): Boolean {
        return context.resources.getIdentifier(fontName, "font", context.packageName) != 0
    }

    /**
     * Checks whether [fontRes] identifies a font resource in [context].
     */
    fun isFontResource(context: Context?, @FontRes fontRes: Int): Boolean {
        if (context == null || fontRes == 0) return false
        return try {
            context.resources.getResourceTypeName(fontRes) == "font"
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Checks whether the given context is currently in night (dark) mode.
     *
     * @param context Context to inspect. May be null.
     * @return True when night mode is active.
     */
    fun isNightModeActive(context: Context?): Boolean {
        if (context == null) return false

        // Prefer the resolved theme so Light/Dark theme variants are respected
        // even when the system configuration uses the opposite mode.
        val value = TypedValue()
        if (context.theme.resolveAttribute(android.R.attr.isLightTheme, value, true)) {
            return value.data == 0
        }

        val uiMode = context.resources.configuration.uiMode
        return (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    /**
     * Loads a font resource safely, falling back to the system default.
     */
    private fun loadFont(context: Context, @FontRes fontRes: Int): Typeface {
        if (fontRes == 0) return Typeface.DEFAULT
        return try {
            ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT
        } catch (e: Exception) {
            Typeface.DEFAULT
        }
    }

    /**
     * Loads a font resource by name, falling back to the system default when absent.
     */
    private fun loadFontByName(context: Context, fontName: String): Typeface {
        val id = context.resources.getIdentifier(fontName, "font", context.packageName)
        return loadFont(context, id)
    }
}