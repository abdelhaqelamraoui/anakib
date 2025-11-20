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
            WebViewScreen(url = urlToLoad)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()

                // Apply advanced settings
                settings.apply {
                    // --- Core Functionality ---
                    javaScriptEnabled = true // Enable JavaScript execution
                    domStorageEnabled = true // Enable DOM Storage API (localStorage, sessionStorage)
                    databaseEnabled = true // Enable database storage API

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
            webView.loadUrl(url)
        },
        modifier = modifier.fillMaxSize()
    )
}

