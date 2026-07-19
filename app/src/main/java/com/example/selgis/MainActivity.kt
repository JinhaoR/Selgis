package com.example.selgis

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
                    WebViewScreen(
                        url = "https://youtube.com",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun WebViewScreen(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.javaScriptCanOpenWindowsAutomatically = false
                settings.setSupportMultipleWindows(false)

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val host = request.url.host ?: return true // block if no host
                        return if (WhitelistManager.isAllowed(host)) {
                            false  // allowed → let WebView load it
                        } else {
                            true   // blocked → stop navigation
                        }
                    }

                    override fun shouldInterceptRequest(
                        view: WebView,
                        request: WebResourceRequest
                    ): WebResourceResponse? {
                        val host = request.url.host ?: return null
                        return if (BlocklistManager.isBlocked(host)) {
                            android.util.Log.d("Selgis", "BLOCKED resource: $host")
                            WebResourceResponse(
                                "text/plain",
                                "utf-8",
                                ByteArrayInputStream(ByteArray(0))
                            )
                        } else {
                            null  // not blocked → load normally
                        }
                    }
                }
                loadUrl(url)
            }
        }
    )
}