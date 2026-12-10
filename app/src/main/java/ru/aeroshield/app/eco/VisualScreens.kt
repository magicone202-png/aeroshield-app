package ru.aeroshield.app.eco

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp

@Composable internal fun MaterialArt(name:String, modifier:Modifier){
 Canvas(modifier){
 scale(size.width/320f,size.height/170f,Offset.Zero){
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

private val warningTitles=listOf("Опасность БПЛА","Аварийный выброс","Учебная тревога")
private val warningSteps=listOf(
 listOf("Отойдите от окон","Перейдите в помещение без окон","Ждите официального отбоя"),
 listOf("Закройте окна и двери, если вы в помещении","Отключите приточную вентиляцию","Следуйте официальным указаниям об укрытии или эвакуации"),
 listOf("Проверка системы оповещения","Реальных действий не требуется"))
@Composable internal fun WarningArt(kind:Int,modifier:Modifier){
 Canvas(modifier){
 scale(size.width/320f,size.height/170f,Offset.Zero){
 drawRect(Color(0xFFCADFE3),size=Size(320f,170f))
 drawOval(Color(0xFFC1D3A2),Offset(-30f,105f),Size(380f,100f))
 repeat(5){i->val x=12f+i*64;drawRect(Color(0xFFE4D1B7),Offset(x,100f),Size(48f,48f));repeat(3){j->drawRect(Color(0xFF75999D),Offset(x+6+j*13,112f),Size(8f,12f))}}
 if(kind==0){
 val c=Color(0xFF354D4A)
 listOf(Offset(82f,42f),Offset(238f,42f),Offset(95f,92f),Offset(225f,92f)).forEach { p -> drawLine(c,Offset(160f,67f),p,9f);drawOval(c,Offset(p.x-28,p.y-4),Size(56f,8f));drawCircle(Color(0xFF6D8880),8f,p)}
 drawRoundRect(c,Offset(130f,52f),Size(60f,32f),CornerRadius(9f));drawCircle(Color.Black,10f,Offset(160f,78f))
 }else{
 val skin=Color(0xFFD9A586)
 if(kind==1){drawRect(Color(0xFF805D43),Offset(175f,18f),Size(115f,130f));drawRect(Color(0xFFB9D7DD),Offset(182f,25f),Size(101f,116f));drawLine(Color.White,Offset(232f,25f),Offset(232f,141f),5f)}
 drawRoundRect(Forest,Offset(80f,84f),Size(100f,92f),CornerRadius(25f))
 drawCircle(skin,29f,Offset(130f,57f))
 if(kind==1){drawRoundRect(Color.White,Offset(119f,55f),Size(38f,19f),CornerRadius(5f));drawLine(skin,Offset(158f,105f),Offset(222f,75f),17f)}
 else{drawOval(Color.White,Offset(92f,19f),Size(76f,31f));drawRoundRect(Color(0xFF344C48),Offset(116f,105f),Size(58f,43f),CornerRadius(5f));drawLine(skin,Offset(175f,105f),Offset(212f,65f),17f);drawRoundRect(skin,Offset(205f,39f),Size(13f,35f),CornerRadius(6f))}
 }
 }
 }
}
@Composable internal fun DemoConsole(exit:()->Unit){
 var house by rememberSaveable{mutableIntStateOf(4)}
 var kind by rememberSaveable{mutableIntStateOf(0)}
 var active by rememberSaveable{mutableStateOf(false)}
 var ack by rememberSaveable{mutableStateOf(false)}
 var all by rememberSaveable{mutableStateOf(false)}
 var log by rememberSaveable{mutableStateOf("")}
 MaterialTheme(colorScheme=lightColorScheme(primary=Forest,background=Paper)){
 Column(Modifier.fillMaxSize().background(Paper).verticalScroll(rememberScrollState()).padding(14.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 Row(verticalAlignment=Alignment.CenterVertically){Glyph("logo",Modifier.size(38.dp));Label("Пульт диспетчера",24,true,modifier=Modifier.weight(1f));TextButton(onClick=exit){Text("Назад")}}
 Label("Учебный режим · локальная демонстрация",14)
 BoxWithConstraints(Modifier.fillMaxWidth()){
 val wide=maxWidth>=650.dp
 val controls: @Composable ()->Unit = {
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 Illustration("district",Modifier.fillMaxWidth().height(220.dp))
 HousePicker(house){if(!active)house=it}
 Row(verticalAlignment=Alignment.CenterVertically){Checkbox(all,{if(!active)all=it});Label("Все условные дома",15)}
 warningTitles.forEachIndexed{i,t->Row(verticalAlignment=Alignment.CenterVertically){RadioButton(kind==i,{kind=i},enabled=!active);Label(t,16)}}
 Action(if(active)"Завершить тест" else "Тестовая тревога",Modifier.height(48.dp),{
 if(active){active=false;log="Отбой · "+log}else{active=true;ack=false;log="Тест · "+warningTitles[kind]+" · "+if(all)"все дома" else "дом "+house}
 },Color(0xFFB53E38))
 Label(if(ack)"Получение подтверждено" else if(active)"Ожидается подтверждение" else "Тревог нет",14,true)
 Label("Журнал: "+log,13)
 }
 }
 val resident: @Composable ()->Unit = {
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
 Label("Телефон жителя · дом "+house+" · кв. 07",18,true)
 if(active){
 Label("УЧЕБНЫЙ СЦЕНАРИЙ · НЕ РЕАЛЬНАЯ ТРЕВОГА",13,true,Color(0xFFB53E38))
 val accent=listOf(Color(0xFFB53E38),Color(0xFFB57C22),Forest)[kind]
 Panel(color=accent,border=accent){Box(Modifier.padding(12.dp)){Label(warningTitles[kind],23,true,Color.White)}}
 WarningArt(kind,Modifier.fillMaxWidth().height(200.dp))
 Label("Ваши действия:",20,true)
 warningSteps[kind].forEach{Label("✓  "+it,16)}
 Action(if(ack)"Получение подтверждено" else "Подтвердить получение",Modifier.height(48.dp),{ack=true})
 }else Label("Учебных тревог нет",16)
 ApartmentList(house)
 }
 }
 if(wide)Row(horizontalArrangement=Arrangement.spacedBy(14.dp)){Column(Modifier.weight(1f)){controls()};Column(Modifier.weight(1f)){resident()}}
 else Column(verticalArrangement=Arrangement.spacedBy(16.dp)){controls();resident()}
 }
 }
 }
}
