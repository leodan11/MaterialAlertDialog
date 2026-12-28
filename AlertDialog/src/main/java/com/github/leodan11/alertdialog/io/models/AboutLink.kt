package com.github.leodan11.alertdialog.io.models

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import java.net.URI
import java.net.URISyntaxException

internal class AboutLink(
    val label: String,
    private val url: String,
    private val onClick: ((String) -> Unit)? = null,
) {
    init {
        require(label.isNotBlank()) { "Provide a non-empty link label" }
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            null
        }
        require(uri != null && uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() && uri.rawUserInfo == null && uri.port in -1..65535
        ) { "Provide an absolute HTTPS URL without credentials" }
    }

    fun open(context: Context): Boolean {
        if (onClick != null) {
            onClick.invoke(url)
            return true
        }
        val intent = Intent(Intent.ACTION_VIEW, url.toUri().normalizeScheme())
            .addCategory(Intent.CATEGORY_BROWSABLE)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}
