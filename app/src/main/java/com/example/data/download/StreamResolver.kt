package com.example.data.download

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.sources.AdBlockEngine
import com.example.data.sources.StreamingSourceCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class ResolvedStream(
    val streamUrl: String,
    val isHls: Boolean,
    val headers: Map<String, String>
)

class StreamResolver(private val context: Context) {

    suspend fun resolvePlayableStream(
        tmdbId: Int,
        season: Int?,
        episode: Int?
    ): ResolvedStream? {
        for (sourceId in StreamingSourceCatalog.downloadResolverOrder) {
            val embedUrl = StreamingSourceCatalog.buildUrlById(sourceId, tmdbId, season, episode)
                ?: continue
            val resolved = withTimeoutOrNull(14_000L) {
                sniffFromEmbed(embedUrl)
            }
            if (resolved != null) {
                return resolved
            }
        }
        return null
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun sniffFromEmbed(embedUrl: String): ResolvedStream? =
        withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { cont ->
                val webView = WebView(context.applicationContext)
                var finished = false

                fun complete(result: ResolvedStream?) {
                    if (finished) return
                    finished = true
                    runCatching {
                        webView.stopLoading()
                        webView.loadUrl("about:blank")
                        webView.destroy()
                    }
                    if (cont.isActive) cont.resume(result)
                }

                cont.invokeOnCancellation {
                    runCatching {
                        webView.stopLoading()
                        webView.loadUrl("about:blank")
                        webView.destroy()
                    }
                }

                val ua = WebSettings.getDefaultUserAgent(context.applicationContext)
                webView.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    userAgentString = ua
                }

                webView.webChromeClient = WebChromeClient()
                webView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString()
                        return !AdBlockEngine.isAllowedNavigation(embedUrl, url)
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val reqUrl = request?.url?.toString() ?: return null
                        if (AdBlockEngine.isBlockedUrl(reqUrl)) {
                            return AdBlockEngine.emptyAdResponse()
                        }

                        if (!finished && isLikelyPlayableVideoUrl(reqUrl)) {
                            val isHls = reqUrl.contains(".m3u8", ignoreCase = true)
                            val origin = runCatching {
                                val u = Uri.parse(embedUrl)
                                "${u.scheme}://${u.host}"
                            }.getOrDefault(embedUrl)

                            val headers = buildMap {
                                put("User-Agent", ua)
                                put("Referer", embedUrl)
                                put("Origin", origin)
                                request.requestHeaders["Cookie"]?.let { put("Cookie", it) }
                            }
                            webView.post {
                                complete(
                                    ResolvedStream(
                                        streamUrl = reqUrl,
                                        isHls = isHls,
                                        headers = headers
                                    )
                                )
                            }
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.evaluateJavascript(AdBlockEngine.antiAdInjectionScript, null)
                        // Nudge player click in case embed waits for initial tap
                        view?.evaluateJavascript(
                            "(function(){var p=document.querySelector('video,button,[class*=\"play\"]');if(p)p.click();})();",
                            null
                        )
                    }
                }

                webView.loadUrl(embedUrl)
            }
        }

    private fun isLikelyPlayableVideoUrl(url: String): Boolean {
        val lower = url.lowercase()
        if (AdBlockEngine.isBlockedUrl(lower)) return false
        if (lower.contains(".vtt") || lower.contains(".srt") || lower.contains("thumb") ||
            lower.contains("preview") || lower.contains("sprite") || lower.contains("favicon")
        ) {
            return false
        }
        val cleanPath = lower.substringBefore('?')
        return cleanPath.endsWith(".m3u8") ||
            cleanPath.endsWith(".mp4") ||
            cleanPath.endsWith(".mkv") ||
            cleanPath.endsWith(".webm") ||
            lower.contains("master.m3u8") ||
            lower.contains("playlist.m3u8") ||
            lower.contains("index.m3u8")
    }
}
