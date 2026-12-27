package ru.aeroshield.app.eco

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

@Composable internal fun MaterialArt(name:String, modifier:Modifier){
 Canvas(modifier){
 val s=minOf(size.width/320f,size.height/170f)
 translate((size.width-320f*s)/2f,(size.height-170f*s)/2f){
 scale(s,s,Offset.Zero){
 drawOval(Color(0xFFE1E6C9),Offset(45f,115f),Size(230f,35f))
 if(name=="Бумага"){
 repeat(9){i->drawRoundRect(Color(0xFFD8CBB0),Offset(62f+i*2,55f+i*6),Size(190f,52f),CornerRadius(3f));drawRoundRect(Color(0xFFFFF8E8),Offset(65f+i*2,52f+i*6),Size(185f,49f),CornerRadius(3f))}
 drawLine(Color(0xFFA68A62),Offset(130f,50f),Offset(145f,150f),5f)
 drawLine(Color(0xFFA68A62),Offset(65f,95f),Offset(270f,110f),5f)
 }else{
 listOf(Triple(72f,40f,55f),Triple(136f,58f,42f),Triple(190f,72f,65f)).forEach{(x,y,w)->
 drawRoundRect(Forest,Offset(x,y),Size(w,145f-y),CornerRadius(8f))
 drawRoundRect(Color(0xFFD0A751),Offset(x,y),Size(w,28f),CornerRadius(6f))
 drawRoundRect(Color(0xFFB8BDB3),Offset(x+w*.35f,y-7f),Size(w*.3f,9f),CornerRadius(3f))
 drawLine(Color.White,Offset(x+w*.5f,y+45),Offset(x+w*.5f,y+65),3f)
 drawLine(Color.White,Offset(x+w*.5f-10,y+55),Offset(x+w*.5f+10,y+55),3f)
 }
 }
 }
 }
}

}

private val warningTitles=listOf("Опасность БПЛА","Аварийный выброс","Учебная тревога")
private val warningSteps=listOf(
 listOf("Отойдите от окон","Перейдите в помещение без окон","Ждите официального отбоя"),
 listOf("Закройте окна и двери, если вы в помещении","Отключите приточную вентиляцию","Следуйте официальным указаниям об укрытии или эвакуации"),
 listOf("Проверка системы оповещения","Реальных действий не требуется"))
@Composable internal fun WarningArt(kind:Int,modifier:Modifier){
 ReferenceArt(listOf("drone","release","drill")[kind], modifier, warningTitles[kind])
}
@Composable internal fun DemoConsole(exit:()->Unit){
 var house by rememberSaveable{mutableIntStateOf(4)}
 var apartment by rememberSaveable{mutableIntStateOf(7)}
 var kind by rememberSaveable{mutableIntStateOf(0)}
 var active by rememberSaveable{mutableStateOf(false)}
 var ack by rememberSaveable{mutableStateOf(false)}
 var all by rememberSaveable{mutableStateOf(false)}
 var log by rememberSaveable{mutableStateOf("")}
 var residentView by rememberSaveable{mutableStateOf(false)}
 var startedAt by rememberSaveable{mutableLongStateOf(0L)}
 val scroll=rememberScrollState()
 val compact=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp<650
 LaunchedEffect(residentView,compact){if(compact)scroll.scrollTo(0)}
 MaterialTheme(colorScheme=lightColorScheme(primary=Forest,background=Paper)){
 Column(Modifier.fillMaxSize().background(Paper).verticalScroll(scroll).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Glyph("logo",Modifier.size(38.dp));Label("Пульт диспетчера",24,true,modifier=Modifier.weight(1f));TextButton(onClick=exit){Text("Назад")}}
 Label("Учебный режим · локальная демонстрация на одном устройстве",14)
 BoxWithConstraints(Modifier.fillMaxWidth()){
 val wide=maxWidth>=650.dp
 val controls: @Composable ()->Unit = {
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 Illustration("district",Modifier.fillMaxWidth().height(220.dp))
 HousePicker(house,{house=it},enabled=!active&&!all)
 Row(verticalAlignment=Alignment.CenterVertically){Checkbox(all,{all=it},enabled=!active);Label("Все условные дома",15)}
 if(!all){var expanded by remember{mutableStateOf(false)};Box{OutlinedButton(onClick={expanded=true},enabled=!active){Text("Квартира "+apartment+" ▾")};DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}){(1..12).forEach{n->DropdownMenuItem(text={Text("Квартира "+n)},onClick={apartment=n;expanded=false})}}}}
 warningTitles.forEachIndexed{i,t->Row(Modifier.fillMaxWidth().selectable(selected=kind==i,enabled=!active,role=Role.RadioButton,onClick={kind=i}).heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically){RadioButton(kind==i,onClick=null,enabled=!active);Spacer(Modifier.width(10.dp));Label(t,16)}}
 Action(if(active)"Завершить тест" else "Тестовая тревога",Modifier.height(48.dp),{
 if(active){active=false;ack=false;log="Отбой · "+log}else{active=true;ack=false;startedAt=System.currentTimeMillis();residentView=true;log="Тест · "+warningTitles[kind]+" · "+if(all)"все условные дома" else "дом "+house+" · кв. "+apartment}
 },Color(0xFFB53E38))
 Label(if(!active)"Тревог нет" else if(ack)"Получено подтверждение одного жителя" else "Ожидается подтверждение",14,true)
 Label("Журнал: "+log,13)
 }
 }
 val resident: @Composable ()->Unit = {
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 Label("Телефон жителя · дом "+house+" · кв. "+apartment,18,true)
 if(all)Label("Рассылка всем условным домам; показан один пример ответа.",13)
 if(active){
 Panel(color=Color(0xFFFFE2DE)){Box(Modifier.padding(10.dp)){Label("УЧЕБНЫЙ СЦЕНАРИЙ · НЕ РЕАЛЬНАЯ ТРЕВОГА",13,true,Color(0xFFB53E38))}}
 val accent=listOf(Color(0xFFB53E38),Color(0xFFB57C22),Forest)[kind]
 Panel(color=accent,border=accent){Box(Modifier.padding(12.dp)){Label(warningTitles[kind],23,true,Color.White)}}
 WarningArt(kind,Modifier.fillMaxWidth().aspectRatio(if(kind==2) 1.36f else 1.79f))
 Panel { Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) { Label(if(kind==2)"Проверка системы оповещения" else "Ваши действия:",20,true); warningSteps[kind].forEach{Label("✓  "+it,16)} } }
 Label("Тест начат: "+java.text.DateFormat.getDateTimeInstance().format(java.util.Date(startedAt)),12)
 Button(onClick={ack=true},enabled=!ack,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(ack)"Получение подтверждено" else "Подтвердить получение")}
 }else Label("Учебных тревог нет",16)
 ApartmentList(house,apartment)
 }
 }
 if(wide)Row(horizontalArrangement=Arrangement.spacedBy(14.dp)){Column(Modifier.weight(1f)){controls()};Column(Modifier.weight(1f)){resident()}}
 else Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
  if(!residentView) Button(onClick={residentView=false},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("Диспетчер")}
  else OutlinedButton(onClick={residentView=false},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("Диспетчер")}
  if(residentView) Button(onClick={residentView=true},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("Житель")}
  else OutlinedButton(onClick={residentView=true},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text("Житель")}
 }
 if(residentView) resident() else controls()
 }
 }
 }
 }
}

