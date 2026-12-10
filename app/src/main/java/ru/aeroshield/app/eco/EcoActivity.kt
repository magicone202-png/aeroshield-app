package ru.aeroshield.app.eco

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.webkit.JavascriptInterface
import ru.aeroshield.app.Hub
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest

class EcoActivity : ComponentActivity() {
    private var screen: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val background = Color.rgb(243, 246, 239)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        if (intent.getBooleanExtra("visualDemo", false)) {
            setContent { DemoConsole { finish() } }
            return
        }
        if (!intent.getBooleanExtra("showMap", false)) {
            setContent { ApprovedDesign(openControls = { finish() }) }
            return
        }
        val dispatcher = WebView(this).apply {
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
        screen = dispatcher
        setContentView(dispatcher)
        dispatcher.loadUrl("file:///android_asset/quiet-home.html#operator-map")
    }

    override fun onDestroy() {
        screen?.destroy()
        super.onDestroy()
    }
}
