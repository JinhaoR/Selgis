package com.example.selgis

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.WindowInsetsCompat

open class FullscreenWebChromeClient(
    private val activity: Activity?,
    private val webView: WebView
) : WebChromeClient() {

    private var customView: View? = null
    private var originalOrientation: Int = 0

    override fun onShowCustomView(view: View, callback: CustomViewCallback) {
        if (customView != null) {
            onHideCustomView()
            return
        }
        val act = activity ?: return
        customView = view
        originalOrientation = act.requestedOrientation

        // Add the video view on top of everything, filling the window.
        (act.window.decorView as ViewGroup).addView(
            view,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
        // Hide the WebView while fullscreen is showing.
        webView.visibility = View.GONE

        // Hide the system bars for a true fullscreen feel.
        hideSystemBars(act)
    }

    override fun onHideCustomView() {
        val act = activity ?: return
        val view = customView ?: return

        (act.window.decorView as ViewGroup).removeView(view)
        customView = null
        webView.visibility = View.VISIBLE

        showSystemBars(act)
        act.requestedOrientation = originalOrientation
    }

    private fun hideSystemBars(act: Activity) {
        WindowCompat.getInsetsController(act.window, act.window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun showSystemBars(act: Activity) {
        WindowCompat.getInsetsController(act.window, act.window.decorView)
            .show(WindowInsetsCompat.Type.systemBars())
    }
}