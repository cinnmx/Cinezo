package com.example.data.sources

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream

object AdBlockEngine {

    private val blockedHostKeywords = listOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google",
        "adnxs.com",
        "popads.net",
        "popcash.net",
        "propellerads",
        "propu.sh",
        "exoclick",
        "exosrv",
        "adsterra",
        "effectivegatecpm",
        "profitabledisplaynetwork",
        "highperformanceformat",
        "topcreativeformat",
        "juicyads",
        "trafficjunky",
        "clickadu",
        "hilltopads",
        "admaven",
        "ad-maven",
        "monetag",
        "acscdn.com",
        "onclickalgo",
        "onclkds",
        "betterbanners",
        "mgid.com",
        "outbrain.com",
        "taboola.com",
        "revcontent.com",
        "yandex.ru/ads",
        "mc.yandex.ru",
        "scorecardresearch.com",
        "quantserve.com",
        "histats.com",
        "whos.amung.us",
        "bet365",
        "1xbet",
        "melbet",
        "mostbet",
        "pin-up",
        "casino",
        "pushance",
        "notifpush",
        "tsyndicate",
        "realsrv",
        "go2cloud",
        "cpmstar",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "criteo.com",
        "smartadserver.com",
        "amazon-adsystem.com",
        "adform.net",
        "adcolony.com",
        "unityads",
        "applovin",
        "vungle",
        "disable-devtool"
    )

    private val blockedPathKeywords = listOf(
        "/ads/",
        "/adserver",
        "/popunder",
        "/popup",
        "pop.js",
        "ads.js",
        "adblock",
        "banner_ad",
        "vast.xml",
        "vpaid"
    )

    fun isBlockedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            // Allow blob/data inside player, block intent/market/tel redirects
            return lower.startsWith("intent:") ||
                lower.startsWith("market:") ||
                lower.startsWith("upi:") ||
                lower.startsWith("tg:")
        }
        val host = runCatching { Uri.parse(lower).host.orEmpty() }.getOrDefault("")
        if (blockedHostKeywords.any { host.contains(it) || lower.contains(it) }) {
            return true
        }
        return blockedPathKeywords.any { lower.contains(it) }
    }

    fun emptyAdResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            204,
            "No Content",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0))
        )
    }

    fun isAllowedNavigation(currentPageUrl: String?, targetUrl: String?): Boolean {
        if (targetUrl.isNullOrBlank()) return false
        val lower = targetUrl.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        if (isBlockedUrl(lower)) return false

        val currentHost = runCatching { Uri.parse(currentPageUrl).host.orEmpty() }.getOrDefault("")
        val targetHost = runCatching { Uri.parse(lower).host.orEmpty() }.getOrDefault("")
        if (currentHost.isNotEmpty() && targetHost == currentHost) return true

        // Allow known embed/CDN subframes while blocking random external ad redirects
        val allowedPlayerKeywords = listOf(
            "cinezo", "nxsha", "vidbolt", "vidfast", "vidlink", "vidcore",
            "vidsrc", "smashystream", "nontongo", "videasy", "vidlove",
            "autoembed", "multiembed", "embed.su", "2embed", "moviesapi",
            "vidify", "moviee", "vidbinge", "vixsrc", "superembed",
            "warezcdn", "cinejoy", "youtube-nocookie", "youtube.com", "googlevideo",
            "cloudflare", "bunny", "jwplatform", "megacloud", "rabbitstream", "dokicloud"
        )
        return allowedPlayerKeywords.any { targetHost.contains(it) }
    }

    val antiAdInjectionScript: String = """
        (function() {
            try {
                window.open = function() { return null; };
                window.alert = function() {};
                window.confirm = function() { return false; };
                window.prompt = function() { return null; };
                document.addEventListener('click', function(e) {
                    var a = e.target && e.target.closest ? e.target.closest('a') : null;
                    if (a && a.target === '_blank') {
                        e.preventDefault();
                        e.stopPropagation();
                    }
                }, true);
                var style = document.createElement('style');
                style.innerHTML = [
                    '[id*="ad-"], [class*="ad-banner"], [class*="popup"], [id*="popup"],',
                    '[class*="overlay-ad"], iframe[src*="ads"], iframe[src*="doubleclick"],',
                    'a[target="_blank"][style*="z-index"], div[style*="z-index: 2147483647"] {',
                    '  display: none !important; visibility: hidden !important; pointer-events: none !important;',
                    '}'
                ].join('\n');
                (document.head || document.documentElement).appendChild(style);
            } catch(e) {}
        })();
    """.trimIndent()
}
