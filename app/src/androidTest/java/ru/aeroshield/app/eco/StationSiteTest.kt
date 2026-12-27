package ru.aeroshield.app.eco

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StationSiteTest {
    private fun findWeb(v: View): WebView? {
        if (v is WebView) return v
        if (v is ViewGroup) for (i in 0 until v.childCount) findWeb(v.getChildAt(i))?.let { return it }
        return null
    }
    @Test fun siteWorksOffline() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val intent = Intent(ctx, EcoActivity::class.java).putExtra("stationGuide", true)
        ActivityScenario.launch<EcoActivity>(intent).use { scenario ->
            fun js(code: String): String {
                val latch = CountDownLatch(1)
                var result = ""
                scenario.onActivity { a ->
                    requireNotNull(findWeb(a.window.decorView)).evaluateJavascript(code) {
                        result = it; latch.countDown()
                    }
                }
                assertTrue(latch.await(10, TimeUnit.SECONDS))
                return result
            }
            var ready = false
            for (i in 0 until 40) {
                if (js("document.querySelectorAll('.station-card').length") == "24") { ready = true; break }
                Thread.sleep(250)
            }
            assertTrue("Site did not load", ready)
            assertEquals("true", js("showTab('stations'); document.getElementById('stationsView').classList.contains('active')"))
            assertEquals("1", js("document.getElementById('stationQuery').value='Шатурская';renderAllStations();document.querySelectorAll('.station-card').length"))
            assertEquals("true", js("openStationModal('shatura');document.getElementById('stationModal').classList.contains('active')"))
            assertEquals("24", js("document.querySelectorAll('.map-pin').length"))
            var photo = false
            for (i in 0 until 20) {
                if (js("document.querySelector('.modal-station-photo').naturalWidth>0") == "true") { photo = true; break }
                Thread.sleep(250)
            }
            assertTrue("Bundled station photo did not load", photo)
            js("closeStationModal();showTab('stats')")
            var chart = false
            for (i in 0 until 20) {
                if (js("document.getElementById('emissionsChart').dataset.rendered==='true'") == "true") { chart=true; break }
                Thread.sleep(250)
            }
            assertTrue("Canvas chart not rendered", chart)
            assertEquals("true", js("showTab('contest');document.getElementById('contestView').classList.contains('active')"))
            assertEquals("true", js("showTab('about');document.getElementById('aboutView').classList.contains('active')"))
        }
    }
}
