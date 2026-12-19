package com.example.selgis

import android.app.Activity
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.selgis.ui.theme.SelgisTheme
import java.io.ByteArrayInputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load the blocklist off the main thread so the UI doesn't freeze.
        Thread {
            val domains = assets.open("hosts").bufferedReader().useLines { lines ->
                BlocklistManager.parseHosts(lines)
            }
            BlocklistManager.load(domains)
            android.util.Log.d("Selgis", "Blocklist loaded: ${domains.size} domains")
        }.start()

        setContent {
            SelgisTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WebViewScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun WebViewScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as? Activity

    // Hold a reference to the WebView so back-button + progress can reach it.
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }

    // Back button: navigate back in history, exit only when there's nowhere to go.
    BackHandler(enabled = webViewRef?.canGoBack() == true) {
        webViewRef?.goBack()
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Thin loading bar — visible only while loading (progress < 100).
        if (progress < 100) {
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val site = WhitelistManager(BuildConfig.ALLOWED_HOSTS)
                // App-initiated loadUrl calls bypass shouldOverrideUrlLoading.
                check(site.isAllowed(BuildConfig.SITE_URL))
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    // Without an onCreateWindow handler, WebView rejects popup requests.
                    settings.setSupportMultipleWindows(true)

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean = !site.isAllowed(request.url.toString())

                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            // Request interception only sees the first URL in a redirect chain.
                            if (!site.isAllowed(url)) view.stopLoading()
                        }

                        override fun shouldInterceptRequest(
                            view: WebView,
                            request: WebResourceRequest
                        ): WebResourceResponse? {
                            // POST skips shouldOverrideUrlLoading. Keep the current page on
                            // a denied navigation, but allow off-site images and video.
                            if (request.isForMainFrame && !site.isAllowed(request.url.toString())) {
                                return WebResourceResponse(
                                    "text/plain", "utf-8", 204, "No Content",
                                    emptyMap(), ByteArrayInputStream(ByteArray(0))
                                )
                            }
                            val host = request.url.host ?: return null
                            return if (BlocklistManager.isBlocked(host)) {
                                WebResourceResponse(
                                    "text/plain", "utf-8",
                                    ByteArrayInputStream(ByteArray(0))
                                )
                            } else null
                        }
                    }

                    webChromeClient = object : FullscreenWebChromeClient(activity, this) {
                        override fun onProgressChanged(view: WebView, newProgress: Int) {
                            progress = newProgress
                        }
                    }

                    webViewRef = this
                    loadUrl(BuildConfig.SITE_URL)
                }
            }
        )
    }
}
