package com.github.leodan11.alertdialog.core

import android.util.Patterns
import java.util.regex.Pattern

/**
 * Provides common validation helpers for dialog inputs.
 *
 * Uses only the Android SDK and Java standard library - no third-party dependencies.
 *
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 */
object ValidatorUtils {

    /** Password: at least 6 characters with at least one letter and one digit. */
    private val PASSWORD_PATTERN: Pattern = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$")

    /** Phone: 6 to 15 digits with an optional leading plus sign. */
    private val PHONE_PATTERN: Pattern = Pattern.compile("^\\+?[0-9]{6,15}$")

    /** Simple alphanumeric validation. */
    private val ALPHANUMERIC_PATTERN: Pattern = Pattern.compile("^[a-zA-Z0-9]+$")

    /**
     * Validates an email address using Android's [Patterns.EMAIL_ADDRESS].
     */
    fun isValidEmail(email: String?): Boolean {
        return !email.isNullOrEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Validates a password (minimum 6 characters, at least one letter and one digit).
     */
    fun isValidPassword(password: String?): Boolean {
        return !password.isNullOrEmpty() && PASSWORD_PATTERN.matcher(password).matches()
    }

    /**
     * Validates a phone number (6-15 digits, optional leading plus sign).
     */
    fun isValidPhone(phone: String?): Boolean {
        return !phone.isNullOrEmpty() && PHONE_PATTERN.matcher(phone).matches()
    }

    /**
     * Checks whether the text contains only letters and digits.
     */
    fun isAlphanumeric(text: String?): Boolean {
        return !text.isNullOrEmpty() && ALPHANUMERIC_PATTERN.matcher(text).matches()
    }

    /**
     * Validates a web URL using Android's [Patterns.WEB_URL].
     */
    fun isValidUrl(url: String?): Boolean {
        return !url.isNullOrEmpty() && Patterns.WEB_URL.matcher(url).matches()
    }

    /**
     * Truncates the text to [maxChars], appending an ellipsis when truncation happens.
     *
     * @param text     Text to truncate. May be null.
     * @param maxChars Maximum length of the returned string (ellipsis included).
     * @return Truncated text, or null when [text] is null.
     */
    fun truncateText(text: String?, maxChars: Int): String? {
        if (text == null) return null
        if (maxChars < 0) return ""
        if (text.length <= maxChars) return text
        if (maxChars <= 3) return ".".repeat(maxChars)
        return text.substring(0, maxChars - 3) + "..."
    }

    /**
     * Checks whether the text is neither null nor blank.
     */
    fun isNotEmpty(text: String?): Boolean {
        return !text.isNullOrBlank()
    }

    /**
     * Checks whether the text length is at least [minChars].
     */
    fun hasMinimumLength(text: String?, minChars: Int): Boolean {
        return (text?.length ?: 0) >= minChars
    }

    /**
     * Checks whether the text length is at most [maxChars].
     */
    fun hasMaximumLength(text: String?, maxChars: Int): Boolean {
        return (text?.length ?: 0) <= maxChars
    }

    /**
     * Concatenates the non-empty parts using [separator].
     */
    fun safeConcat(vararg parts: String?, separator: String = " "): String {
        return parts.filter { !it.isNullOrEmpty() }.joinToString(separator) { it.orEmpty() }
    }
}