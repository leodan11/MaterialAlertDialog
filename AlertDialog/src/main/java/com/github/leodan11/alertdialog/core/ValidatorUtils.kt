/**
 * Utility class for basic validation operations.
 * Uses only Android SDK and Java standard library - no third-party dependencies.
 * 
 * @author MaterialAlertDialog Library
 * @version 2.0.0
 */
package com.github.leodan11.alertdialog.core

import android.text.TextUtils
import android.util.Patterns
import java.util.regex.Pattern

/**
 * Provides common validation methods for dialog inputs.
 * All methods use Android SDK native capabilities.
 */
object ValidatorUtils {

    /** Regex pattern for password validation (at least 6 characters) */
    private val PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$")

    /** Regex pattern for phone number (basic) */
    private val PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{6,15}$")

    /** Regex pattern for simple alphanumeric validation */
    private val ALPHANUMERIC_PATTERN = Pattern.compile("^[a-zA-Z0-9]+$")

    /**
     * Validates if a string is a valid email address.
     * Uses Android's Patterns.EMAIL_ADDRESS for consistency.
     * 
     * @param email Email string to validate
     * @return True if valid email format
     */
    fun isValidEmail(email: String?): Boolean {
        return email?.isNotEmpty() == true && Patterns.EMAIL_ADDRESS.matches(email)
    }

    /**
     * Validates if a string is a valid password (minimum 6 characters, at least 1 letter and 1 number).
     * 
     * @param password Password string to validate
     * @return True if valid password format
     */
    fun isValidPassword(password: String?): Boolean {
        return password?.let {
            it.isNotEmpty() && PASSWORD_PATTERN.matcher(it).matches()
        } ?: false
    }

    /**
     * Validates if a string is a valid phone number.
     * Basic validation: 6-15 digits, optional leading +.
     * 
     * @param phone Phone string to validate
     * @return True if valid phone format
     */
    fun isValidPhone(phone: String?): Boolean {
        return phone?.let {
            PHONE_PATTERN.matcher(phone).matches()
        } ?: false
    }

    /**
     * Validates if a string contains only alphanumeric characters (letters and numbers).
     * 
     * @param text Text string to validate
     * @return True if alphanumeric only
     */
    fun isAlphanumeric(text: String?): Boolean {
        return text?.let {
            text.isNotEmpty() && ALPHANUMERIC_PATTERN.matcher(text).matches()
        } ?: false
    }

    /**
     * Validates if a string is a valid URL.
     * 
     * @param url URL string to validate
     * @return True if valid URL format
     */
    fun isValidUrl(url: String?): Boolean {
        return url?.isNotEmpty() == true && Patterns.WEB_URL.matches(url)
    }

    /**
     * Truncates a string to a maximum character length, adding ellipsis if truncated.
     * 
     * @param text      Text to truncate
     * @param maxChars  Maximum character length
     * @return Truncated text with ellipsis if needed
     */
    fun truncateText(text: String?, maxChars: Int): String? {
        return text?.takeIf { it.length <= maxChars }
            ?.takeIf { 
                if (it.length > maxChars) {
                    it.substring(0, maxChars - 3) + "..."
                } else true
            }
    }

    /**
     * Validates that a text field is not empty (considers whitespace-only as empty).
     * 
     * @param text Text to validate
     * @return True if not empty/whitespace-only
     */
    fun isNotEmpty(text: String?): Boolean {
        return text?.isNotBlank() != false
    }

    /**
     * Validates that a text field has a minimum length.
     * 
     * @param text      Text to validate
     * @param minChars  Minimum required characters
     * @return True if text length >= minChars
     */
    fun hasMinimumLength(text: String?, minChars: Int): Boolean {
        return text?.length ?: 0 >= minChars
    }

    /**
     * Validates that a text field has a maximum length.
     * 
     * @param text      Text to validate
     * @param maxChars  Maximum allowed characters
     * @return True if text length <= maxChars
     */
    fun hasMaximumLength(text: String?, maxChars: Int): Boolean {
        return text?.length ?: 0 <= maxChars
    }

    /**
     * Safe string concatenation - prevents null pointer issues.
     * 
     * @param parts     String parts to concatenate
     * @param separator Separator between parts (default: " ")
     * @return Concatenated string or empty string if all null
     */
    fun safeConcat(vararg parts: String?, separator: String = " "): String {
        return parts.filter { it?.isNotEmpty() == true }.joinToString(separator) { it ?: "" }
    }
}

/**
 * Extension property for easy null/blank checking.
 */
private fun String?.isNotBlank(): Boolean = this != null && this.trim().isNotEmpty()