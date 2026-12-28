package ru.aeroshield.app.eco

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import ru.aeroshield.app.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

internal val Paper = Color(0xFF0B1726)
internal val Ink = Color(0xFFE9F2FC)
internal val Forest = Color(0xFF6CE0D5)
internal val Green = Color(0xFF53D8C9)
internal val Mint = Color(0xFF193A50)
private val White = Color(0xFF142A40)
private val Edge = Color(0xFF2C4B64)
private val Muted = Color(0xFFA8BED2)
private val Red = Color(0xFFFF8B87)
internal fun engineeringColors() = darkColorScheme(
    primary = Forest, onPrimary = Paper, background = Paper, onBackground = Ink,
    surface = White, onSurface = Ink, surfaceVariant = Mint, onSurfaceVariant = Muted,
    outline = Edge, secondary = Green, onSecondary = Paper, error = Red, onError = Paper
)
private val labels = listOf("Дом", "Советник", "Погода", "Эковклад", "Защита")
private val icons = listOf("home", "leaf", "cloud", "sprout", "shield")

@Composable
internal fun ApprovedDesign(openControls: () -> Unit, openStations: () -> Unit, openDemo: () -> Unit = {}) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var live by rememberSaveable { mutableStateOf(false) }
    var map by rememberSaveable { mutableStateOf(false) }
    var house by rememberSaveable { mutableIntStateOf(4) }
    val ledger = rememberLedger()
    var factIndex by rememberSaveable { mutableIntStateOf(0) }
    var read by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    var sent by rememberSaveable { mutableStateOf("") }
    var detail by rememberSaveable { mutableStateOf("") }
    var parentDetail by rememberSaveable { mutableStateOf("") }
    var water by rememberSaveable { mutableStateOf(false) }
    var windFromStation by rememberSaveable { mutableStateOf(false) }
    var weakWind by rememberSaveable { mutableStateOf(false) }
    fun closeDetail() {
        detail = parentDetail
        parentDetail = ""
    }
    fun openDetail(next: String) {
        if (detail == "Карта водоёмов" && next.startsWith("Озеро ")) parentDetail = detail
        val fact = facts.indexOfFirst { it.second == next }
        if (fact >= 0) factIndex = fact
        detail = next
    }
    BackHandler(detail.isNotEmpty() || map || live || tab != 0) {
        when { detail.isNotEmpty() -> closeDetail(); map -> map = false; live -> live = false; else -> tab = 0 }
    }
    MaterialTheme(colorScheme = engineeringColors()) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.fillMaxSize()) {
                Brand(detail.isNotEmpty() || map || live, if (live) "Прибор" else "Демо",
                    { if (detail.isNotEmpty()) closeDetail() else if (map) map = false else live = false },
                    { tab = 0; detail = ""; parentDetail = ""; map = false; live = !live })
                val scroll = key(tab, map, live, detail) { rememberScrollState() }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box((if (tab == 0 && !live && !map && detail.isEmpty()) Modifier else Modifier.widthIn(max = 1000.dp)).fillMaxWidth()) {
                        when {
                            detail.isNotEmpty() -> key(detail) { DetailPanel(detail, ledger, ::closeDetail, ::openDetail) }
                            map -> MapPage(house, { house = it }, ::openDetail)
                            tab == 0 && live -> LiveReadings(openControls)
                            tab == 0 -> Home({ live = true }, openDemo, openStations)
                            tab == 1 -> Advisor(factIndex, { factIndex = (factIndex + 1) % facts.size }, openStations, windFromStation, { windFromStation = it }, weakWind, { weakWind = it }, ::openDetail)
                            tab == 2 -> Weather(water, { water = it }, ::openDetail)
                            tab == 3 -> Contribution(ledger, ::openDetail)
                            else -> Safety(read, { read = true }, { map = true }, message,
                                { message = it }, sent, {
                                    if (message.isNotBlank()) { sent = message.trim(); message = "" }
                                }, openDemo)
                        }
                    }
                }
                Navigation(tab) { detail = ""; parentDetail = ""; tab = it; map = false; if (it != 0) live = false }
            }
        }
    }
}

@Composable
internal fun Label(text: String, size: Int, bold: Boolean = false, color: Color = Ink,
                  modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, lineHeight = (size + 5).sp)
}

@Composable
private fun Brand(back: Boolean, mode: String, onBack: () -> Unit, onMode: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (back) {
            Box(Modifier.size(48.dp).clickable(onClickLabel = "Назад", onClick = onBack),
                contentAlignment = Alignment.Center) { Glyph("back", Modifier.size(19.dp)) }
            Spacer(Modifier.width(6.dp))
        }
        Glyph("logo", Modifier.size(29.dp), Forest)
        Spacer(Modifier.width(7.dp))
        Column(Modifier.weight(1f)) { Label("АэроЩит-ГО", 17, true); Label("Шатурский округ", 10, color = Muted) }
        Box(Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClickLabel = "Переключить демо и прибор", onClick = onMode), contentAlignment = Alignment.Center) {
            Badge(mode)
        }
    }
}

@Composable
private fun Badge(text: String, color: Color = Mint, ink: Color = Ink) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(color).padding(horizontal = 12.dp, vertical = 4.dp)) {
        Label(text, 13, true, ink)
    }
}

@Composable
private fun Navigation(tab: Int, onTab: (Int) -> Unit) {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Edge))
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).background(White).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { index, label ->
            val active = tab == index
            Column(Modifier.weight(1f).heightIn(min = 62.dp).padding(3.dp).clip(RoundedCornerShape(12.dp)).background(if (active) Color(0xFF245B80) else White).semantics { selected = active }
                .clickable(role = Role.Tab) { onTab(index) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Glyph(icons[index], Modifier.size(24.dp), if (active) Forest else Muted, false)
                Spacer(Modifier.height(2.dp))
                Text(label, color = if (active) Ink else Muted, fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Page(title: String, decoration: Boolean = false, subtitle: String? = null,
                 content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        
        Column(Modifier.fillMaxWidth().padding(horizontal = if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 24.dp else 16.dp)) {
            Column(Modifier.padding(start = 8.dp, top = 2.dp, bottom = 8.dp)) {
                Label(title, 22, true)
                if (subtitle != null) Label(subtitle, 16, color = Muted)
            }
            content()
        }
    }
}

@Composable
internal fun Panel(modifier: Modifier = Modifier, color: Color = White, radius: Int = 16,
                  border: Color = Edge, content: @Composable BoxScope.() -> Unit) {
    val shape = RoundedCornerShape(radius.dp)
    Box(modifier.fillMaxWidth().clip(shape).background(color).border(1.dp, border, shape), content = content)
}

@Composable
private fun Home(openLive: () -> Unit, openDemo: () -> Unit, openStations: () -> Unit) =
    Column(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(horizontal=16.dp, vertical=4.dp)) {
        Label("Воздух и дом",22,true)
        Label("Шатура · экологический мониторинг",14,color=Muted)
    }
        BoxWithConstraints(Modifier.fillMaxWidth().height(if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 240.dp else 230.dp)) {
            Image(painterResource(R.drawable.shatura_station), contentDescription = "Фотография Шатурской ГРЭС, предоставленная автором проекта",
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
                Color(0xDD091522), Color(0x08091522), Color(0xE8091522)))))
            Column(Modifier.align(Alignment.TopStart).padding(16.dp)) {
                Label("Мониторинг качества воздуха", 25, true, Color.White)
                Label("Шатурский городской округ", 14, color = Color(0xFFE0EDF5))
            }
            Row(Modifier.align(Alignment.BottomStart).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Badge("ДЕМО", Forest, Paper)
                Badge("Шатурская ГРЭС", Paper, Ink)
            }
        }
    Column(Modifier.fillMaxWidth().padding(horizontal=16.dp)) {
    Spacer(Modifier.height(12.dp))
    val overview: @Composable () -> Unit = {
        Panel(radius=20) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                    Label("Индекс качества воздуха", 16, true, modifier=Modifier.weight(1f))
                    Badge("ДЕМО")
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Label("28", 49, true, Forest)
                        Label("Хорошее", 16, true, Forest)
                    }
                    Column(Modifier.weight(1.7f)) {
                        Label("Условная динамика за 24 часа", 12, color=Muted)
                        Canvas(Modifier.fillMaxWidth().height(80.dp)) {
                            repeat(4) { i -> val y=size.height*i/3; drawLine(Edge, Offset(0f,y),Offset(size.width,y),1.dp.toPx()) }
                            val points=listOf(.32f,.42f,.28f,.47f,.38f,.51f,.69f,.55f,.34f,.45f,.40f)
                            val path=Path()
                            points.forEachIndexed { i,v -> val x=size.width*i/(points.size-1);val y=size.height*(1-v)
                                if(i==0)path.moveTo(x,y) else path.lineTo(x,y) }
                            val area=Path().apply { addPath(path);lineTo(size.width,size.height);lineTo(0f,size.height);close() }
                            drawPath(area,Brush.verticalGradient(listOf(Forest.copy(alpha=.35f),Forest.copy(alpha=.02f))))
                            drawPath(path,Forest,style=Stroke(2.dp.toPx(),cap=androidx.compose.ui.graphics.StrokeCap.Round))
                        }
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                            Label("00:00",10,color=Muted);Label("12:00",10,color=Muted);Label("24:00",10,color=Muted)
                        }
                    }
                }
                Label("Пример показаний · не текущий замер", 13, color=Muted)
                Action("Открыть реальные показания", Modifier.heightIn(min=48.dp), openLive, icon="gauge")
            }
        }
        Spacer(Modifier.height(10.dp))
        Panel(Modifier.clickable(role=Role.Button, onClick=openStations)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
                Glyph("map", Modifier.size(36.dp), Forest)
                Column(Modifier.weight(1f).padding(horizontal=12.dp)) {
                    Label("Станции мониторинга",18,true)
                    Label("24 станции в каталоге · демоданные",13,color=Muted)
                }
                Glyph("chevron",Modifier.size(20.dp),Forest)
            }
        }

    }
    val sensors: @Composable () -> Unit = {
        Label("Основные показатели воздуха", 19, true)
        Label("Учебные значения и условные графики", 13, color=Muted)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Sensor("CO", "0,9", "мг/м³", 0, Modifier.weight(1f))
            Sensor("SO₂", "0,012", "мг/м³", 1, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Sensor("PM2.5", "12,4", "мкг/м³", 2, Modifier.weight(1f))
            Sensor("PM10", "18,4", "мкг/м³", 3, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick=openDemo, modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
            Text("Открыть учебный пульт диспетчера")
        }
    }
    AdaptiveSections(overview, sensors)
        Spacer(Modifier.height(10.dp))
        Panel {
            Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Glyph("fan", Modifier.size(30.dp), Forest)
                    Label("Вентиляция и фильтр",18,true,modifier=Modifier.padding(start=10.dp))
                }
                Inline("wind","Клапан открыт · демо")
                Inline("filter","Фильтр выключен · демо")
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                    Label("Ресурс фильтра",14);Label("68%",16,true,Forest)
                }
                Progress(.68f, Mint)
            }
        }
    }
}

@Composable
private fun AdaptiveSections(first: @Composable () -> Unit, second: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 640.dp) Row(horizontalArrangement=Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f)) { first() }
            Column(Modifier.weight(1f)) { second() }
        } else Column(verticalArrangement=Arrangement.spacedBy(16.dp)) { Column { first() }; Column { second() } }
    }
}

@Composable
private fun Sensor(name: String, value: String, unit: String, graph: Int, modifier: Modifier) {
    Panel(modifier) {
        Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Label(name, 15, true, color=Muted)
            Label(value, 27, true)
            Label(unit, 13, color=Muted)
            Sparkline(graph, Modifier.fillMaxWidth().height(27.dp))
        }
    }
}

@Composable
private fun Inline(icon: String, text: String, size: Int = 14, color: Color = Ink) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Glyph(icon, Modifier.size((size + 6).dp), if (color == Ink) Forest else color)
        Spacer(Modifier.width(7.dp))
        Label(text, size, color = color)
    }
}

@Composable
private fun Advisor(index: Int, refresh: () -> Unit, openStations: () -> Unit, windFromStation: Boolean, setWind: (Boolean) -> Unit, weakWind: Boolean, setWeakWind: (Boolean) -> Unit, onDetail: (String) -> Unit) = Page("Советник", true) {
    Action("Экомониторинг станций", Modifier.height(48.dp), openStations)
    Spacer(Modifier.height(12.dp))
    Panel {
        Column(Modifier.fillMaxWidth()) {
            Image(painterResource(R.drawable.shatura_station), contentDescription="Реальная фотография Шатурской ГРЭС, предоставленная автором", modifier=Modifier.fillMaxWidth().height(if(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=600) 160.dp else 185.dp), contentScale=ContentScale.Crop)
            Column(Modifier.fillMaxWidth().background(White).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Label("Совет по проветриванию",24,true)
                Label("Учебный режим · выберите условия",15)
                androidx.compose.material3.FilterChip(selected=windFromStation,onClick={setWind(!windFromStation)},label={Text("Ветер со стороны ГРЭС")})
                androidx.compose.material3.FilterChip(selected=weakWind,onClick={setWeakWind(!weakWind)},label={Text("Слабый ветер")})
                Label(if(windFromStation||weakWind)"Проверьте качество наружного воздуха перед проветриванием" else "Оцените показания наружного воздуха перед открытием окна",20,true,Forest)
                Label(if(windFromStation||weakWind)"В учебном сценарии условия могут способствовать накоплению или переносу загрязнений. При подтверждённом загрязнении отложите проветривание." else "Направление ветра само по себе не подтверждает безопасность. Учитывайте фактические измерения и официальные предупреждения.",16)
                Label("Реальные данные о ветре и наружных частицах не подключены.",13)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Panel {
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
            val fact=facts[index % facts.size]
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                Inline("leaf","Эко-факт",20,Forest)
                Label("${index % facts.size + 1} из ${facts.size}",14)
            }
            AdvisorFactArt(index % facts.size,Modifier.fillMaxWidth().height(150.dp))
            Label(fact.second,23,true)
            Label(fact.third,18)
            TextButton(onClick={onDetail(fact.second)},modifier=Modifier.fillMaxWidth()){Text("Подробнее о факте")}
            Action("Следующий факт",Modifier.height(52.dp),refresh)
        }
    }
}

@Composable
private fun Fact(art: String, title: String, description: String, onDetail: (String) -> Unit) {
    Panel(Modifier.height(if (art == "pm") 101.dp else 107.dp).clickable { onDetail(title) }) {
        Row(Modifier.fillMaxSize().padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(103.dp, 80.dp), contentAlignment = Alignment.BottomCenter) {
                Illustration(art, Modifier.fillMaxSize())
                if (art == "pm") Label("PM2.5", 13, true, Forest, Modifier.padding(bottom = 14.dp))
            }
            Spacer(Modifier.height(67.dp).width(1.dp).background(Edge))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Label(title, 16, true)
                Spacer(Modifier.height(5.dp))
                Label(description, 13, color = Muted)
            }
            Glyph("chevron", Modifier.align(Alignment.Top).padding(top = 15.dp).size(15.dp))
        }
    }
}

@Composable
private fun Weather(water: Boolean, setWater: (Boolean) -> Unit, onDetail: (String) -> Unit) = Page("Погода и вода", false, "Шатура · водоёмы Мещёры") {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
        listOf(false to "Погода",true to "Водоёмы").forEach { (value,title) ->
            if(water==value) Button(onClick={setWater(value)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(title)}
            else OutlinedButton(onClick={setWater(value)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(title)}
        }
    }
    Spacer(Modifier.height(12.dp))
    if(!water) {
        val forecast: @Composable ()->Unit = {
            Panel(radius=22) {
                Column(Modifier.fillMaxWidth().padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Inline("pin","Шатура",18)
                        Spacer(Modifier.weight(1f));Badge("Демо")
                    }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Glyph("weather",Modifier.size(64.dp),Forest)
                        Spacer(Modifier.width(14.dp));Label("−3 °C",42,true)
                    }
                    Label("Учебный пример, не прогноз",14,color=Muted)
                    Inline("wind","СЗ · 1 м/с",16)
                    Inline("gauge","756 мм рт. ст.",16)
                }
            }
        }
        val conditions: @Composable ()->Unit = {
            Panel(Modifier.clickable(role=Role.Button){onDetail("Риск НМУ")}, color=Color(0xFF30291F),border=Color(0xFF785B32)) {
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Label("Риск НМУ",20,true,Color(0xFFFFCC80))
                    Label("Слабый ветер · учебная ситуация",15)
                    Label("Подробнее →",14,true,Forest)
                }
            }
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.clickable(role=Role.Button){setWater(true)}) {
                Column {
                    ReferenceArt("lake",Modifier.fillMaxWidth().aspectRatio(2.29f),"Иллюстрация водоёма")
                    Column(Modifier.padding(16.dp)) {
                        Label("Водоёмы округа",21,true)
                        Label("Каталог озёр и карта",15,color=Muted)
                    }
                }
            }
        }
        AdaptiveSections(forecast,conditions)
    } else {
        Panel(Modifier.clickable(role=Role.Button){onDetail("Озеро Святое · Шатурская")}) {
            Column {
                ReferenceArt("lake", Modifier.fillMaxWidth().heightIn(max=270.dp).aspectRatio(2.29f),"Условная иллюстрация озера")
                Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Label("Озеро Святое",24,true)
                    Label("Температура и качество воды: нет замера",15,color=Muted)
                    Label("Открыть карточку →",14,true,Forest)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Action("Карта водоёмов",Modifier.heightIn(min=48.dp),{onDetail("Карта водоёмов")},icon="map")
        Spacer(Modifier.height(12.dp))
        LakeCatalog(onDetail)
    }
}

@Composable
private fun Contribution(ledger: Ledger, onDetail: (String) -> Unit) = Page("Мой эковклад", false,
    "Личный учёт вторсырья") {
    val caps: @Composable () -> Unit = {
        Panel(color=Mint, border=Mint, radius=22) {
            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                Illustration("jar", Modifier.size(184.dp))
                Label("Крышки", 17, true)
                Label(ledger.total("Крышки").toInt().toString()+" шт.", 36, true, Forest)
                Spacer(Modifier.height(8.dp))
                Action("Добавить крышки", Modifier.heightIn(min=48.dp), { onDetail("Крышки") }, icon="leaf")
            }
        }
    }
    val other: @Composable () -> Unit = {
        Label("Ваши материалы", 20, true)
        Spacer(Modifier.height(8.dp))
        MaterialSummary("bottle", "ПЭТ-бутылки", ledger.total("ПЭТ-бутылки").toInt().toString()+" шт.",
            "0,33 / 0,5 / 1 / 1,5 / 2 / 5 л", onDetail)
        Spacer(Modifier.height(8.dp))
        val paper=ledger.total("Бумага","кг")+ledger.total("Бумага","листы A4")*0.0049896
        MaterialSummary("paper","Бумага",String.format(java.util.Locale("ru"),"%.2f кг",paper),
            "Килограммы и листы A4",onDetail)
        Spacer(Modifier.height(8.dp))
        MaterialSummary("battery","Батарейки",ledger.total("Батарейки").toInt().toString()+" шт.",
            "AA, AAA, Крона и другие",onDetail)
        Spacer(Modifier.height(12.dp))
        Rows(listOf("pin" to "Пункты приёма", "clock" to "История сдачи", "leaf" to "Статистика"), onDetail)
    }
    AdaptiveSections(caps,other)
}

@Composable
private fun MaterialSummary(icon:String, title:String, count:String, note:String, onDetail:(String)->Unit) {
    Panel(Modifier.clickable(role=Role.Button, onClickLabel="Открыть "+title){onDetail(title)}) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Mint),contentAlignment=Alignment.Center){
                Glyph(icon,Modifier.size(25.dp),Forest)
            }
            Column(Modifier.weight(1f).padding(horizontal=10.dp)) {
                Label(title,16,true)
                Label(note,12,color=Muted)
            }
            Column(horizontalAlignment=Alignment.End) {
                Label(count,18,true,Forest)
                Glyph("chevron",Modifier.size(16.dp),Forest)
            }
        }
    }
}

@Composable
private fun Progress(fraction: Float, track: Color) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)).background(track)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight()
            .clip(RoundedCornerShape(8.dp)).background(Brush.horizontalGradient(listOf(Forest, Color(0xFF329CE8)))))
    }
}

@Composable
private fun Rows(items: List<Pair<String, String>>, onSelect: (String) -> Unit) {
    Panel(radius = 13) {
        Column {
            items.forEachIndexed { index, (icon, text) ->
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { onSelect(text) }.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Glyph(icon, Modifier.size(25.dp), Forest)
                    Label(text, 15, modifier = Modifier.weight(1f).padding(start = 13.dp))
                    Glyph("chevron", Modifier.size(15.dp))
                }
                if (index < items.lastIndex) Spacer(Modifier.fillMaxWidth().height(1.dp).background(Edge))
            }
        }
    }
}

@Composable
internal fun Action(text: String, modifier: Modifier = Modifier, onClick: () -> Unit,
                   color: Color = Forest, size: Int = 16, icon: String? = null) {
    Button(onClick=onClick, modifier=modifier.fillMaxWidth().heightIn(min=48.dp),
        shape=RoundedCornerShape(14.dp), colors=ButtonDefaults.buttonColors(containerColor=color, contentColor=if(color==Forest) Paper else Color.White),
        contentPadding=PaddingValues(horizontal=14.dp,vertical=8.dp)) {
        if(icon!=null){ Glyph(icon,Modifier.size(22.dp),if(color==Forest) Paper else Color.White);Spacer(Modifier.width(8.dp)) }
        Text(text, fontSize=size.sp, fontWeight=FontWeight.Bold, textAlign=TextAlign.Center)
    }
}

@Composable
private fun Safety(read: Boolean, onRead: () -> Unit, openMap: () -> Unit,
                   message: String, onMessage: (String) -> Unit, sent: String, onSend: () -> Unit, openDemo: () -> Unit) =
    Page("Моя безопасность", false, "Учебный режим · не реальное оповещение") {
        Action("Пульт диспетчера и телефон жителя", Modifier.heightIn(min=52.dp), openDemo)
        Spacer(Modifier.height(12.dp))
        Panel(Modifier.heightIn(min=158.dp), Color(0xFF39252D), border = Color(0xFF85515A)) {
            Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Glyph("alarm", Modifier.padding(top = 7.dp).size(43.dp), Red)
                    Column(Modifier.weight(1f).padding(start = 12.dp, top = 2.dp)) {
                        Label("Учебное оповещение", 15, true, Red)
                        Spacer(Modifier.height(3.dp))
                        Label("Угроза БПЛА", 25, true, Red)
                        Spacer(Modifier.height(5.dp))
                        Label("Источник: диспетчер", 13, color = Muted)
                    }
                    Label("14:26", 12, color = Muted)
                }
                Button(onClick=onRead, enabled=!read, modifier=Modifier.fillMaxWidth().heightIn(min=48.dp), colors=ButtonDefaults.buttonColors(containerColor=Red,contentColor=Paper)) { Text(if (read) "Прочитано" else "Я прочитал(а)") }
            }
        }
        Spacer(Modifier.height(10.dp))
        Rows(listOf("map" to "Карта домов")) { openMap() }
        Spacer(Modifier.height(10.dp))
        Panel {
            Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(38)
                    Column(Modifier.padding(start = 11.dp)) {
                        Label("Сотрудник станции", 16, true)
                        Label("Демо-чат", 12, color = Muted)
                    }
                }
                if (read) {
                    Bubble("Получила оповещение", true, Modifier.align(Alignment.End))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(26)
                        Spacer(Modifier.width(8.dp))
                        Bubble("Вижу ваше подтверждение", false)
                    }
                } else Label("Пример переписки появится после подтверждения.",13,color=Muted)
                if (sent.isNotEmpty()) Bubble(sent, true, Modifier.align(Alignment.End))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(message, { onMessage(it.take(500)) }, Modifier.weight(1f).heightIn(min = 34.dp),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Ink, fontSize = 13.sp),
                        decorationBox = { inner ->
                            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Paper)
                                .border(1.dp, Edge, RoundedCornerShape(50)).padding(horizontal = 11.dp, vertical = 8.dp)) {
                                if (message.isEmpty()) Label("Написать сообщение", 13, color = Muted)
                                inner()
                            }
                        })
                    Spacer(Modifier.width(7.dp))
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(50)).background(Forest)
                        .clickable(role = Role.Button, onClickLabel = "Отправить", onClick = onSend),
                        contentAlignment = Alignment.Center) { Glyph("send", Modifier.size(20.dp), Paper) }
                }
            }
        }
    }

@Composable
private fun Avatar(size: Int) {
    Box(Modifier.size(size.dp).clip(RoundedCornerShape(50)).background(Mint),
        contentAlignment = Alignment.Center) { Glyph("headset", Modifier.size((size * .72).dp), Forest) }
}

@Composable
private fun Bubble(text: String, outgoing: Boolean, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(15.dp)).background(if (outgoing) Mint else Paper)
        .padding(horizontal = 11.dp, vertical = 6.dp)) {
        Label(text, 14)
        Label("Демо · локально", 10,
            color = if (outgoing) Forest else Muted,
            modifier = Modifier.align(if (outgoing) Alignment.End else Alignment.Start))
    }
}

@Composable
private fun RealMapAddresses() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val addresses = listOf("ул. Войкова, 10", "ул. Войкова, 13/4", "ул. Войкова, 20/5")
    Panel {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement=Arrangement.spacedBy(6.dp)) {
            Label("Дома района · Яндекс Карты", 18, true)
            Label("Публичные адреса. Датчики и квартиры не привязаны к этим домам; карта открывается онлайн.", 12, color=Muted)
            addresses.forEach { address ->
                OutlinedButton(onClick={
                    val url="https://yandex.ru/maps/?text="+android.net.Uri.encode("Московская область, Шатура, "+address)
                    try { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))) }
                    catch (_: android.content.ActivityNotFoundException) { android.widget.Toast.makeText(context,"Нет приложения для открытия карты",android.widget.Toast.LENGTH_SHORT).show() }
                }, modifier=Modifier.fillMaxWidth()) { Text(address) }
            }
        }
    }
}

@Composable
private fun MapPage(house: Int, select: (Int) -> Unit, detail: (String) -> Unit) = Page("Карта домов") {
    RealMapAddresses()
    Spacer(Modifier.height(10.dp))
    Label("Учебная схема домов",16,true)
    Panel(Modifier.height(274.dp), Color(0xFFBDD48E)) {
        Illustration("district", Modifier.fillMaxSize())
        Box(Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(20.dp))
            .background(White).padding(horizontal = 9.dp, vertical = 5.dp)) {
            Inline("layers", "Схема района", 12)
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            listOf(Triple(2, 70, 53), Triple(3, 246, 78), Triple(4, 179, 139)).forEach { (id, x, y) ->
                Box(Modifier.offset(maxWidth * (x / 338f), y.dp).size(38.dp, 52.dp)
                    .clickable(onClickLabel = "Дом " + id) { select(id) }, contentAlignment = Alignment.TopCenter) {
                    Glyph("marker", Modifier.fillMaxSize(), Forest, house == id)
                    Label(id.toString(), 20, true, if (house == id) Paper else Color(0xFF173344), Modifier.padding(top = 7.dp))
                }
            }
        }
    }
    Spacer(Modifier.height(11.dp))
    HousePicker(house, { id -> select(id); detail("Дом " + id) })
    Spacer(Modifier.height(9.dp))
    Panel(Modifier.height(73.dp).clickable { detail("Дом " + house) }) {
        Column(Modifier.align(Alignment.CenterStart).padding(start = 17.dp)) {
            Label("Дом " + house, 23, true)
            Spacer(Modifier.height(5.dp))
            Inline("particles", "Демо · перечень квартир", 15)
        }
        Glyph("chevron", Modifier.align(Alignment.CenterEnd).padding(end = 14.dp).size(20.dp), Forest)
    }
    Spacer(Modifier.height(11.dp))
    Action("Сообщить о запахе или золе", Modifier.height(45.dp),
        { detail("Сообщить о запахе или золе") }, icon = "leaf")
}

