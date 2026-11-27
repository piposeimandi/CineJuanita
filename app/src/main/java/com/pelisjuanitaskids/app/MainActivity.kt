package com.pelisjuanitaskids.app

import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        // Initial URL configured in a single place.
        const val INITIAL_URL = "https://pelisjuanita.com/"
    }

    private lateinit var webView: WebView
    private lateinit var errorView: View
    private lateinit var errorText: TextView
    private lateinit var retryButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        errorView = findViewById(R.id.errorView)
        errorText = findViewById(R.id.errorText)
        retryButton = findViewById(R.id.retryButton)

        SafeWebView.configure(
            activity = this,
            webView = webView,
            onBlocked = { _ -> runOnUiThread { /* silently block */ } },
            onError = { msg -> runOnUiThread { showError(msg) } }
        )

        retryButton.setOnClickListener {
            hideError()
            webView.reload()
        }

        webView.loadUrl(INITIAL_URL)
    }

    private fun showError(message: String) {
        errorText.text = getString(R.string.error_no_connection)
        errorView.visibility = View.VISIBLE
        webView.visibility = View.GONE
    }

    private fun hideError() {
        errorView.visibility = View.GONE
        webView.visibility = View.VISIBLE
    }

    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (SafeWebView.isInFullscreen()) {
            SafeWebView.exitFullscreen()
            return
        }
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}