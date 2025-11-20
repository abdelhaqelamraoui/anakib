package com.ostordev.anakib

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {

    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val onBackPressedCallback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView?.canGoBack() == true) {
                    webView?.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)

        setContent {
            val urlToLoad = "https://www.gestamek.com"
            val allowExternalLinks = false

            WebViewScreen(
                url = urlToLoad,
                allowExternal = allowExternalLinks,
                onWebViewReady = { webViewInstance ->
                    webView = webViewInstance
                }
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebViewScreen(
    url: String,
    allowExternal: Boolean,
    modifier: Modifier = Modifier,
    onWebViewReady: (WebView) -> Unit
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                onWebViewReady(this)

                webViewClient = object : WebViewClient() {
                    private var hasError = false

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (url != "about:blank") {
                            hasError = false
                        }
                    }

                    override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                        if (hasError) return true

                        val initialUrl = this@apply.url
                        if (allowExternal || url == null || initialUrl == null) {
                            return false
                        }

                        if (url.startsWith(initialUrl)) {
                            return false
                        } else {
                            view?.loadUrl(initialUrl)
                            return true
                        }
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                        if (request?.isForMainFrame == true && !hasError) {
                            hasError = true
                            showErrorPage(view)
                        }
                    }

                    private fun showErrorPage(view: WebView?) {
                        val htmlData = """
                            <html>
                                <head>
                                    <style>
                                        body { 
                                            background-color: #f2f2f2; 
                                            color: #333; 
                                            font-family: sans-serif; 
                                            display: flex; 
                                            justify-content: center; 
                                            align-items: center; 
                                            height: 100vh; 
                                            margin: 0; 
                                            text-align: center; 
                                            flex-direction: row;
                                        }
                                        h1 { font-size: 24px; color: #d9534f; }
                                        p { font-size: 16px; }
                                        .container { 
                                            padding-top: 200px; 
                                            padding-left: 20px; 
                                            padding-right: 20px; 
                                            }
                                    </style>
                                </head>
                                <body>
                                    <div class="container">
                                    <div>
                                        <h1>No Internet Connection</h1>
                                        <p>Please check your network connection and try again.</p>
                                    </div>
                                    </div>
                                </body>
                            </html>
                        """.trimIndent()

                        view?.clearHistory()
                        view?.loadDataWithBaseURL(null, htmlData, "text/html", "UTF-8", null)
                    }
                }

                settings.apply {
                    // --- Core Functionality ---
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    loadsImagesAutomatically = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    javaScriptCanOpenWindowsAutomatically = true
                    allowFileAccess = true

                    // ★★★ THE DEFINITIVE FIX ★★★
                    // Set a modern, standard User-Agent for a mobile browser.
                    // This ensures sites serve the mobile version without triggering "white screen" errors.
                    userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

                    // --- Compatibility and Performance ---
                    setSupportZoom(true) // Support pinch-to-zoom
                    builtInZoomControls = true // Allow zoom controls but...
                    displayZoomControls = false // ...hide the on-screen buttons

                    // --- Caching ---
                    cacheMode = WebSettings.LOAD_DEFAULT
                }

                loadUrl(url)
            }
        },
        update = {
            if (it.url != url) {
                it.loadUrl(url)
            }
        },
        modifier = modifier.fillMaxSize()
    )
}
