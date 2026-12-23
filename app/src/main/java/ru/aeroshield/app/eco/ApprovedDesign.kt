package ru.aeroshield.app.eco

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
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

internal val Paper = Color(0xFFF7F5E9)
internal val Ink = Color(0xFF183127)
internal val Forest = Color(0xFF235B35)
internal val Green = Color(0xFF17822C)
internal val Mint = Color(0xFFE1E6C9)
private val White = Color(0xFFFFFCF2)
private val Edge = Color(0xFFDCE6D9)
private val Muted = Color(0xFF525C54)
private val Red = Color(0xFFB91F20)
private val labels = listOf("Дом", "Советник", "Погода", "Эковклад", "Защита")
private val icons = listOf("home", "leaf", "cloud", "sprout", "shield")

@Composable
internal fun ApprovedDesign(openControls: () -> Unit, openStations: () -> Unit) {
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
    LaunchedEffect(tab, detail, factIndex) { if(tab == 1 && detail.isEmpty()) { kotlinx.coroutines.delay(20000); factIndex = (factIndex + 1) % facts.size } }
    BackHandler(detail.isNotEmpty() || map || live || tab != 0) {
        when { detail.isNotEmpty() -> detail = ""; map -> map = false; live -> live = false; else -> tab = 0 }
    }
    MaterialTheme(colorScheme = lightColorScheme(primary = Forest, background = Paper)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Paper), contentAlignment = Alignment.TopCenter) {
            val width = maxWidth.value
            val density = LocalDensity.current
            Box(Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale)) {
                    Column(Modifier.fillMaxSize()) {
                        Brand(detail.isNotEmpty() || map || live, if (live) "Прибор" else "Демо",
                            { if (detail.isNotEmpty()) detail = "" else if (map) map = false else live = false },
                            { tab = 0; map = false; live = !live })
                        val scroll = key(tab, map, live, detail) { rememberScrollState() }
                        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(bottom = 8.dp)) {
                            when {
                                detail.isNotEmpty() -> DetailPanel(detail, ledger, { detail = "" }, { detail = it })
                                map -> MapPage(house, { house = it }) { detail = it }
                                tab == 0 && live -> LiveReadings(openControls)
                                tab == 0 -> Home()
                                tab == 1 -> Advisor(factIndex, { factIndex = (factIndex + 1) % facts.size }, openStations) { detail = it }
                                tab == 2 -> Weather { detail = it }
                                tab == 3 -> Contribution(ledger.total("Крышки").toInt(), { detail = "Крышки" }) { detail = it }
                                else -> Safety(read, { read = true }, { map = true }, message,
                                    { message = it }, sent, {
                                        if (message.isNotBlank()) {
                                            sent = message.trim()
                                            message = ""
                                        }
                                    })
                            }
                        }
                        Navigation(tab) { detail = ""; tab = it; map = false; if (it != 0) live = false }
                    }

                }
            }
        }
    }
}

@Composable
internal fun Label(text: String, size: Int, bold: Boolean = false, color: Color = Ink,
                  modifier: Modifier = Modifier) {
    Text(text, modifier, color = color, fontSize = (size + if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 2 else 0).sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, lineHeight = (size + if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 6 else 3).sp)
}

@Composable
private fun Brand(back: Boolean, mode: String, onBack: () -> Unit, onMode: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(57.dp).padding(horizontal = 19.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (back) {
            Box(Modifier.size(30.dp).clickable(onClickLabel = "Назад", onClick = onBack),
                contentAlignment = Alignment.Center) { Glyph("back", Modifier.size(19.dp)) }
            Spacer(Modifier.width(6.dp))
        }
        Glyph("logo", Modifier.size(39.dp), Forest)
        Spacer(Modifier.width(7.dp))
        Label("АэроЩит-ГО", 20, true, modifier = Modifier.weight(1f))
        Box(Modifier.clickable(role = Role.Button, onClickLabel = "Переключить демо и прибор", onClick = onMode)) {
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
    Row(Modifier.fillMaxWidth().height(64.dp).background(White).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { index, label ->
            val active = tab == index
            Column(Modifier.weight(1f).fillMaxHeight().padding(3.dp).clip(RoundedCornerShape(12.dp)).background(if (active) Mint else White).semantics { selected = active }
                .clickable(role = Role.Tab) { onTab(index) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Glyph(icons[index], Modifier.size(24.dp), if (active) Green else Ink, active)
                Spacer(Modifier.height(2.dp))
                Text(label, color = if (active) Green else Ink, fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun Page(title: String, decoration: Boolean = false, subtitle: String? = null,
                 content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        if (decoration) Illustration("branch", Modifier.align(Alignment.TopEnd).size(112.dp, 72.dp))
        Column(Modifier.padding(horizontal = if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 20.dp else 11.dp)) {
            Column(Modifier.padding(start = 8.dp, top = 2.dp, bottom = 13.dp)) {
                Label(title, 28, true)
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
private fun Home() = Page("Качество воздуха сейчас", true, "Шатура и окрестности · Демо") {
    Panel(Modifier.height(126.dp)) {
        ReferenceArt("lake", Modifier.align(Alignment.CenterEnd).size(130.dp, 126.dp))
        Row(Modifier.fillMaxSize().padding(start = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
                Illustration("ring", Modifier.fillMaxSize())
                Label("28", 43, true)
            }
            Spacer(Modifier.width(14.dp))
            Spacer(Modifier.height(62.dp).width(1.dp).background(Color(0xFFB9CBC0)))
            Column(Modifier.weight(1f).background(White.copy(alpha = .88f)).padding(8.dp)) { Label("Хорошее", 20, true); Label("Демонстрационный индекс", 13) }
        }
    }
    Spacer(Modifier.height(9.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Sensor("CO", "0,9", "мг/м³", 0, Modifier.weight(1f))
        Sensor("SO₂", "0,012", "мг/м³", 1, Modifier.weight(1f))
    }
    Spacer(Modifier.height(7.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Sensor("PM2.5", "12,4", "мкг/м³", 2, Modifier.weight(1f))
        Sensor("PM10", "18,4", "мкг/м³", 3, Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    Panel(Modifier.height(84.dp)) {
        Row(Modifier.fillMaxSize().padding(horizontal = 11.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(49.dp).clip(RoundedCornerShape(9.dp)).background(Mint),
                contentAlignment = Alignment.Center) { Glyph("fan", Modifier.size(37.dp), Green) }
            Column(Modifier.weight(1f).padding(start = 11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Label("Вентиляция и фильтр", 15, true)
                Inline("wind", "Клапан открыт", 12, Green)
                Inline("filter", "Фильтр выключен", 12, Muted)
            }
            Spacer(Modifier.width(1.dp).height(49.dp).background(Edge))
            Column(Modifier.width(76.dp).padding(start = 13.dp)) {
                Label("Ресурс", 11, color = Muted)
                Label("68%", 20, true, Green)
                Spacer(Modifier.height(4.dp))
                Progress(.68f, Color(0xFFD7DDDC))
            }
        }
    }
}

@Composable
private fun Sensor(name: String, value: String, unit: String, graph: Int, modifier: Modifier) {
    Box(modifier.height(94.dp)) {
        Panel(Modifier.fillMaxHeight()) {
            Column(Modifier.fillMaxSize().padding(horizontal = 15.dp, vertical = 8.dp)) {
                Label(name, 16, true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Label(value, 24, true)
                    Spacer(Modifier.width(5.dp))
                    Label(unit, 13)
                }
                Spacer(Modifier.weight(1f))
                Sparkline(graph, Modifier.fillMaxWidth().height(24.dp))
            }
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
private fun Advisor(index: Int, refresh: () -> Unit, openStations: () -> Unit, onDetail: (String) -> Unit) = Page("Советник", true) {
    Action("Экомониторинг станций", Modifier.height(48.dp), openStations)
    Spacer(Modifier.height(12.dp))
    var windFromStation by rememberSaveable { mutableStateOf(false) }
    var weakWind by rememberSaveable { mutableStateOf(false) }
    Panel {
        Column(Modifier.fillMaxWidth()) {
            AdvisorLandscape(Modifier.fillMaxWidth().aspectRatio(1.65f))
            Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
                Label("Совет по проветриванию",24,true)
                Label("Учебный режим · выберите условия",15)
                androidx.compose.material3.FilterChip(selected=windFromStation,onClick={windFromStation=!windFromStation},label={Text("Ветер со стороны ГРЭС")})
                androidx.compose.material3.FilterChip(selected=weakWind,onClick={weakWind=!weakWind},label={Text("Слабый ветер")})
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
            Label(factDetails(fact.second),16)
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
private fun Weather(onDetail: (String) -> Unit) {
    Box {
        Page("Погода и вода", true) {
            Panel(Modifier.height(139.dp)) {
                Column(Modifier.fillMaxSize().padding(horizontal = 17.dp, vertical = 9.dp)) {
                    Inline("pin", "Шатура", 17)
                    Row(Modifier.padding(start = 15.dp).weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Glyph("weather", Modifier.size(68.dp, 55.dp))
                        Spacer(Modifier.width(12.dp))
                        Label("−3 °C", 44, true)
                        Label(" Демо", 12)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Inline("wind", "СЗ · 1 м/с", 15)
                        Spacer(Modifier.height(20.dp).width(1.dp).background(Edge))
                        Inline("gauge", "756 мм рт. ст.", 15)
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
            Panel(Modifier.height(65.dp).clickable { onDetail("Риск НМУ") }, Color(0xFFFFF1D2), border = Color(0xFFF3DDA9)) {
                Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).clip(RoundedCornerShape(50)).background(Color(0xFFFFDF8D)),
                        contentAlignment = Alignment.Center) { Glyph("leaf", Modifier.size(26.dp), Color(0xFF735307)) }
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Label("Риск НМУ", 19, true, Color(0xFF513607))
                        Label("Слабый ветер", 15)
                    }
                    Glyph("chevron", Modifier.size(20.dp), Forest)
                }
            }
            Spacer(Modifier.height(10.dp))
            Panel(Modifier.clickable { onDetail("Озеро Святое · Шатурская") }) {
                Column(Modifier.fillMaxWidth()) {
                    ReferenceArt("lake", Modifier.fillMaxWidth().aspectRatio(2.29f), "Иллюстрация водоёма")
                    Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                        Label("Озеро Святое", 25, true)
                        Label("Шатурская группа озёр. Открыть карточку водоёма, описание и карту.", 17)
                        Inline("waves", "Температура: нет замера", 16)
                        Badge("Нет измерений")
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Label("Водоёмы округа", 21, true)
            Action("Карта водоёмов", Modifier.height(42.dp), { onDetail("Карта водоёмов") })
            LakeCatalog(onDetail)

        }
    }
}

@Composable
private fun Contribution(caps: Int, add: () -> Unit, onDetail: (String) -> Unit) = Page("Мой эковклад") {
    Label("Учитывайте сданные вторичные ресурсы и свой вклад в чистую среду", 15)
    Panel(Modifier.padding(top = 12.dp)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Illustration("jar", Modifier.size(230.dp))
            Label("Крышки", 21, true)
            Label(caps.toString() + " шт.", 34, true, Forest)
            Action("Добавить крышки", Modifier.height(48.dp), add, icon = "leaf")
        }
    }
    Label("Другие материалы", 18, true, modifier = Modifier.padding(start = 5.dp, top = 10.dp, bottom = 7.dp))
    Rows(listOf("bottle" to "ПЭТ-бутылки", "paper" to "Бумага", "battery" to "Батарейки"), onDetail)
    Spacer(Modifier.height(12.dp))
    Rows(listOf("pin" to "Пункты приёма", "clock" to "История сдачи", "leaf" to "Статистика"), onDetail)
}

@Composable
private fun Progress(fraction: Float, track: Color) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)).background(track)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight()
            .clip(RoundedCornerShape(8.dp)).background(Brush.horizontalGradient(listOf(Forest, Color(0xFF4FB745)))))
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
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(color)
        .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Glyph(icon, Modifier.size(22.dp), White)
            Spacer(Modifier.width(9.dp))
        }
        Label(text, size, true, White)
    }
}

@Composable
private fun Safety(read: Boolean, onRead: () -> Unit, openMap: () -> Unit,
                   message: String, onMessage: (String) -> Unit, sent: String, onSend: () -> Unit) =
    Page("Моя безопасность") {
        Panel(Modifier.height(158.dp), Color(0xFFFFE2DE), border = Color(0xFFF1B6B1)) {
            Column(Modifier.fillMaxSize().padding(14.dp)) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.Top) {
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
                Action(if (read) "Прочитано" else "Я прочитал(а)", Modifier.height(37.dp), onRead, Red)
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
                Bubble("Получила оповещение", true, Modifier.align(Alignment.End))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(26)
                    Spacer(Modifier.width(8.dp))
                    Bubble("Вижу ваше подтверждение", false)
                }
                if (sent.isNotEmpty()) Bubble(sent, true, Modifier.align(Alignment.End))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(message, onMessage, Modifier.weight(1f).heightIn(min = 34.dp),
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
                    Box(Modifier.size(36.dp).clip(RoundedCornerShape(50)).background(Color(0xFF358B4C))
                        .clickable(role = Role.Button, onClickLabel = "Отправить", onClick = onSend),
                        contentAlignment = Alignment.Center) { Glyph("send", Modifier.size(20.dp), White) }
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
        Label(if (outgoing) "14:26 ✓✓" else "14:26", 10,
            color = if (outgoing) Forest else Muted,
            modifier = Modifier.align(if (outgoing) Alignment.End else Alignment.Start))
    }
}

@Composable
private fun MapPage(house: Int, select: (Int) -> Unit, detail: (String) -> Unit) = Page("Карта домов") {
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
                    Label(id.toString(), 20, true, if (house == id) White else Forest, Modifier.padding(top = 7.dp))
                }
            }
        }
    }
    Spacer(Modifier.height(11.dp))
    HousePicker(house, select)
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
