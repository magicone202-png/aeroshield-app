package ru.aeroshield.app.eco

import org.json.JSONObject
import kotlin.math.*

data class StationPacket(
    val timeMs: Long, val co: Double?, val so2: Double?, // мг/м³
    val pm25: Double?, val pm10: Double?,                // мкг/м³
    val valveOpen: Boolean?, val filterOn: Boolean?, val civilAlarm: Boolean?,
    val demo: Boolean, val coAlarm: Boolean?
) {
    companion object {
        fun parse(json: String, receivedMs: Long): StationPacket {
            val j = JSONObject(json)
            fun number(key: String) = (j.opt(key) as? Number)?.toDouble()
                ?.takeIf { it.isFinite() && it >= 0 }
            fun flag(key: String) = j.opt(key) as? Boolean
            if (!j.has("v")) {
                require(j.has("co") && j.has("lvl"))
                val ready = flag("warm") == false
                // Приближение при 25 °C и 1 атм: ppm × M / 24,45.
                return StationPacket(receivedMs, number("co")?.takeIf { ready }?.times(28.01 / 24.45),
                    null, null, null, null, null, j.optJSONObject("alarm")?.opt("on") as? Boolean,
                    flag("sim") == true, number("lvl")?.takeIf { ready }?.let { it >= 2 })
            }
            require(j.getInt("v") == 1)
            return StationPacket(receivedMs, number("co_mg_m3"), number("so2_mg_m3"),
                number("pm25_ug_m3"), number("pm10_ug_m3"), flag("valve_open"),
                flag("filter_on"), flag("civil_alarm"), flag("demo") == true, flag("co_alarm"))
        }
    }
}

enum class Scene(val title: String) { CITY("Городской ветер"), PLUME("Ветер от ГРЭС"), CALM("Штиль") }
data class Weather(val timeMs: Long, val windFrom: Double, val plantBearing: Double,
    val speed: Double, val pressureHpa: Double, val pressure3hAgo: Double,
    val inversion: Boolean, val nmu: Boolean, val outdoorPm: Double, val outdoorSo2: Double)

object Demo {
    fun packet(t: Long, scene: Scene, open: Boolean, fan: Boolean): StationPacket {
        val h = (t / 3_600_000.0) % 24
        val wave = 1 + sin(h * PI / 12)
        val dust = 9 + 3 * wave + 12 * exp(-((h - 19) / 2).pow(2)) +
            0.9 * sin(t / 87000.0) + (if (scene == Scene.PLUME && open) 15 else 0)
        return StationPacket(t, 0.65 + wave * 0.25, 0.008 + wave * 0.004 +
            (if (scene == Scene.PLUME && open) 0.06 else 0.0), dust, dust * 1.48,
            open, fan, false, true, false)
    }
    fun weather(t: Long, s: Scene) = Weather(t, if (s == Scene.PLUME) 65.0 else 240.0,
        60.0, if (s == Scene.CALM) 0.3 else 3.2, 1010.0,
        if (s == Scene.CALM) 1015.0 else 1011.0, s == Scene.CALM, s == Scene.CALM,
        if (s == Scene.CITY) 5.0 else 33.0, if (s == Scene.PLUME) 0.08 else 0.01)
}
