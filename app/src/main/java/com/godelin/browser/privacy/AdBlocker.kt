package com.godelin.browser.privacy

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

/**
 * Lightweight request filter for Android WebView.
 * This is a starter filter, not a complete EasyList-compatible engine.
 */
object AdBlocker {
    private val blockedHosts = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        " taboola.com".trim(),
        "outbrain.com",
        "adsrvr.org",
        "adform.net",
        "criteo.com",
        "scorecardresearch.com",
        "quantserve.com",
        "amazon-adsystem.com",
        " تبلیغات.example".replace(" تبلیغات.example", "ads.example")
    )

    fun shouldBlock(uri: Uri, isMainFrame: Boolean): Boolean {
        if (isMainFrame) return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        return blockedHosts.any { host == it || host.endsWith(".$it") }
    }

    fun emptyResponse(): WebResourceResponse =
        WebResourceResponse(
            "text/plain",
            "utf-8",
            204,
            "No Content",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
        )
}
