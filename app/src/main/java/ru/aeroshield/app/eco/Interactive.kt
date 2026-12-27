package ru.aeroshield.app.eco
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date
import kotlin.random.Random

internal val facts = listOf(
 Triple("pm","Что такое PM2.5?","Мелкие частицы могут проникать глубоко в дыхательные пути."),
 Triple("caps","Как подготовить крышки к сдаче","Промыть, высушить и собрать отдельно."),
 Triple("lake","Озёра Мещёры","Забирайте мусор после отдыха и не выливайте бытовую химию в водоёмы."),
 Triple("window","Экономия энергии","Выключайте освещение и неиспользуемую технику."),
 Triple("caps","Раздельный сбор бумаги","Не смешивайте чистую макулатуру с жирной упаковкой."),
 Triple("pm","Батарейки","Храните использованные элементы отдельно и сдавайте в специализированный пункт.")
)
internal fun factDetails(title:String):String = when(title){
 "Что такое PM2.5?" -> "Размер этих частиц не превышает 2,5 мкм. Они могут образовываться при горении топлива и переноситься ветром. При повышенных концентрациях ориентируйтесь на измерения и официальные рекомендации."
 "Как подготовить крышки к сдаче" -> "Отделите крышки от бутылок, удалите загрязнения и высушите. Уточните, какие виды полимеров принимает выбранный пункт."
 "Озёра Мещёры" -> "Водоёмы поддерживают местное биоразнообразие. Не оставляйте отходы на берегах, не мойте транспорт у воды и не повреждайте прибрежную растительность."
 "Экономия энергии" -> "Отключайте приборы, которыми не пользуетесь, выбирайте энергоэффективное освещение. Снижение потребления электричества помогает уменьшить потребность в выработке энергии."
 "Раздельный сбор бумаги" -> "Сухую чистую бумагу собирайте отдельно от пищевых отходов. Переработка волокна позволяет частично заменить первичное сырьё."
 else -> "Не разбирайте использованные элементы питания. Храните их отдельно от бытовых отходов и передавайте в специализированные пункты."
}
internal val lakeGroups = linkedMapOf(
 "Шатурская" to "Святое,Муромское,Белое,Чёрное (Торбеево),Чёрное",
 "Бордуковско-Власовская" to "Белое,Власовское,Лемешинское,Соколье,Чёрное,Ярмолы",
 "Ивановско-Туголесская" to "Великое,Глубокое,Долгое,Линево,Миловское,Свиношное",
 "Мишеронская" to "Кендур,Лихое",
 "Пышлицкая" to "Белое,Валдево,Дубовое,Илмес,Лихарево,Мелдево,Круглое,Святое (Филисовский плес),Святое",
 "Радовицкая" to "Сыльма",
 "Рошальская" to "Озерецкое,Пиявочное,Смердячье,Юбилейное",
 "Тельминская" to "Сереброво,Тельминское,Филинское",
 "Черустинско-Туголесская" to "Воймега,Карасово,Удебное")
@Composable internal fun LakeCatalog(open:(String)->Unit) {
 var query by rememberSaveable { mutableStateOf("") }
 OutlinedTextField(query,{query=it},label={Text("Поиск озера")},modifier=Modifier.fillMaxWidth(),singleLine=true)
 lakeGroups.forEach { (group,names) ->
 val filtered=names.split(",").filter{it.contains(query,true)||group.contains(query,true)}
 if(filtered.isNotEmpty()){Label(group,16,true);filtered.forEach{name->TextButton(onClick={open("Озеро "+name+" · "+group)}){Text(name)}}}
 }
 Label("Именованные озёра генплана; не полный реестр 397 водоёмов.",12)
}
internal data class Entry(val category:String,val item:String,val delta:Double,val at:Long)
internal class Ledger(context:Context) {
 private val prefs=context.getSharedPreferences("eco_ledger",Context.MODE_PRIVATE)
 val entries=mutableStateListOf<Entry>()
 init { runCatching { val a=JSONArray(prefs.getString("entries","[]")); for(i in 0 until a.length()){val o=a.getJSONObject(i);entries.add(Entry(o.getString("c"),o.getString("i"),o.getDouble("d"),o.getLong("t"))) } } }
 fun total(category:String,item:String?=null)=entries.filter{it.category==category&&(item==null||it.item==item)}.sumOf{it.delta}
 fun change(category:String,item:String,delta:Double) = changeBatch(category,mapOf(item to delta))
 fun changeBatch(category:String,deltas:Map<String,Double>){
 if(deltas.any{(item,delta)->!delta.isFinite()||total(category,item)+delta<0})return
 val now=System.currentTimeMillis()
 deltas.filterValues{it!=0.0}.forEach{(item,delta)->entries.add(Entry(category,item,delta,now))}
 val a=JSONArray();entries.forEach{a.put(JSONObject().put("c",it.category).put("i",it.item).put("d",it.delta).put("t",it.at))}
 prefs.edit().putString("entries",a.toString()).apply()
 }
}
@Composable internal fun rememberLedger():Ledger { val c=LocalContext.current;return remember(c){Ledger(c)} }
private val materials=linkedMapOf("Крышки" to listOf("шт."),"ПЭТ-бутылки" to listOf("0,33 л","0,5 л","1 л","1,5 л","2 л","5 л"),"Бумага" to listOf("кг","листы A4"),"Батарейки" to listOf("AA","AAA","Крона","Другие"))
private fun fmt(n:Double)=String.format(java.util.Locale("ru"),"%.2f",n).trimEnd('0').trimEnd(',')
@Composable private fun Counter(ledger:Ledger,category:String,item:String){
 val total=ledger.total(category,item)
 var input by rememberSaveable(category,item){mutableStateOf(fmt(total))}
 var saved by rememberSaveable(category,item){mutableStateOf(false)}
 val amount=input.replace(',','.').toDoubleOrNull()?.takeIf{it.isFinite()&&it>=0&&it<=100000&&(item=="кг"||it%1==0.0)}
 fun update(n:Double){input=fmt(n.coerceIn(0.0,100000.0));saved=false}
 Panel {
  Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Label(item,18,true)
   Label("Сохранено: "+fmt(total),14,color=Forest)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
    FilledTonalButton(onClick={update((amount?:total)-1)},enabled=(amount?:total)>0,modifier=Modifier.size(48.dp),contentPadding=PaddingValues(0.dp)){Text("−")}
    OutlinedTextField(input,{input=it.take(10);saved=false},modifier=Modifier.weight(1f),label={Text("Количество")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=if(item=="кг")KeyboardType.Decimal else KeyboardType.Number),isError=amount==null)
    FilledTonalButton(onClick={update((amount?:total)+1)},enabled=(amount?:total)<100000,modifier=Modifier.size(48.dp),contentPadding=PaddingValues(0.dp)){Text("+")}
   }
   Button(onClick={amount?.let{ledger.change(category,item,it-total);input=fmt(it);saved=true}},enabled=amount!=null&&amount!=total,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("Сохранить количество")}
   if(saved) Label("Количество сохранено",14,true,Forest)
   if(amount==null) Label("Введите неотрицательное количество до 100 000.",13,color=androidx.compose.ui.graphics.Color(0xFFB91F20))
  }
 }
 if(category=="Бумага"){
 val savedKg=ledger.total("Бумага","кг")+ledger.total("Бумага","листы A4")*0.0049896
 val pendingKg=((amount?:total)-total)*(if(item=="кг")1.0 else 0.0049896)
 PaperImpact(savedKg,pendingKg)
 }
}

@Composable private fun BottleTable(ledger:Ledger){
 val sizes=materials.getValue("ПЭТ-бутылки")
 var values by rememberSaveable { mutableStateOf(ArrayList(sizes.map{ledger.total("ПЭТ-бутылки",it).toInt().toString()})) }
 var saved by rememberSaveable { mutableStateOf(false) }
 fun set(i:Int,v:String){values=ArrayList(values).apply{this[i]=v};saved=false}
 val valid=values.all{it.toIntOrNull()?.let{n->n in 0..100000}==true}
 val count=values.sumOf{it.toIntOrNull()?:0}
 val capacity=values.mapIndexed{i,v->(v.toIntOrNull()?:0)*listOf(.33,.5,1.0,1.5,2.0,5.0)[i]}.sum()
 val weights=listOf(12,18,28,35,45,95)
 val raw=values.mapIndexed{i,v->(v.toIntOrNull()?:0)*weights[i]}.sum()
 val printable=raw*.90

 Panel {
 Column(Modifier.fillMaxWidth().padding(10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
 Label("Количество по объёмам",20,true)
 Label("Всего: "+count+" шт.",30,true,Forest)
 Label("Суммарная вместимость: "+fmt(capacity)+" л",14)
 Label("Объём бутылки          Количество",15,true)
 HorizontalDivider()
 sizes.forEachIndexed{i,item->
 Row(Modifier.fillMaxWidth().heightIn(min=66.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
 BottleArt(i,Modifier.width(32.dp).height(58.dp))
 Label(item,15,true,modifier=Modifier.weight(1f).padding(start=4.dp))
 FilledTonalButton(onClick={set(i,((values[i].toIntOrNull()?:0)-1).coerceAtLeast(0).toString())},enabled=(values[i].toIntOrNull()?:0)>0,modifier=Modifier.size(48.dp),contentPadding=PaddingValues(0.dp)){Text("−")}
 OutlinedTextField(values[i],{v->if(v.length<=6&&v.all{it.isDigit()})set(i,v)},modifier=Modifier.width(76.dp).padding(horizontal=3.dp),singleLine=true,textStyle=MaterialTheme.typography.bodyMedium.copy(textAlign=androidx.compose.ui.text.style.TextAlign.Center),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),isError=values[i].toIntOrNull()?.let{it in 0..100000}!=true)
 FilledTonalButton(onClick={set(i,((values[i].toIntOrNull()?:0)+1).coerceAtMost(100000).toString())},modifier=Modifier.size(48.dp),contentPadding=PaddingValues(0.dp)){Text("+")}
 }
 if(i<sizes.lastIndex)HorizontalDivider()
 }
 Button(onClick={ledger.changeBatch("ПЭТ-бутылки",sizes.mapIndexed{i,item->item to (values[i].toInt().toDouble()-ledger.total("ПЭТ-бутылки",item))}.toMap());saved=true},enabled=valid,modifier=Modifier.fillMaxWidth().height(48.dp)){Text("Сохранить всю таблицу")}
 Label(if(saved)"Количество сохранено" else "Сохранено: "+fmt(ledger.total("ПЭТ-бутылки"))+" шт.",14,color=Forest)
 Panel(color=Mint){
 Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
 Label("Пластик для 3D-печати",20,true)
 Label("≈ "+fmt(printable/1000)+" кг · "+fmt(printable)+" г",26,true,Forest)
 Label("Масса ПЭТ-сырья: ≈ "+raw+" г",17)
 Label("Расчётная модель: 12 / 18 / 28 / 35 / 45 / 95 г на бутылку, выход 90%. Это условные коэффициенты, не результаты взвешивания.",13)
 }
 }
 Label("Как бутылки превращаются в филамент",20,true)
 Label("ПЭТ сортируют, очищают, отделяют крышки и этикетки, измельчают и сушат. Подготовленный полимер перерабатывают экструзией в нить для совместимых 3D-принтеров. Контроль влажности, диаметра и свойств материала необходим для стабильной печати.",16)
 SourceLink("https://pmc.ncbi.nlm.nih.gov/articles/PMC9783658/","Научное исследование · Polymers, 2022")
 Label("Фактический выход зависит от массы тары и технологии. Расчёт не подтверждает, что материал уже произведён.",13)
 }
 }
}
@Composable private fun BottleArt(index:Int,modifier:Modifier){
 Canvas(modifier){
 val w=size.width;val h=size.height
 val bw=w*(0.43f+index*0.085f);val bh=h*(0.50f+index*0.075f)
 val x=(w-bw)/2;val y=h-bh
 val green=androidx.compose.ui.graphics.Color(0xFF56866D)
 val glass=androidx.compose.ui.graphics.Color(0xFFB9DCD1)
 val p=androidx.compose.ui.graphics.Path().apply{moveTo(w*.39f,y);lineTo(w*.61f,y);lineTo(w*.61f,y+bh*.15f);quadraticBezierTo(x+bw,y+bh*.22f,x+bw,y+bh*.36f);lineTo(x+bw,h*.94f);quadraticBezierTo(x+bw,h,x+bw*.8f,h);lineTo(x+bw*.2f,h);quadraticBezierTo(x,h,x,h*.94f);lineTo(x,y+bh*.36f);quadraticBezierTo(x,y+bh*.22f,w*.39f,y+bh*.15f);close()}
 drawPath(p,glass);drawPath(p,green,style=androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
 drawRoundRect(green,androidx.compose.ui.geometry.Offset(w*.35f,y),androidx.compose.ui.geometry.Size(w*.30f,bh*.10f),androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
 repeat(3){j->drawLine(green.copy(alpha=.45f),androidx.compose.ui.geometry.Offset(x+bw*.12f,y+bh*(.48f+j*.13f)),androidx.compose.ui.geometry.Offset(x+bw*.88f,y+bh*(.48f+j*.13f)),1.dp.toPx())}
 }
}

private const val TREES_PER_KG=17.0/907.18474
@Composable private fun PaperImpact(kg:Double,pendingKg:Double=0.0){
 val equivalent=kg.coerceAtLeast(0.0)*TREES_PER_KG
 Panel(color=Mint){
 Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
 Glyph("leaf",Modifier.size(42.dp),Forest)
 Column(Modifier.weight(1f).padding(start=12.dp)){
 Label("Экологический эффект",20,true)
 Label("≈ "+fmt(equivalent)+" дерева",30,true,Forest)
 Label("Древесный эквивалент сданной бумаги",15)
 }
 }
 Label("Всего макулатуры: "+fmt(kg)+" кг",17,true)
 LinearProgressIndicator(progress={ (equivalent%1.0).toFloat() },modifier=Modifier.fillMaxWidth(),color=Forest,trackColor=Paper)
 Label("До следующего целого дерева: "+fmt((kotlin.math.floor(equivalent)+1-equivalent)/TREES_PER_KG)+" кг",15)
 if(pendingKg!=0.0)Label("После сохранения: ≈ "+fmt((kg+pendingKg)*TREES_PER_KG)+" дерева",18,true,Forest)
 Label("Оценка: 17 деревьев на американскую тонну бумаги (907,18 кг); лист A4 80 г/м² — 4,99 г. Реальный эффект зависит от сорта бумаги и переработки.",13)
 SourceLink("https://nepis.epa.gov/Exe/ZyPURL.cgi?Dockey=30006ADQ.TXT","Методика · US EPA")
 }
 }
}
@Composable private fun Statistics(ledger:Ledger){
 var days by rememberSaveable{mutableIntStateOf(0)}
 Row{listOf(7,30,365,0).forEach{d->TextButton(onClick={days=d}){Text(if(d==0)"Всё" else d.toString()+"д")}}}
 val rows=ledger.entries.filter{days==0||it.at>=System.currentTimeMillis()-days*86400000L}
 materials.forEach{(category,items)->Label(category,17,true);items.forEach{item->Label(item+": "+fmt(rows.filter{it.category==category&&it.item==item}.sumOf{it.delta}),14)}}
 val paper=rows.filter{it.category=="Бумага"}.sumOf{if(it.item=="кг")it.delta else it.delta*0.0049896}
 Label("Макулатура: ≈ "+fmt(paper)+" кг (A4, 80 г/м²)",14)
 PaperImpact(paper)
}
@Composable
private fun SourceLink(url: String, label: String) {
    val context = LocalContext.current
    TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }) {
        Text(label)
    }
}

@Composable
private fun MapLink(query: String, label: String = "Открыть карту") =
    SourceLink("https://yandex.ru/maps/?text=" + Uri.encode(query), label)
@Composable internal fun DetailPanel(detail:String,ledger:Ledger,close:()->Unit,open:(String)->Unit){
 Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Label(detail,28,true)
 val fact=facts.find{it.second==detail}
 when{
 fact!=null->{Label(fact.third,18);Label(factDetails(fact.second),17);if(fact.first=="pm" && fact.second.contains("PM2.5")) { Label("PM2.5 — частицы диаметром до 2,5 мкм. Они образуются, в частности, при сжигании топлива и могут влиять на дыхательную и сердечно-сосудистую системы.",15);ReferenceArt("pm",Modifier.fillMaxWidth().aspectRatio(1.64f),"Иллюстрация мелких частиц") } else Illustration(fact.first,Modifier.fillMaxWidth().height(160.dp));Action("Следующий факт",Modifier.height(48.dp),{open(facts[(facts.indexOf(fact)+1)%facts.size].second)})}
 detail in materials->{
 if(detail=="Крышки") Box(Modifier.fillMaxWidth(),contentAlignment=androidx.compose.ui.Alignment.Center){Illustration("jar",Modifier.size(210.dp))}
 else if(detail!="ПЭТ-бутылки") MaterialArt(detail,Modifier.fillMaxWidth().height(165.dp))
 if(detail!="ПЭТ-бутылки") Label("Укажите итоговое количество сданного вторсырья",15)
 if(detail=="Бумага"){
 var unit by rememberSaveable{mutableStateOf("кг")}
 Row{listOf("кг","листы A4").forEach{u->FilterChip(selected=unit==u,onClick={unit=u},label={Text(u)},modifier=Modifier.padding(end=8.dp))}}
 key(unit){Counter(ledger,detail,unit)}

 }else if(detail=="ПЭТ-бутылки") BottleTable(ledger) else materials.getValue(detail).forEach{Counter(ledger,detail,it)}
 Label("Личный учёт, не подтверждение переработки.",12)
 }
 detail=="Статистика"->Statistics(ledger)
 detail=="История сдачи"->{if(ledger.entries.isEmpty())Label("Записей пока нет",14);ledger.entries.asReversed().forEach{e->Label(DateFormat.getDateTimeInstance().format(Date(e.at))+": "+e.category+" · "+e.item+" · "+fmt(e.delta),13)}}
 detail=="Карта водоёмов"->{ReferenceArt("lake-map",Modifier.fillMaxWidth().aspectRatio(1.32f),"Условная карта водоёмов");Label("Иллюстративная схема · не для навигации",12);MapLink("Озёра Шатурского округа");LakeCatalog(open)}
 detail=="Пункты приёма"->{Illustration("district",Modifier.fillMaxWidth().height(240.dp));Label("Условная схема · адреса уточняйте",12);MapLink("Шатура пункты приема вторсырья","Поиск точек на карте");listOf("Крышки","ПЭТ-бутылки","Макулатура","Батарейки").forEach{MapLink("Шатура прием "+it,"Найти: "+it)};Label("Мегабак, Рошаль, ул. Железнодорожная, рядом с № 8. Адрес опубликован в 2024 г.; виды отходов и график уточняйте.",13);MapLink("Рошаль Железнодорожная 8 Мегабак");SourceLink("https://www.shatura.ru/article/sdaj-starye-shiny-na-megabak-291899","Информация администрации");Label("Для остальных результатов проверяйте адрес и виды сырья у пункта приёма.",13)}
 detail.startsWith("Озеро ")->{
 Panel { Column(Modifier.fillMaxWidth()){
 ReferenceArt("lake",Modifier.fillMaxWidth().aspectRatio(2.29f),"Условная иллюстрация водоёма")
 Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
 Label(detail.substringBefore(" ·"),26,true)
 Label("Группа озёр: "+detail.substringAfter(" ·"),18,true)
 Label("Водоём включён в каталог Шатурского округа. Озёра и прибрежные территории важны для местной экосистемы. Для оценки состояния воды необходимы реальные измерения температуры, прозрачности и химического состава.",17)
 Label("Температура: нет замера",17)
 Label("Качество воды: нет актуальных измерений",17)
 Label("Изображение условное, не фотография выбранного озера.",13)
 MapLink(detail.substringBefore(" ·")+" Шатурский округ "+detail.substringAfter(" ·"))
 SourceLink("https://www.shatura.ru/docs/doc/generalnyj-plan-gorodskogo-okruga-shatura-moskovskoj-oblasti-211217","Документ администрации · Генплан, том 2")
 }
 } }
 }
 detail.startsWith("Дом ")->ApartmentList(detail.removePrefix("Дом ").toIntOrNull()?:4)
 detail=="Риск НМУ"->Label("Демо-пример слабого ветра. Реальный статус уточняйте по официальным сообщениям.",14)
 else->Label("Сообщения в демонстрации не передаются экстренным службам.",14)
 }
 TextButton(onClick=close){Text("Назад")}
 }
}
@Composable internal fun HousePicker(house:Int,select:(Int)->Unit){
 var input by rememberSaveable(house){mutableStateOf(house.toString())}
 Row{OutlinedTextField(input,{input=it.take(5)},modifier=Modifier.weight(1f),label={Text("Номер дома (демо)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true);TextButton(onClick={input.toIntOrNull()?.takeIf{it in 1..99999}?.let(select)}){Text("Открыть")}}
}
@Composable internal fun ApartmentList(house:Int){
 var tick by remember{mutableIntStateOf(0)}
 LaunchedEffect(house){while(true){delay(3000);tick++}}
 Label("Дом "+house+" · 12 условных квартир",20,true)
 Label("Выберите квартиру для просмотра плана и расположения датчиков.",16)
 var apartment by rememberSaveable(house){mutableIntStateOf(1)}
 BoxWithConstraints(Modifier.fillMaxWidth()){
 val cols=if(maxWidth>=540.dp)6 else 4
 Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
 (1..12).chunked(cols).forEach{group->
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
 group.forEach{n->FilterChip(selected=n==apartment,onClick={apartment=n},label={Text("Кв. "+n)},modifier=Modifier.weight(1f),colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Mint))}
 }
 }
 }
 }
 val mirrored=remember(house,apartment){Random(house*7919+apartment).nextBoolean()}
 val rooms=remember(house,apartment){if(mirrored)listOf("Спальня","Гостиная")else listOf("Гостиная","Спальня")}
 var selected by remember(house,apartment){mutableStateOf("Балкон")}
 val r=Random(house*7919+apartment*101+tick)
 val co=List(3){fmt(r.nextDouble(.2,1.6))}
 val so=List(3){fmt(r.nextDouble(.002,.02))}
 val pm25=fmt(r.nextDouble(5.0,20.0))
 val pm10=fmt(r.nextDouble(20.0,40.0))
 Label("План квартиры "+apartment,24,true)
 Label("Условная планировка · нажмите на комнату",14)
 ApartmentBlueprint(rooms,selected){selected=it}
 Panel(color=Mint){
 Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Label(selected,22,true)
 if(selected=="Балкон"){
 Label("Основной наружный датчик частиц",18,true)
 Label("PM2.5: "+pm25+" мкг/м³",20,true)
 Label("PM10: "+pm10+" мкг/м³",20,true)
 Label("Измеряет содержание взвешенных частиц в наружном воздухе.",16)
 }else if(selected in listOf("Кухня","Спальня","Гостиная")){
 val i=listOf("Кухня","Спальня","Гостиная").indexOf(selected)
 Label("Газоанализатор · CO: "+co[i]+" ppm",18,true)
 Label("SO₂: "+so[i]+" мг/м³",18,true)
 Label("Контроль газовых примесей в воздухе помещения.",16)
 }else Label("В этой комнате датчик в учебной схеме не установлен.",16)
 }
 }
 Label("Как устроен контроль воздуха",22,true)
 Label("Газоанализаторы расположены в кухне и жилых комнатах. Основной датчик частиц PM2.5 и PM10 показан на балконе для наблюдения за наружным воздухом. Данные разных зон позволяют сравнивать условия внутри и снаружи квартиры.",17)
 Label("Учебный режим: планировка и показания сгенерированы программно. Не являются реальными измерениями или проектом монтажа.",14)
}
private data class PlanRoom(val name:String,val sensor:String,val x:Float,val y:Float,val w:Float,val h:Float)
@Composable private fun ApartmentBlueprint(rooms:List<String>,selected:String,onSelect:(String)->Unit){
 val zones=listOf(
 PlanRoom("Балкон","PM2.5 / PM10",.05f,.04f,.55f,.15f),
 PlanRoom(rooms[0],"CO / SO₂",.05f,.19f,.55f,.40f),
 PlanRoom("Кухня","CO / SO₂",.60f,.19f,.35f,.40f),
 PlanRoom(rooms[1],"CO / SO₂",.05f,.59f,.39f,.36f),
 PlanRoom("Коридор","Вход",.44f,.59f,.31f,.36f),
 PlanRoom("Санузел","",.75f,.59f,.20f,.22f))
 Panel {
 BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1.05f).background(Paper)){
 val pw=maxWidth;val ph=maxHeight
 Canvas(Modifier.fillMaxSize()){
 val wall=Forest
 val floor=androidx.compose.ui.graphics.Color(0xFFFFFCF2)
 fun pt(x:Float,y:Float)=androidx.compose.ui.geometry.Offset(size.width*x,size.height*y)
 fun segment(x:Float,y:Float,x2:Float,y2:Float,width:Float=3f,color:androidx.compose.ui.graphics.Color=wall){drawLine(color,pt(x,y),pt(x2,y2),width.dp.toPx())}
 val outline=androidx.compose.ui.graphics.Path().apply{moveTo(size.width*.05f,size.height*.04f);lineTo(size.width*.60f,size.height*.04f);lineTo(size.width*.60f,size.height*.19f);lineTo(size.width*.95f,size.height*.19f);lineTo(size.width*.95f,size.height*.81f);lineTo(size.width*.75f,size.height*.81f);lineTo(size.width*.75f,size.height*.95f);lineTo(size.width*.05f,size.height*.95f);close()}
 drawPath(outline,floor)
 zones.filter{it.name==selected}.forEach{z->drawRect(Mint,pt(z.x,z.y),androidx.compose.ui.geometry.Size(size.width*z.w,size.height*z.h))}
 drawPath(outline,wall,style=androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()))
 segment(.05f,.19f,.25f,.19f);segment(.40f,.19f,.60f,.19f)
 segment(.60f,.19f,.60f,.59f)
 segment(.05f,.59f,.48f,.59f);segment(.57f,.59f,.64f,.59f);segment(.73f,.59f,.95f,.59f)
 segment(.44f,.59f,.44f,.70f);segment(.44f,.81f,.44f,.95f)
 segment(.75f,.59f,.75f,.64f);segment(.75f,.74f,.75f,.81f)
 segment(.53f,.95f,.67f,.95f,5f,floor)
 val window=androidx.compose.ui.graphics.Color(0xFF83B8C0)
 segment(.12f,.04f,.53f,.04f,3f,window);segment(.05f,.30f,.05f,.48f,3f,window);segment(.95f,.30f,.95f,.46f,3f,window);segment(.12f,.95f,.34f,.95f,3f,window)
 segment(.25f,.19f,.25f,.29f,1.5f);segment(.48f,.59f,.48f,.50f,1.5f);segment(.64f,.59f,.64f,.50f,1.5f);segment(.44f,.70f,.35f,.70f,1.5f);segment(.75f,.64f,.83f,.64f,1.5f)
 }
 zones.forEach{z->
 Box(Modifier.offset(pw*z.x,ph*z.y).size(pw*z.w,ph*z.h).clickable{onSelect(z.name)}.padding(4.dp),contentAlignment=androidx.compose.ui.Alignment.Center){
 Column(horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){
 Text(z.name,fontSize=if(pw<400.dp)11.sp else 15.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.Bold,textAlign=androidx.compose.ui.text.style.TextAlign.Center,color=Ink)
 if(z.sensor.contains("CO")||z.sensor.contains("PM"))Text("● "+z.sensor,fontSize=if(pw<400.dp)9.sp else 12.sp,color=Forest,textAlign=androidx.compose.ui.text.style.TextAlign.Center)
 else if(z.sensor.isNotEmpty())Text(z.sensor,fontSize=11.sp,color=Ink)
 }
 }
 }
 }
 }
 Label("● Датчики   ·   Голубые линии — окна   ·   Проёмы — двери",13)
}

