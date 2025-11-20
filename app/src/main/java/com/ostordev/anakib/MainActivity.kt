package com.ostordev.anakib

import android.annotation.SuppressLint
import android.content.Context // Import Context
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
            val urlToLoad = "https://www.ostordev.com"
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
 */
class WebAppInterface(private val webView: WebView) {
    @JavascriptInterface
    fun retryLoad(url: String) {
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
        factory = { context -> // The context is available here
            WebView(context).apply {
                onWebViewReady(this)

                addJavascriptInterface(WebAppInterface(this), "Android")

                webViewClient = object : WebViewClient() {
                    private var hasError = false
                    private var failingUrl: String? = null

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (url != "about:blank") {
                            hasError = false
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
                            failingUrl = request.url.toString()
                            // Pass context to showErrorPage
                            showErrorPage(view, failingUrl, context)
                        }
                    }

                    private fun showErrorPage(view: WebView?, urlToRetry: String?, context: Context) {
                        // Fetch strings from resources
                        val errorTitle = context.getString(R.string.error_title)
                        val errorMessage = context.getString(R.string.error_message)
                        val retryButton = context.getString(R.string.retry_button)

                        // ★★★ THIS IS THE CORRECT MATERIAL DESIGN HTML ★★★
                        val htmlData = """
                            <!DOCTYPE html>
                            <html>
                                <head>
                                    <title>Connection Error</title>
                                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                                    <style>
                                        body {
                                            margin: 0;
                                            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
                                            background-color: #f0f2f5;
                                            /* Use Flexbox to center the card */
                                            display: flex;
                                            justify-content: center;
                                            align-items: center;
                                            height: 100vh;
                                            padding: 300px 20px 10px 20px;
                                        }
                                        .card {
                                            background-color: #ffffff;
                                            border-radius: 12px;
                                            padding: 24px;
                                            text-align: center;
                                            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
                                            max-width: 300px;
                                            width: 85%;
                                        }
                                        .icon svg {
                                            width: 56px;
                                            height: 56px;
                                            color: #8c8c8c;
                                            margin-bottom: 16px;
                                        }
                                        h1 {
                                            font-size: 20px;
                                            font-weight: 600;
                                            color: #262626;
                                            margin-top: 0;
                                            margin-bottom: 8px;
                                        }
                                        p {
                                            font-size: 14px;
                                            color: #595959;
                                            margin-top: 0;
                                            margin-bottom: 24px;
                                            line-height: 1.5;
                                        }
                                        .retry-button {
                                            background-color: #1890ff;
                                            color: #ffffff;
                                            border: none;
                                            border-radius: 6px;
                                            padding: 10px 16px;
                                            font-size: 14px;
                                            font-weight: 500;
                                            cursor: pointer;
                                            width: 100%;
                                            transition: background-color 0.2s;
                                        }
                                        .retry-button:hover, .retry-button:active {
                                            background-color: #096dd9;
                                        }
                                    </style>
                                </head>
                                <body>
                                    <div class="card">
                                        <div class="icon">
                                            <!-- Simple "cloud offline" SVG icon -->
                                            <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M12 16.5V9.75m0 0 3 3m-3-3-3 3M6.75 19.5a4.5 4.5 0 0 1-1.41-8.775 5.25 5.25 0 0 1 10.233-2.33 3 3 0 0 1 3.758 3.848A3.752 3.752 0 0 1 18 19.5H6.75Z" />
                                            </svg>
                                        </div>
                                        <!-- Use the fetched strings -->
                                        <h1>${errorTitle}</h1>
                                        <p>${errorMessage}</p>
                                        <button class="retry-button" onclick="Android.retryLoad('$urlToRetry')">${retryButton}</button>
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
