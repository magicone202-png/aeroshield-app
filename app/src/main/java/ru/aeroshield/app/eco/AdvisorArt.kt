package ru.aeroshield.app.eco
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.random.Random

@Composable internal fun AdvisorLandscape(modifier:Modifier){
 Canvas(modifier){
 val s=minOf(size.width/600f,size.height/360f)
 translate((size.width-600*s)/2,(size.height-360*s)/2){scale(s,s,Offset.Zero){
 fun rect(c:Color,x:Float,y:Float,w:Float,h:Float)=drawRect(c,Offset(x,y),Size(w,h))
 drawRect(Brush.verticalGradient(listOf(Color(0xFF94C5D8),Color(0xFFF9EBD0)),0f,220f),Offset.Zero,Size(600f,360f))
 val rng=Random(81)
 repeat(45){val x=rng.nextFloat()*600;val y=30+rng.nextFloat()*80;drawOval(Color.White.copy(alpha=.12f),Offset(x,y),Size(65f,20f))}
 rect(Color(0xFFCED3C2),205f,140f,190f,85f)
 rect(Color(0xFFB2BFB9),310f,120f,92f,105f)
 repeat(5){i->repeat(7){j->rect(Color(0xFF749099),320f+j*10,132f+i*15,5f,8f)}}
 listOf(230f,280f).forEach{x->rect(Color(0xFFE9E6D7),x,49f,16f,136f);repeat(4){i->rect(Color(0xFFAC5145),x,49f+i*34,16f,15f)}}
 rect(Color(0xFF93B49C),0f,220f,600f,70f)
 repeat(100){val x=rng.nextFloat()*600;val y=196+rng.nextFloat()*42;drawOval(Color(0xFF426F4C).copy(alpha=.35f+rng.nextFloat()*.4f),Offset(x,y),Size(20+rng.nextFloat()*28,30+rng.nextFloat()*40))}
 drawRect(Brush.verticalGradient(listOf(Color(0xFF90B9AD),Color(0xFFBFD9D4)),260f,330f),Offset(0f,260f),Size(600f,70f))
 repeat(100){val x=rng.nextFloat()*600;val y=265+rng.nextFloat()*60;drawLine(Color.White.copy(alpha=.3f),Offset(x,y),Offset(x+12+rng.nextFloat()*32,y),1f)}
 rect(Color(0xFFAA825B),0f,0f,600f,15f);rect(Color(0xFFAA825B),0f,0f,19f,330f);rect(Color(0xFFAA825B),581f,0f,19f,330f)
 for(x in listOf(20f,580f)){val inner=if(x<300)90f else 510f;drawLine(Color(0xFF99714D),Offset(x,0f),Offset(inner,50f),12f);drawLine(Color(0xFF99714D),Offset(inner,50f),Offset(inner,300f),10f);drawLine(Color(0xFF99714D),Offset(x,330f),Offset(inner,300f),12f);drawLine(Color(0xFF99714D),Offset(x,165f),Offset(inner,175f),7f)}
 rect(Color(0xFFCFB18A),0f,330f,600f,30f)
 repeat(25){val x=rng.nextFloat()*100+35;val y=220+rng.nextFloat()*70;drawLine(Color(0xFF557749),Offset(80f,330f),Offset(x,y),2f);rotate(rng.nextFloat()*120-60,Offset(x,y)){drawOval(Brush.linearGradient(listOf(Color(0xFF507C43),Color(0xFFB8D38B)),Offset(x,y),Offset(x+25,y+12)),Offset(x,y),Size(35f,13f))}}
 rect(Color(0xFFC9BDA2),55f,300f,52f,30f)
 }}
 }
}
@Composable internal fun AdvisorFactArt(index:Int,modifier:Modifier){
 if(index==2){AdvisorLandscape(modifier);return}
 Canvas(modifier){
 val s=minOf(size.width/300f,size.height/140f)
 translate((size.width-300*s)/2,(size.height-140*s)/2){scale(s,s,Offset.Zero){
 drawRoundRect(Color(0xFFE6EBD4),Offset.Zero,Size(300f,140f),androidx.compose.ui.geometry.CornerRadius(18f))
 val rng=Random(123)
 when(index){
 0->repeat(85){val x=25+rng.nextFloat()*250;val y=15+rng.nextFloat()*110;drawCircle(Color(0xFF547B60).copy(alpha=.2f+rng.nextFloat()*.65f),2+rng.nextFloat()*4,Offset(x,y))}
 1->repeat(14){i->val x=22+(i%7)*38f;val y=28+(i/7)*53f;val c=listOf(Color(0xFF659A6D),Color(0xFF7AAFC3),Color(0xFFD8A15F))[i%3];drawOval(c,Offset(x,y),Size(30f,24f));drawOval(Forest.copy(alpha=.4f),Offset(x,y),Size(30f,24f),style=Stroke(1.5f))}
 3->{drawCircle(Color(0xFFF4D778),42f,Offset(150f,55f));drawRoundRect(Forest,Offset(132f,89f),Size(36f,30f),androidx.compose.ui.geometry.CornerRadius(4f));repeat(8){i->rotate(i*45f,Offset(150f,55f)){drawLine(Color(0xFFB79244),Offset(150f,4f),Offset(150f,12f),3f)}}}
 4->repeat(8){i->drawRect(Color(0xFFB6A88D),Offset(66f+i,35f+i*6),Size(165f,45f));drawRect(Color(0xFFFFFCF2),Offset(67f+i,32f+i*6),Size(163f,43f))}
 else->repeat(3){i->val x=78f+i*55;drawRoundRect(Forest,Offset(x,30f),Size(42f,86f),androidx.compose.ui.geometry.CornerRadius(6f));drawRect(Color(0xFFD5B16B),Offset(x,30f),Size(42f,23f));drawRect(Color.Gray,Offset(x+13,23f),Size(16f,7f))}
 }
 }}
 }
}
