package ru.aeroshield.app.eco

import kotlin.math.abs

enum class Air(val title: String) {
    CLEAN("Чисто"), MODERATE("Умеренно"), HIGH("Опасно"), UNKNOWN("Недостаточно данных")
}

enum class Sensor(val label: String, val unit: String, val guide: Double, val read: (StationPacket) -> Double?) {
    FINE("PM2.5","мкг/м³",15.0,{ it.pm25 }), DUST("PM10","мкг/м³",45.0,{ it.pm10 }),
    SULFUR("SO₂","мг/м³",0.04,{ it.so2 }), CARBON("CO","мг/м³",4.0,{ it.co })
}

data class Advice(val air: Air, val window: String, val reason: String, val tips: List<String>)

class EcoAiAdvisor {
    fun assess(history: List<StationPacket>, weather: Weather?, now: Long): Advice {
        val p = history.maxByOrNull { it.timeMs }
        fun missing() = Advice(Air.UNKNOWN,"Окно не рассчитано","Нужны свежие показания станции.", emptyList())
        if (p == null || now - p.timeMs !in 0L..120_000L) return missing()
        val ratios = Sensor.values().mapNotNull { s -> s.read(p)?.div(s.guide) }
        val peak = ratios.maxOrNull() ?: 0.0
        val air = when {
            p.coAlarm == true || peak >= 2 -> Air.HIGH
            ratios.size < 4 -> Air.UNKNOWN
            peak >= 1 -> Air.MODERATE
            else -> Air.CLEAN
        }
        val tips = mutableListOf<String>()
        val trend = history.filter { now - it.timeMs in 0L..10_800_000L }.sortedBy { it.timeMs }
        fun mean(samples: List<StationPacket>) = samples.mapNotNull { it.pm25 }
            .takeIf { it.size >= 3 }?.average()
        val start = mean(trend.filter { now-it.timeMs >= 9_000_000 })
        val end = mean(trend.filter { now-it.timeMs <= 1_800_000 })
        if (start != null && end != null) tips += when {
            end > start + 3 -> "За три часа мелкой пыли стало больше. Проверьте источник пыли и состояние пылевой ступени фильтра."
            end < start - 3 -> "За три часа мелкой пыли стало меньше. Сравните тренд с журналом работы вентиляции."
            else -> "Средние значения PM2.5 в начале и конце трёхчасового периода близки."
        }
        val w = weather
        val decision = when {
            p.coAlarm == true -> "Тревога CO" to "Выйдите на свежий воздух и вызовите 112 из безопасного места."
            p.civilAlarm == true -> "Действует сигнал ГО" to "Следуйте официальному сообщению диспетчера."
            ratios.size < 4 || p.co == null || p.co >= Sensor.CARBON.guide ||
                p.coAlarm != false || p.civilAlarm != false -> "Окно не рассчитано" to "Проверьте CO, состояние сигнализации и полноту показаний."
            w == null || now-w.timeMs !in 0L..900_000L -> "Окно не рассчитано" to "Ожидаем свежую уличную сводку."
            !listOf(w.windFrom,w.plantBearing,w.speed,w.pressureHpa,w.pressure3hAgo,
                w.outdoorPm,w.outdoorSo2).all { it.isFinite() } ||
                w.windFrom !in 0.0..360.0 || w.plantBearing !in 0.0..360.0 ||
                w.outdoorPm < 0 || w.outdoorSo2 < 0 || w.speed < 0 ||
                w.pressureHpa !in 800.0..1100.0 || w.pressure3hAgo !in 800.0..1100.0 ->
                "Окно не рассчитано" to "Проверьте значения местной метеостанции."
            w.nmu || w.inversion || w.speed < 1 -> "Отложите проветривание" to "Штиль, инверсия или местное предупреждение НМУ."
            abs((w.windFrom-w.plantBearing+540)%360-180) <= 35 ->
                "Окна лучше держать закрытыми" to "Воздух приходит со стороны ГРЭС. Возможен перенос выбросов."
            w.pressureHpa-w.pressure3hAgo <= -4 -> "Повторите оценку позже" to "Давление быстро меняется. Нужна следующая метеосводка."
            w.outdoorSo2 >= Sensor.SULFUR.guide || w.outdoorPm >= Sensor.FINE.guide ||
                w.outdoorPm >= (p.pm25 ?: 0.0) -> "Отложите проветривание" to "Снаружи повышены показатели или воздух не чище по PM2.5."
            else -> "Можно проветрить · 5 минут" to "Снаружи меньше пыли, ветер вне сектора ГРЭС. Повторите оценку через 5 минут."
        }
        return Advice(air,decision.first,decision.second,tips)
    }
}
