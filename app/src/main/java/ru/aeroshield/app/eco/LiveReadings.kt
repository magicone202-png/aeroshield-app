package ru.aeroshield.app.eco

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.json.JSONObject
import ru.aeroshield.app.Hub

@Composable
internal fun LiveReadings(openControls: () -> Unit) {
    val state by produceState(initialValue = JSONObject()) {
        while (true) {
            value = runCatching { JSONObject(Hub.toJson()) }.getOrElse { JSONObject() }
            delay(1000)
        }
    }
    val connected = state.optString("ble") == "on"
    val fresh = connected && state.optLong("coAge", -1) in 0L..14L
    val co = state.optDouble("co", Double.NaN)
    Column(Modifier.fillMaxWidth().padding(19.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Label("Мой прибор", 28, true)
        Label(if (connected) state.optString("bleName", "АэроЩит") else "Bluetooth не подключён", 15)
        Panel {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Label("Показания с контроллера", 19, true)
                val coText = when {
                    fresh && state.optBoolean("warm") -> "Прогрев датчика"
                    fresh && co.isFinite() && co >= 0 -> "%.1f ppm".format(java.util.Locale("ru"), co)
                    else -> "Нет данных"
                }
                Label("CO · " + coText, 15)
                for ((key, title, unit) in listOf(
                    Triple("so2", "SO₂", "мг/м³"), Triple("pm25", "PM2.5", "мкг/м³"),
                    Triple("pm10", "PM10", "мкг/м³")
                )) {
                    val measurement = state.optDouble(key, Double.NaN)
                    val value = if (connected && measurement.isFinite() && measurement >= 0) "$measurement $unit" else "Нет данных"
                    Label("$title · $value", 15)
                }
                Label("Клапан · " + if (connected) state.optString("valve","Нет данных") else "Нет данных", 15)
                Label("Фильтр · " + if (connected) state.optString("filter","Нет данных") else "Нет данных", 15)
                val resource=state.optInt("resource",-1)
                Label("Ресурс фильтра · " + if(connected && resource in 0..100) "$resource%" else "Нет данных",15)
            }
        }
        if (state.optString("ble") == "error") Label(state.optString("bleErr","Ошибка Bluetooth"),14,color=androidx.compose.ui.graphics.Color(0xFFFF8B87))
        TextButton(onClick = openControls) { Text("Перейти к подключению прибора") }
    }
}

