package ru.aeroshield.app.eco

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.*

private val light = lightColorScheme(primary=Color(0xFF276646), onPrimary=Color.White,
    primaryContainer=Color(0xFFD8EBDD), onPrimaryContainer=Color(0xFF153D29),
    background=Color(0xFFF8F7EF), surface=Color(0xFFF8F7EF), surfaceVariant=Color(0xFFE7ECE1))
private val dark = darkColorScheme(primary=Color(0xFF9DD7AA),
    primaryContainer=Color(0xFF244732), onPrimaryContainer=Color(0xFFD8EBDD),
    background=Color(0xFF121B16), surface=Color(0xFF17201A), surfaceVariant=Color(0xFF29382D))
private fun fmt(n: Double, digits: Int = 1) = String.format(Locale.forLanguageTag("ru-RU"), "%.${digits}f", n)

class EcoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme=if (isSystemInDarkTheme()) dark else light) { Resident() } }
    }
}

@Composable
private fun Resident() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var scene by rememberSaveable { mutableStateOf(Scene.CITY) }
    var auto by rememberSaveable { mutableStateOf(true) }
    var manualOpen by rememberSaveable { mutableStateOf(true) }
    var manualFan by rememberSaveable { mutableStateOf(false) }
    val open = if (auto) scene == Scene.CITY else manualOpen
    val fan = if (auto) !open else manualFan
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val archive = remember {
        mutableStateListOf<StationPacket>().apply {
            for (i in 288 downTo 1) add(Demo.packet(tick-i*300_000L, Scene.CITY, true, false))
        }
    }
    val current = Demo.packet(tick,scene,open,fan)
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            tick = System.currentTimeMillis()
        }
    }
    LaunchedEffect(tick) {
        if (archive.isEmpty() || tick-archive.last().timeMs >= 300_000L) {
            archive.removeAll { tick-it.timeMs > 86_400_000L }
            archive.add(current)
        }
    }
    val history = archive.filter { it.timeMs < tick } + current
    val w = Demo.weather(tick,scene)
    val advice = remember(history,w) { EcoAiAdvisor().assess(history,w,tick) }
    val titles = listOf("Дом и воздух","ИИ-Экосоветник","Погода и НМУ","Эко-карта и ГО")
    val short = listOf("Дом","Советник","Погода","Карта")
    val icons = listOf(Icons.Default.Home,Icons.Default.Info,Icons.Default.DateRange,Icons.Default.Place)
    Scaffold(bottomBar={
        NavigationBar { short.forEachIndexed { i,name ->
            NavigationBarItem(selected=tab==i, onClick={tab=i}, icon={ Icon(icons[i],titles[i]) },
                label={ Text(name) })
        } }
    }) { insets ->
        key(tab) {
            Column(Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Text("ШАТУРА  /  КВАРТИРА 07",style=MaterialTheme.typography.labelLarge,
                    color=MaterialTheme.colorScheme.primary)
                Text(titles[tab],style=MaterialTheme.typography.headlineLarge)
                if (tab < 2) {
                    Text("Демонстрация · локальная модель",style=MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        Scene.values().forEach { s -> FilterChip(scene==s,{scene=s},{Text(s.title)}) }
                    }
                }
                when(tab) {
                    0 -> {
                        val tone by animateColorAsState(when(advice.air) {
                            Air.CLEAN -> Color(0xFFC9ECD5)
                            Air.MODERATE -> Color(0xFFFFDF9D)
                            Air.HIGH -> Color(0xFFFFBBAC)
                            Air.UNKNOWN -> Color.LightGray
                        },label="Воздух")
                        Surface(shape=RoundedCornerShape(26.dp), color=tone,contentColor=Color(0xFF1E3024)) {
                            Column(Modifier.fillMaxWidth().padding(24.dp)) {
                                Text("Воздух в квартире")
                                Text(advice.air.title,style=MaterialTheme.typography.displaySmall)
                                Text("По четырём датчикам · шкала прототипа")
                            }
                        }
                        Sensor.values().forEach { SensorCard(it,current,history) }
                        Panel("Защита квартиры") {
                            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                                FilterChip(auto,{auto=true},{Text("Авто-защита")})
                                FilterChip(!auto,{manualOpen=open;manualFan=fan;auto=false},{Text("Ручной")})
                            }
                            Text("Приточный клапан · "+if(open) "открыт" else "перекрыт")
                            Text("Внутренний фильтр · "+if(fan) "работает" else "выключен")
                            if (!auto) {
                                OutlinedButton({manualOpen=!open}) { Text(if(open) "Перекрыть клапан" else "Открыть клапан") }
                                Button({manualFan=!fan}) { Text(if(fan) "Остановить фильтр" else "Запустить фильтр") }
                            }
                        }
                        Panel("Эко-вклад за месяц") {
                            Text("Ресурс угольной кассеты · 78 %")
                            LinearProgressIndicator(progress=0.78f,modifier=Modifier.fillMaxWidth())
                            Text("Задержано частиц · 58 мг")
                            Text("Пример расчёта для пылевой ступени: 20 мкг/м³ × 60 м³/ч × 80 ч × 0,60. Состав пыли прибор не определяет.")
                        }
                    }
                    1 -> {
                        Panel("Окно проветривания") {
                            Text(advice.window,style=MaterialTheme.typography.headlineSmall)
                            Text(advice.reason)
                            Text("Ветер от ${w.windFrom.toInt()}° · ${fmt(w.speed)} м/с · ${w.pressureHpa.toInt()} гПа")
                        }
                        Panel("Динамика за 3 часа") {
                            advice.tips.forEach { Text(it) }
                            Text(if(scene==Scene.CITY) "Перед прогулкой сверьте показания ближайшей уличной станции."
                                else "Выбирая время для прогулки, проверьте местную сводку НМУ.")
                            Text("Для совета по влажности нужен комнатный гигрометр.")
                        }
                        Text("Знаете ли вы?",style=MaterialTheme.typography.titleLarge)
                        val facts=listOf("Высокая труба" to "Высота меняет рассеивание выбросов. Очистка газов происходит в оборудовании станции.",
                            "Мелкая пыль" to "Частицы PM2.5 проникают глубоко в лёгкие. Длительное воздействие связано с рисками для сердца.",
                            "Электрофильтр ЭГА" to "Заряженные частицы оседают на электродах. В конкурсной работе 99,7 % — расчётная эффективность предложенной модернизации.")
                        LazyRow(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                            items(facts.size) { i -> Box(Modifier.width(268.dp)) { Panel(facts[i].first) {Text(facts[i].second)} } }
                        }
                    }
                    else -> Panel("Следующий этап проекта") {
                        Text(if(tab==2) "Здесь появятся метеосводка Шатуры и наблюдения за озером Святым."
                            else "Здесь появятся карта домов и связь с диспетчером.")
                    }
                }
            }
        }
    }
}

@Composable
private fun Panel(title:String, body:@Composable ColumnScope.()->Unit) {
    Card(shape=RoundedCornerShape(20.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(title,style=MaterialTheme.typography.titleMedium)
            body()
        }
    }
}

@Composable
private fun SensorCard(s: Sensor, p: StationPacket, history: List<StationPacket>) {
    val value=s.read(p)
    val ref=when(s){Sensor.FINE->160.0; Sensor.DUST->300.0; Sensor.SULFUR->0.5; Sensor.CARBON->5.0}
    val start = p.timeMs - 1_200_000L
    var covered = 0L
    var integral = 0.0
    for ((a,b) in history.zipWithNext()) {
        val dt = b.timeMs-a.timeMs
        if (dt !in 1L..310_000L || b.timeMs <= start) continue
        val av = s.read(a) ?: continue
        val bv = s.read(b) ?: continue
        val left = maxOf(a.timeMs,start)
        val interpolated = av + (bv-av)*(left-a.timeMs)/dt
        val span = b.timeMs-left
        integral += (interpolated+bv)*0.5*span
        covered += span
    }
    val avg = if (covered == 1_200_000L) integral/covered else null
    val ratio=avg?.div(ref)
    val ink=MaterialTheme.colorScheme.primary
    Panel(s.label) {
        Text((value?.let { fmt(it,if(s==Sensor.SULFUR) 3 else 1) } ?: "—")+" "+s.unit,style=MaterialTheme.typography.headlineSmall)
        Text("24 часа",style=MaterialTheme.typography.labelSmall)
        Canvas(Modifier.fillMaxWidth().height(38.dp).semantics { contentDescription="Динамика ${s.label} за сутки" }) {
            val max=history.mapNotNull(s.read).maxOrNull()?.times(1.1) ?: 1.0
            fun point(v:Double,t:Long)=Offset(size.width*(1-(p.timeMs-t)/86_400_000f),size.height*(1-(v/max.coerceAtLeast(0.001)).toFloat()))
            history.zipWithNext().forEach { (a,b)->
                val av=s.read(a); val bv=s.read(b)
                if(av!=null && bv!=null && b.timeMs-a.timeMs<=310_000) drawLine(ink,point(av,a.timeMs),point(bv,b.timeMs),2.dp.toPx())
            }
        }
        if(ratio!=null) {
            LinearProgressIndicator(progress=ratio.toFloat().coerceIn(0f,1f),modifier=Modifier.fillMaxWidth(),
                color=when {ratio>=1 -> Color(0xFFD56550);ratio>=0.7 -> Color(0xFFC18C2A);else -> ink})
            Text("За 20 мин · ${fmt(ratio*100)} % от ПДК м.р. атмосферного воздуха",style=MaterialTheme.typography.labelMedium)
        }
    }
}
