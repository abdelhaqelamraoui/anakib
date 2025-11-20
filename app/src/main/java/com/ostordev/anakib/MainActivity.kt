package com.ostordev.anakib

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // This is a placeholder URL.
            // You should replace this with code that retrieves the saved URL from your app's settings.
            val urlToLoad = "https://www.google.com"

            // --- Control external link navigation ---
            // Set to 'false' to block external links.
            // Set to 'true' to allow navigating to any link.
            val allowExternalLinks = false

            WebViewScreen(
                url = urlToLoad,
                allowExternal = allowExternalLinks
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(url: String, allowExternal: Boolean, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                // --- Custom WebViewClient to control navigation ---
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                        val initialUrl = this@apply.url
                        if (allowExternal || url == null || initialUrl == null) {
                            return false // Load the URL in the WebView as normal
                        }

                        // Check if the URL to be loaded is part of the original domain
                        if (url.startsWith(initialUrl)) {
                            return false // It's an internal link, allow it
                        } else {
                            // It's an external link, block it and reload the original URL
                            view?.loadUrl(initialUrl)
                            return true // Indicate that we have handled the URL loading
                        }
                    }
                }

                // Apply advanced settings
                settings.apply {
                    // --- Core Functionality ---
                    javaScriptEnabled = true // Enable JavaScript execution
                    domStorageEnabled = true // Enable DOM Storage API (localStorage, sessionStorage)
                    databaseEnabled = true // Enable database storage API

                    // ★★★ FIX: SET A DESKTOP USER-AGENT ★★★
                    // This is the most common fix for WordPress "white screen" issues.
                    userAgentString = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/108.0.0.0 Safari/537.36"

                    // --- Loading and Display ---
                    loadsImagesAutomatically = true // Load images automatically
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW // Allow loading of http content on a https site

                    // --- Window and File Handling ---
                    javaScriptCanOpenWindowsAutomatically = true // Allow JavaScript to open windows
                    allowFileAccess = true // Enable access to the file system (for uploads)

                    // --- Compatibility and Performance ---
                    setSupportZoom(true) // Support pinch-to-zoom
                    builtInZoomControls = true // Show zoom controls
                    displayZoomControls = false // Hide the on-screen zoom buttons

                    // Caching
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                loadUrl(url)
            }
        },
        update = { webView ->
            // When the URL from settings changes, reload the WebView
            webView.loadUrl(url)
        },
        modifier = modifier.fillMaxSize()
    )
}
