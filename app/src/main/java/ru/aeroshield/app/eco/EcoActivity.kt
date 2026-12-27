package ru.aeroshield.app.eco

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import android.graphics.Color
import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.LinearLayout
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
        if (intent.getBooleanExtra("stationGuide", false)) {
            showStationGuide()
            return
        }
        if (intent.getBooleanExtra("visualDemo", false)) {
            setContent { DemoConsole { finish() } }
            return
        }
        if (!intent.getBooleanExtra("showMap", false)) {
            setContent {
                ApprovedDesign(openControls = { finish() }, openStations = {
                    startActivity(Intent(this, EcoActivity::class.java).putExtra("stationGuide", true))
                }, openDemo = {
                    startActivity(Intent(this, EcoActivity::class.java).putExtra("visualDemo", true))
                })
            }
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

    @SuppressLint("SetJavaScriptEnabled")
    private fun showStationGuide() {
        val guide = WebView(this).apply {
            setBackgroundColor(Color.rgb(11, 26, 42))
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.blockNetworkLoads = true
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
            }
        }
        val back = Button(this).apply {
            text = "← В АэроЩит-ГО"
            isAllCaps = false
            setTextColor(Color.rgb(23, 60, 51))
            setBackgroundColor(Color.rgb(233, 244, 237))
            setOnClickListener { finish() }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(back, LinearLayout.LayoutParams(-1, -2))
            addView(guide, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        screen = guide
        setContentView(layout)
        guide.loadUrl("file:///android_asset/stations.html")
    }

    override fun onDestroy() {
        screen?.destroy()
        super.onDestroy()
    }
}

