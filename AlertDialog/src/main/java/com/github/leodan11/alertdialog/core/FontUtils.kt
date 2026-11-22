/**
 * Utility class for Typeface management.
 * Uses only Android native resources - no third-party dependencies.
 * 
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 */
package com.github.leodan11.alertdialog.core

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.annotation.FontRes
import androidx.annotation.RequiresApi

/**
 * Enum defining available font styles for dialogs.
 * Triple system: SYSTEM, MONTSERRATT, HELVETICA/ROBOTO (Material)
 */
enum class FontStyle {
    SYSTEM,           // Fuente por defecto del sistema Android
    MONTSERRATT,      // Montserrat (default de la librería)
    ROBOTO,           // Material Design 2 - Sans Serif
    SECULAR_ONE,      // Material Design 3 alternativa
    HELVETICA,        // iOS style
    CUSTOM_RESOURCE   // Recurso personalizado @string/font_xxx
}

/**
 * Provides Typeface instances for different font styles.
 * All fonts are packaged within the library or use Android system fonts.
 * No third-party font libraries are required.
 */
object FontUtils {

    // Font resource IDs - these should be added to res/fonts/ in the library module
    // For now, we use system fonts as fallbacks
    private val fontMontserratRegular: Int = R.font.montserrat_regular
    private val fontMontserratBold: Int = R.font.montserrat_bold
    private val fontMontserratMedium: Int = R.font.montserrat_medium
    private val fontMontserratSemiBold: Int = R.font.montserrat_semi_bold
    private val fontMontserratLight: Int = R.font.montserrat_light

    /**
     * Gets a Typeface for the specified font style.
     * 
     * @param context    Application context
     * @param fontStyle  The desired font style
     * @return Typeface instance
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    fun getTypeface(context: Context, fontStyle: FontStyle): Typeface {
        return when (fontStyle) {
            FontStyle.SYSTEM -> Typeface.DEFAULT
            FontStyle.MONTSERRATT -> loadMontserrat(context, "regular")
            FontStyle.ROBOTO -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            FontStyle.SECULAR_ONE -> loadSecularOne(context)
            FontStyle.HELVETICA -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            FontStyle.CUSTOM_RESOURCE -> Typeface.DEFAULT // Fallback - user should set their own
        }
    }

    /**
     * Loads Montserrat font from library resources.
     * 
     * @param context    Application context
     * @param weight     Font weight ("regular", "bold", "medium", "semi_bold", "light")
     * @return Typeface instance
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private fun loadMontserrat(context: Context, weight: String): Typeface {
        val fontName = when (weight) {
            "regular" -> "montserrat_regular"
            "bold" -> "montserrat_bold"
            "medium" -> "montserrat_medium"
            "semi_bold" -> "montserrat_semi_bold"
            "light" -> "montserrat_light"
            else -> "montserrat_regular"
        }

        try {
            return Typeface.apply(context, context.resources.getIdentifier(fontName, "font", context.packageName))
        } catch (e: Exception) {
            // Fallback to system font if resource not found
            return Typeface.DEFAULT
        }
    }

    /**
     * Loads Secular One font (Material Design 3 alternative).
     * 
     * @param context Application context
     * @return Typeface instance
     */
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    private fun loadSecularOne(context: Context): Typeface {
        try {
            return Typeface.apply(context, context.resources.getIdentifier("secular_one", "font", context.packageName))
        } catch (e: Exception) {
            // Fallback to system sans-serif
            return Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }

    /**
     * Checks if a font resource exists in the library.
     * 
     * @param context    Application context
     * @param fontName   Name of the font resource (without .ttf/.otf extension)
     * @return True if resource exists
     */
    fun hasFontResource(context: Context, fontName: String): Boolean {
        val id = context.resources.getIdentifier(fontName, "font", context.packageName)
        return id != 0
    }
}

/**
 * Applies a font style to a TextView.
 * Convenience method for quick font application.
 * 
 * @param view       TextView to apply font to
 * @param fontStyle  Font style to apply
 * @param context    Application context
 */
fun applyFontTo(view: android.widget.TextView, fontStyle: FontStyle, context: Context) {
    val typeface = FontUtils.getTypeface(context, fontStyle)
    view.typeface = typeface
}

/**
 * Gets the font size appropriate for the current theme mode (light/dark).
 * 
 * @param context    Application context
 * @param baseSize   Base font size for light mode
 * @param darkSize   Font size for dark mode (optional, defaults to baseSize * 0.9)
 * @return Adjusted font size
 */
fun getAdjustedFontSize(context: Context, baseSize: Float, darkSize: Float? = null): Float {
    val isDark = context.isNightModeActive
    return if (isDark) {
        darkSize ?: baseSize * 0.9f
    } else {
        baseSize
    }
}