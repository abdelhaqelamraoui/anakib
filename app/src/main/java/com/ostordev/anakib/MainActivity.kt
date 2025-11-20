package com.ostordev.anakib

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.webkit.JavascriptInterface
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

/**
 * Interface for JavaScript to call Kotlin code.
 * ★★★ FIX: Now accepts a URL to reload ★★★
 */
class WebAppInterface(private val webView: WebView) {
    @JavascriptInterface
    fun retryLoad(url: String) {
        // We need to run this on the main thread
        webView.post {
            webView.loadUrl(url)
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

                addJavascriptInterface(WebAppInterface(this), "Android")

                webViewClient = object : WebViewClient() {
                    private var hasError = false
                    // ★★★ Store the failed URL ★★★
                    private var failingUrl: String? = null

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (url != "about:blank") {
                            hasError = false
                            // Clear the failing URL once a page loads successfully
                            failingUrl = null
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
                            // ★★★ Save the URL that failed ★★★
                            failingUrl = request.url.toString()
                            showErrorPage(view, failingUrl)
                        }
                    }

                    private fun showErrorPage(view: WebView?, urlToRetry: String?) {
                        // ★★★ UPDATED HTML WITH CLICKABLE LINK PASSING THE URL ★★★
                        val htmlData = """
                            <html>
                                <head>
                                    <title>Error</title>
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
                                        }
                                        .container { padding: 20px; }
                                        h1 { font-size: 24px; color: #d9534f; }
                                        p { font-size: 16px; }
                                        .retry-link {
                                            color: #007bff;
                                            text-decoration: underline;
                                            cursor: pointer;
                                        }
                                    </style>
                                </head>
                                <body>
                                    <div class="container">
                                        <h1>No Internet Connection</h1>
                                        <p>Please check your connection and <span class="retry-link" onclick="Android.retryLoad('$urlToRetry')">try again</span>.</p>
                                    </div>
                                </body>
                            </html>
                        """.trimIndent()

                        view?.clearHistory()
                        view?.loadDataWithBaseURL(null, htmlData, "text/html", "UTF-8", null)
                    }
                }

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    loadsImagesAutomatically = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    javaScriptCanOpenWindowsAutomatically = true
                    allowFileAccess = true

                    userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

                    setSupportZoom(true)
                    builtInZoomControls = true
                    displayZoomControls = false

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
