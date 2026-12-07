package ru.aeroshield.app.eco

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import ru.aeroshield.app.Hub
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest

class EcoActivity : Activity() {
    private lateinit var screen: WebView

    @SuppressLint("SetJavaScriptEnabled")
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val background = Color.rgb(245, 247, 241)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        screen = WebView(this).apply {
            setBackgroundColor(background)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.blockNetworkLoads = true
            addJavascriptInterface(object {
                @JavascriptInterface
                fun state(): String = Hub.toJson()

                @JavascriptInterface
                fun openControls() = runOnUiThread { finish() }
            }, "QuietDevice")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
            }
        }
        setContentView(screen)
        val start = if (intent.getBooleanExtra("showMap", false)) "#operator-map" else ""
        screen.loadUrl("file:///android_asset/quiet-home.html" + start)
    }

    override fun onDestroy() {
        screen.destroy()
        super.onDestroy()
    }
}
