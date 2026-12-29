package com.github.leodan11.alertdialog.dist

import android.Manifest
import android.content.pm.PackageManager
import android.util.Base64
import android.view.View
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.text.htmlEncode
import androidx.core.view.isVisible
import com.github.leodan11.alertdialog.databinding.MServerErrorDialogBinding
import com.github.leodan11.alertdialog.io.models.ServerErrorPayload
import com.github.leodan11.alertdialog.io.models.httpsOrigin

/** Each attachment owns a fresh renderer, independent of the app's dismiss listener. */
internal class ServerErrorPage(
    private val binding: MServerErrorDialogBinding,
    private val payload: ServerErrorPayload,
) : View.OnAttachStateChangeListener {
    private var renderer: WebView? = null

    override fun onViewAttachedToWindow(v: View) {
        val base = payload.baseUrl?.takeIf {
            v.context.checkSelfPermission(Manifest.permission.INTERNET) == PackageManager.PERMISSION_GRANTED
        }
        try {
            val web = WebView(v.context)
            renderer = web
            web.settings.apply {
                javaScriptEnabled = false
                allowFileAccess = false
                allowContentAccess = false
                blockNetworkLoads = base == null
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                cacheMode = WebSettings.LOAD_NO_CACHE
                builtInZoomControls = true
                displayZoomControls = false
                useWideViewPort = true
                textZoom = (v.resources.configuration.fontScale * 100).toInt()
            }
            CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)
            web.setDownloadListener { _, _, _, _, _ -> }
            web.webViewClient = ErrorPageClient(base?.let(::httpsOrigin)) { failed ->
                if (failed === renderer) showText()
            }
            binding.errorFallback.isVisible = false
            binding.errorPage.addView(web)
            // Keep an opaque document origin even when relative assets have an HTTPS base.
            val html = pageDocument(requireNotNull(payload.html), base)
            web.loadData(Base64.encodeToString(html.toByteArray(), Base64.NO_WRAP), "text/html", "base64")
        } catch (_: RuntimeException) {
            // WebView can be disabled, missing or undergoing a provider update.
            showText()
        }
    }

    private fun showText() {
        release()
        binding.errorText.text = payload.body
        binding.errorFallback.isVisible = true
    }

    override fun onViewDetachedFromWindow(v: View) = release()

    private fun release() {
        val web = renderer ?: return
        renderer = null
        binding.errorPage.removeView(web)
        web.destroy()
    }
}

private fun pageDocument(html: String, base: String?): String {
    val origin = base?.let(::httpsOrigin)
    // The policy precedes untrusted markup and also applies to redirects and CSS imports.
    val policy = "default-src 'none'; form-action 'none'; base-uri ${origin ?: "'none'"}; " +
        "style-src 'unsafe-inline' ${origin.orEmpty()}; img-src data: ${origin.orEmpty()}"
    return buildString {
        append("<!doctype html><meta charset=\"utf-8\">")
        append("<meta http-equiv=\"Content-Security-Policy\" content=\"$policy\">")
        append("<meta name=\"referrer\" content=\"no-referrer\">")
        append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
        if (base != null) append("<base href=\"${base.htmlEncode()}\">")
        append(html)
    }
}

internal class ErrorPageClient(
    private val origin: String?,
    private val onRendererGone: (WebView) -> Unit,
) : WebViewClient() {
    @Deprecated("Required on Android 6")
    override fun shouldOverrideUrlLoading(view: WebView, url: String) = true

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true

    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        if (request.url.scheme == "data") return null
        if (!request.isForMainFrame && request.method == "GET" && origin != null &&
            httpsOrigin(request.url.toString()) == origin
        ) return null
        return WebResourceResponse("text/plain", "UTF-8", null)
    }

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        onRendererGone(view)
        return true
    }
}
