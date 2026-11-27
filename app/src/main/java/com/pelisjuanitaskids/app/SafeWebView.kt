package com.pelisjuanitaskids.app

import android.util.Log
import android.view.View
import android.webkit.ConsoleMessage
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/**
 * Configures an Android WebView with a deny-by-default allowlist and
 * hardened security settings. No JavaScript interfaces are exposed.
 *
 * Logs blocked URLs and errors with tag "PJWebView" for debugging.
 */
object SafeWebView {

    private const val TAG = "PJWebView"

    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var hostActivity: android.app.Activity? = null
    private var hostWebView: WebView? = null

    fun isInFullscreen(): Boolean = customView != null

    fun exitFullscreen() {
        val view = customView ?: return
        val activity = hostActivity ?: return
        val webView = hostWebView ?: return
        val decor = activity.window.decorView as android.widget.FrameLayout
        decor.removeView(view)
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        webView.visibility = View.VISIBLE
        activity.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
    }

    fun configure(
        activity: android.app.Activity,
        webView: WebView,
        onBlocked: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        var retryCount = 0
        hostActivity = activity
        hostWebView = webView
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.allowFileAccessFromFileURLs = false
        settings.allowUniversalAccessFromFileURLs = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.setSupportMultipleWindows(false)
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.loadsImagesAutomatically = true
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.mediaPlaybackRequiresUserGesture = false
        // Use a mobile Chrome user-agent: more browser-like than the default WebView UA,
        // helps with Cloudflare and reduces 503s, while still passing the managed challenge.
        settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; SM-T220) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

        // Disable the long-press context menu.
        webView.setOnLongClickListener { true }
        webView.isLongClickable = false

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url.toString()
                if (NavigationPolicy.isAllowed(url)) {
                    Log.d(TAG, "ALLOW nav: $url")
                    return false
                }
                Log.w(TAG, "BLOCK nav: $url")
                onBlocked(url)
                return true
            }

            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val url = request.url.toString()
                if (NavigationPolicy.isResourceAllowed(url)) {
                    return null
                }
                Log.w(TAG, "BLOCK res: $url")
                return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: android.webkit.WebResourceError
            ) {
                Log.e(TAG, "ERR ${error.errorCode} ${error.description} url=${request.url} main=${request.isForMainFrame}")
                if (request.isForMainFrame) {
                    onError(error.description?.toString() ?: "error")
                }
            }

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: android.webkit.WebResourceResponse
            ) {
                Log.w(TAG, "HTTP ${errorResponse.statusCode} url=${request.url} main=${request.isForMainFrame}")
                if (!request.isForMainFrame) return
                if (errorResponse.statusCode == 503 && retryCount < 1) {
                    // Transient service unavailable: retry once instead of showing error screen.
                    retryCount++
                    Log.d(TAG, "503 on main frame, retrying once")
                    view.postDelayed({ view.reload() }, 1500)
                    return
                }
                if (errorResponse.statusCode >= 400) {
                    onError("HTTP ${errorResponse.statusCode}")
                }
            }

            override fun onPageStarted(view: WebView, url: String, favicon: android.graphics.Bitmap?) {
                Log.d(TAG, "PAGE_START: $url")
            }

            override fun onPageFinished(view: WebView, url: String) {
                Log.d(TAG, "PAGE_FINISHED: $url")
                retryCount = 0
                // Remove known tracking/counter/chat widgets from the DOM (best-effort).
                view.evaluateJavascript(
                    "(function(){try{" +
                    "document.querySelectorAll('script[src*=\"histats\"],script[src*=\"cloudflareinsights\"],script[src*=\"chat-widget\"]').forEach(function(e){e.remove();});" +
                    "document.querySelectorAll('[id*=\"histats\"],[class*=\"histats\"],[id*=\"chat\"],[class*=\"chat-widget\"]').forEach(function(e){e.remove();});" +
                    "}catch(e){}})();",
                    null
                )
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message
            ): Boolean {
                Log.w(TAG, "BLOCK popup window (dialog=$isDialog gesture=$isUserGesture)")
                return false
            }

            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                if (customView != null) {
                    callback.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                val decor = activity.window.decorView as android.widget.FrameLayout
                decor.addView(view, android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                ))
                webView.visibility = View.GONE
                // Immersive fullscreen.
                activity.window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                )
            }

            override fun onHideCustomView() {
                val view = customView ?: return
                val decor = activity.window.decorView as android.widget.FrameLayout
                decor.removeView(view)
                customView = null
                customViewCallback?.onCustomViewHidden()
                customViewCallback = null
                webView.visibility = View.VISIBLE
                activity.window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
            }

            override fun onPermissionRequest(request: android.webkit.PermissionRequest) {
                Log.w(TAG, "DENY permission: ${request.resources.joinToString()}")
                request.deny()
            }

            override fun onConsoleMessage(cm: ConsoleMessage): Boolean {
                Log.d(TAG, "CONSOLE [${cm.messageLevel()}] ${cm.message()} @${cm.sourceId()}:${cm.lineNumber()}")
                return true
            }
        }

        webView.setDownloadListener { url, _, _, _, _ ->
            Log.w(TAG, "BLOCK download: $url")
            onBlocked(url)
        }
    }
}