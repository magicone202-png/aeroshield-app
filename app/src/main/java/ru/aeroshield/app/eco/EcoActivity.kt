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
        val background = Color.rgb(11, 23, 38)
        window.statusBarColor = background
        window.navigationBarColor = background
        window.decorView.systemUiVisibility = 0
        if (intent.hasExtra("realHouseIndex")) {
            showRealHouseMap(intent.getIntExtra("realHouseIndex", 0))
            return
        }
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

                @JavascriptInterface
                fun openRealHouseMap(index: Int) = runOnUiThread {
                    if (index in 0..2) startActivity(Intent(this@EcoActivity, EcoActivity::class.java).putExtra("realHouseIndex", index))
                }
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
            setTextColor(Color.rgb(108, 224, 213))
            setBackgroundColor(Color.rgb(20, 42, 64))
            setOnClickListener { finish() }
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(back, LinearLayout.LayoutParams(-1, (40 * resources.displayMetrics.density).toInt()))
            addView(guide, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        screen = guide
        setContentView(layout)
        guide.loadUrl("file:///android_asset/stations.html")
    }

    // Public addresses only; this WebView never receives the device/dispatcher JavaScript bridge.
    @SuppressLint("SetJavaScriptEnabled")
    private fun showRealHouseMap(initial: Int) {
        val addresses = listOf("ул. Войкова, 10", "ул. Войкова, 13/4", "ул. Войкова, 20/5")
        var selected = initial.coerceIn(addresses.indices)
        val bg = Color.rgb(11, 23, 38)
        val fg = Color.rgb(108, 224, 213)
        fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
        fun addressUrl(index: Int): String = android.net.Uri.parse("https://yandex.ru/maps/")
            .buildUpon().appendQueryParameter("text", "Московская область, Шатура, " + addresses[index]).build().toString()
        val notice = android.widget.TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 12f
            setPadding(dp(12), dp(4), dp(12), dp(4))
            text = "Онлайн-карта · публичные адреса, без привязки к датчикам и квартирам."
        }
        val map = WebView(this).apply {
            setBackgroundColor(bg)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val url = request.url
                    return url.scheme != "https" || url.host !in setOf("yandex.ru", "www.yandex.ru", "maps.yandex.ru", "yandex.com", "www.yandex.com")
                }
                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
                    if (request.isForMainFrame) notice.text = "Карта недоступна. Проверьте интернет или нажмите «В браузере»."
                }
                override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: android.webkit.WebResourceResponse) {
                    if (request.isForMainFrame) notice.text = "Карта недоступна. Попробуйте открыть её в браузере."
                }
            }
        }
        fun button(label: String, action: () -> Unit) = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(fg)
            setBackgroundColor(Color.rgb(20, 42, 64))
            setOnClickListener { action() }
        }
        val addressBar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val choices = mutableListOf<Button>()
        fun choose(index: Int) {
            selected = index
            notice.text = "Шатура · " + addresses[index] + " · публичный адрес, без данных жильцов."
            choices.forEachIndexed { i, b -> b.setBackgroundColor(if (i == index) Color.rgb(17, 91, 112) else Color.rgb(20, 42, 64)) }
            map.loadUrl(addressUrl(index))
        }
        addresses.forEachIndexed { i, value ->
            val choice = button(value.removePrefix("ул. ")) { choose(i) }
            choices.add(choice)
            addressBar.addView(choice, LinearLayout.LayoutParams(0, dp(44), 1f))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(button("← Назад") { finish() }, LinearLayout.LayoutParams(0, dp(44), 1f))
            addView(button("Обновить") { choose(selected) }, LinearLayout.LayoutParams(0, dp(44), 1f))
            addView(button("В браузере") {
                try { startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(addressUrl(selected)))) }
                catch (_: android.content.ActivityNotFoundException) {
                    notice.text = "Нет приложения для открытия карты."
                }
            }, LinearLayout.LayoutParams(0, dp(44), 1f))
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            addView(top)
            addView(addressBar)
            addView(notice)
            addView(map, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        screen = map
        setContentView(layout)
        choose(selected)
    }

    override fun onDestroy() {
        screen?.destroy()
        super.onDestroy()
    }
}

