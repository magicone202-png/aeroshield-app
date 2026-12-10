package ru.aeroshield.app.eco

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.sin
import kotlin.random.Random

private fun shape(path: String): Path = PathParser().parsePathString(path).toPath()

private fun DrawScope.fill(color: Color, path: String) = drawPath(shape(path), color)

private fun DrawScope.line(color: Color, path: String, width: Float = 1.65f) =
    drawPath(shape(path), color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))

private fun DrawScope.rect(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float = 0f) {
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r))
}

private fun DrawScope.ellipse(color: Color, x: Float, y: Float, w: Float, h: Float) {
    drawOval(color, Offset(x, y), Size(w, h))
}

private val home = "M 3,11 L 12,3 21,11 V 21 H 15 V 15 H 9 V 21 H 3 Z"
private val shield = "M 12,2 L 21,6 V 12 C 21,17 17,21 12,23 C 7,21 3,17 3,12 V 6 Z"
private val leaf = "M 4,19 C 2,10 8,4 21,3 C 20,14 15,21 4,19 Z"
private val cloud = "M 5,19 C 1,19 1,13 5,12 C 5,7 11,4 14,8 C 16,8 18,9 18,12 C 24,12 24,19 19,19 Z"
private val marker = "M 12,22 C 9,18 3,12 3,8.5 C 3,3.8 7,1 12,1 C 17,1 21,3.8 21,8.5 C 21,12 15,18 12,22 Z"
private val glyphPaths = mapOf(
    "back" to "M 15,4 L 7,12 15,20",
    "chevron" to "M 9,5 L 16,12 9,19",
    "sprout" to "M 12,22 V 12 M 12,13 C 4,13 2,8 2,6 C 8,6 12,7 12,13 Z M 12,12 C 13,6 16,4 22,4 C 22,9 17,12 12,12 Z",
    "wind" to "M 2,8 H 12 C 17,8 17,2 13,3 C 12,3 11,4 11,5 M 2,12 H 20 C 23,12 23,7 20,7 M 5,16 H 14 C 18,16 18,21 14,21 C 13,21 12,20 12,19",
    "filter" to "M 3,5 H 21 L 14,13 V 19 L 10,21 V 13 Z",
    "clock" to "M 22,12 A 10,10 0 1,1 2,12 A 10,10 0 1,1 22,12 M 12,5 V 12 L 16,15",
    "lock" to "M 7,10 V 7 A 5,5 0 0,1 17,7 V 10 M 5,10 H 19 Q 20,10 20,12 V 20 Q 20,22 18,22 H 6 Q 4,22 4,20 V 12 Q 4,10 5,10 Z M 12,15 V 18",
    "gauge" to "M 3,20 A 10,10 0 1,1 21,20 M 12,14 L 16,9 M 6,8 L 7,9 M 12,4 V 6 M 18,8 L 17,9",
    "waves" to "M 1,6 Q 5,10 9,6 T 17,6 T 23,6 M 1,12 Q 5,16 9,12 T 17,12 T 23,12 M 1,18 Q 5,22 9,18 T 17,18 T 23,18",
    "bottle" to "M 9,2 H 15 V 5 L 19,9 V 21 Q 19,23 17,23 H 7 Q 5,23 5,21 V 9 L 9,5 Z M 9,5 H 15 M 5,11 H 19 M 5,16 H 19",
    "paper" to "M 2,18 L 7,13 H 22 L 17,18 Z M 2,21 H 17 L 22,16 M 2,14 L 7,9 H 22 L 18,13 M 3,10 L 8,5 H 23 L 20,9",
    "battery" to "M 9,4 V 1 H 15 V 4 M 6,4 H 18 Q 20,4 20,6 V 21 Q 20,23 18,23 H 6 Q 4,23 4,21 V 6 Q 4,4 6,4 Z M 13,7 L 9,14 H 13 L 11,19",
    "alarm" to "M 11,3 Q 12,1 13,3 L 22,19 Q 23,21 21,21 H 3 Q 1,21 2,19 Z M 12,8 V 13 M 12,17 V 17.2",
    "map" to "M 8,8 L 3,9 1,21 8,19 15,21 23,19 21,8 17,9 M 12,15 C 9,12 7,8 7,5 A 5,5 0 0,1 17,5 C 17,8 15,12 12,15 Z",
    "headset" to "M 3,15 V 11 A 9,9 0 0,1 21,11 V 15 Q 21,22 14,22 M 3,12 H 6 V 18 H 3 Z M 18,12 H 21 V 18 H 18 Z M 10,22 H 14",
    "send" to "M 3,3 L 22,12 3,21 7,12 Z M 7,12 H 16",
    "layers" to "M 2,9 L 12,3 22,9 12,15 Z M 2,14 L 12,20 22,14",
    "fan" to "M 11,10 C 6,6 6,1 12,1 C 18,1 16,8 14,10 M 9,12 C 2,10 0,14 3,19 C 6,23 12,18 12,15 M 14,12 C 20,9 24,14 21,19 C 18,23 13,18 12,15 M 15,12 A 3,3 0 1,1 9,12 A 3,3 0 1,1 15,12"
)

@Composable
internal fun Glyph(name: String, modifier: Modifier, color: Color = Ink, active: Boolean = false) {
    Canvas(modifier) {
        scale(size.width / 24f, size.height / 24f, Offset.Zero) {
            when (name) {
                "logo" -> {
                    line(Ink, shield, 1.15f)
                    translate(4f, 4f) { scale(.64f, .64f, Offset.Zero) {
                        fill(Color(0xFF63B854), leaf)
                        line(Forest, "M 3,21 Q 9,14 16,8", 1.15f)
                    } }
                }
                "home" -> if (active) {
                    fill(color, home)
                    rect(Color.White, 10f, 15f, 4f, 6f, 1f)
                } else line(color, home)
                "shield" -> {
                    line(color, shield)
                    if (active) line(color, "M 8,12 L 11,15 16,9", 1.65f)
                }
                "leaf" -> {
                    if (active) fill(color, leaf) else line(color, leaf)
                    line(if (active) Color.White else color, "M 2,22 C 6,16 10,12 16,8", 1.3f)
                }
                "cloud" -> if (active) fill(color, cloud) else line(color, cloud)
                "weather" -> drawPath(shape(cloud), Brush.verticalGradient(
                    listOf(Color(0xFFDFEAEC), Color(0xFFAAC7CD)), 4f, 20f))
                "pin", "marker" -> {
                    fill(if (active) Forest else Color(0xFFF9FFF4), marker)
                    line(if (active) Color.White else color, marker, 1.3f)
                    if (name == "pin") drawCircle(color, 2f, Offset(12f, 8.5f))
                }
                "particles" -> dust(color, 12f, 12f, 9f, 12)
                else -> glyphPaths[name]?.let { line(color, it) }
            }
        }
    }
}

private val samples = listOf(
    listOf(.55f,.42f,.22f,.37f,.46f,.31f,.23f,.40f,.35f,.31f,.27f),
    listOf(.49f,.31f,.24f,.39f,.39f,.29f,.22f,.38f,.37f,.30f,.27f),
    listOf(.56f,.44f,.24f,.28f,.37f,.53f,.48f,.53f,.41f,.42f,.24f),
    listOf(.51f,.28f,.20f,.43f,.36f,.20f,.19f,.32f,.48f,.39f,.19f)
)

@Composable
internal fun Sparkline(index: Int, modifier: Modifier) {
    Canvas(modifier) {
        val points = samples[index].mapIndexed { i, y ->
            Offset(2f + (size.width - 6f) * i / 10f, size.height * y + size.height * .11f)
        }
        val curve = Path().apply {
            moveTo(points.first().x, points.first().y)
            for ((a, b) in points.zipWithNext()) {
                val mid = (a.x + b.x) / 2f
                cubicTo(mid, a.y, mid, b.y, b.x, b.y)
            }
        }
        val area = Path().apply {
            addPath(curve)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        drawPath(area, Brush.verticalGradient(listOf(Color(0x5577DA68), Color(0x0077DA68))))
        drawPath(curve, Green, style = Stroke(size.height * .065f, cap = StrokeCap.Round))
        drawCircle(Color(0xFFF4FFF3), size.height * .18f, points.last())
        drawCircle(Green, size.height * .13f, points.last())
    }
}

@Composable
internal fun Illustration(name: String, modifier: Modifier) {
    if (name in listOf("window", "lake")) { ReferenceArt(name, modifier); return }
    Canvas(modifier) {
        val factor = minOf(size.width, size.height) / 100f
        translate((size.width - 100f * factor) / 2f, (size.height - 100f * factor) / 2f) {
        scale(factor, factor, Offset.Zero) {
            when (name) {
                "ring" -> {
                    val stroke = Stroke(8.7f)
                    drawArc(Color(0xFFD8EACB), 0f, 360f, false, Offset(5f, 5f), Size(90f, 90f), style = stroke)
                    drawArc(Brush.sweepGradient(listOf(Color(0xFF8CDB5F), Color(0xFF55BF2D),
                        Color(0xFF94DA65), Color(0xFF68C430), Color(0xFF8CDB5F)), Offset(50f,50f)),
                        -90f, 360f, false, Offset(5f, 5f), Size(90f, 90f), style = stroke)
                }
                "branch" -> branch(false)
                "branchSoft" -> branch(true)
                "pm" -> {
                    dust(Forest, 48f, 49f, 46f, 24)
                    val puff = "M 18,90 C 6,88 5,68 19,65 C 22,56 31,53 39,55 C 43,43 56,39 64,50 C 75,49 81,54 82,61 C 94,64 94,85 81,89 C 68,98 59,90 51,93 C 38,98 29,90 18,90 Z"
                    fill(Color(0xFFE0F4DF), puff)
                    line(Forest, puff, 1.8f)
                }
                "window" -> window()
                "caps" -> {
                    line(Green, "M 51,23 L 59,10 H 69 L 77,23 M 70,20 L 77,24 78,16 M 77,30 L 85,46 80,52 H 68 M 71,46 L 66,52 71,57 M 58,52 H 49 L 45,45 51,32 M 45,35 L 52,31 56,39", 2.8f)
                    rotate(-17f, Offset(26f,68f)) { cap(5f, 53f, 40f, 27f, Color(0xFFDAF3D0), true) }
                    cap(38f, 74f, 45f, 22f, Color(0xFFDAF3D0), true)
                    line(Forest,"M 11,46 L 5,39 M 19,42 L 17,32 M 27,42 L 30,32",1.3f)
                }
                "jar" -> jar()
                "lake" -> lake()
                "district" -> district()
            }
        }
        }
    }
}

private fun DrawScope.branch(soft: Boolean) {
    val tint = if (soft) .49f else .78f
    line(Color(0xFF6D9B55).copy(alpha = tint), "M 101,91 Q 83,50 44,41 Q 31,38 20,31", 1.4f)
    val positions = listOf(
        Triple(53f, 45f, 7f), Triple(68f, 53f, -55f), Triple(84f, 68f, 6f),
        Triple(37f, 39f, -77f), Triple(25f, 33f, -119f), Triple(61f, 49f, 136f),
        Triple(78f, 63f, 140f)
    )
    for ((x,y,a) in positions) {
        rotate(a, Offset(x,y)) {
            val blade = shape("M $x,$y q 5,-25 27,-31 q -1,24 -27,31 z")
            drawPath(blade, Brush.linearGradient(listOf(Color(0xFF73A853).copy(alpha=tint),
                Color(0xFFD2E7AC).copy(alpha=tint)), Offset(x,y), Offset(x+27f,y-31f)))
            drawLine(Color(0xFF91B570).copy(alpha=tint), Offset(x,y), Offset(x+22f,y-25f), .48f)
        }
    }
}

private fun DrawScope.dust(color: Color, x: Float, y: Float, radius: Float, count: Int) {
    val rng = Random(2605)
    repeat(count) {
        val angle = rng.nextFloat() * 6.283f
        val r = radius * rng.nextFloat()
        drawCircle(color.copy(alpha = .58f + .4f * rng.nextFloat()), 0.6f + rng.nextFloat() * radius * .036f,
            Offset(x + kotlin.math.cos(angle)*r, y + sin(angle)*r))
    }
}

private fun DrawScope.window() {
    val frame = Color(0xFF28613E)
    rect(Color(0xFFEDF9EF), 12f, 10f, 83f, 79f)
    drawRect(Brush.verticalGradient(listOf(Color(0xFFCEE9D5), Color(0xFFF2F7DB)), 15f, 83f),
        Offset(25f, 15f), Size(65f, 68f))
    fill(Color(0xFF809F90), "M 45,76 L 51,48 57,48 61,76 Z M 62,76 L 65,54 71,54 75,76 Z")
    repeat(5) {
        drawCircle(Color.White.copy(alpha=.55f), 5f + it * .65f, Offset(55f + it*5.2f, 44f - it*4.4f))
    }
    fill(Color(0xFF92C594), "M 25,66 Q 34,60 41,72 Q 51,70 55,82 Q 66,72 72,77 Q 80,63 90,66 V 84 H 25 Z")
    line(frame,"M 12,9 H 96 V 90 H 12 Z M 25,15 H 90 V 84 H 25 Z M 13,9 H 96",1.4f)
    fill(Color(0xFFFAFFEF), "M 3,4 L 26,15 V 83 L 3,97 Z")
    line(frame, "M 3,4 L 26,15 V 83 L 3,97 Z M 8,12 L 21,19 V 78 L 8,87 Z", 1.4f)
    fill(Color(0xFFD2EDDA), "M 9,15 L 20,21 V 76 L 9,83 Z")
    line(frame, "M 17,54 H 21", 1.1f)
}

private fun DrawScope.cap(x: Float, y: Float, w: Float, h: Float, color: Color, outline: Boolean = false) {
    val edge = if (outline) Forest else color.copy(red = color.red * .6f, green = color.green * .69f, blue = color.blue * .68f)
    rect(edge, x, y + h*.18f, w, h*.66f, h*.22f)
    ellipse(edge, x,y+h*.32f,w,h*.65f)
    ellipse(color, x + .8f,y,w-1.6f,h*.58f)
    if (outline) drawOval(edge, Offset(x,y), Size(w,h*.58f), style=Stroke(1.35f))
    for (i in 1..8) {
        val sx = x + w*i/9f
        val inset = (kotlin.math.abs(i-4.5f)*.38f)
        drawLine(if (outline) edge else Color.White.copy(alpha=.24f),
            Offset(sx,y+h*.6f-inset),Offset(sx,y+h*.9f-inset), .72f)
    }
}

private fun DrawScope.jar() {
    translate(-28f, -7f) { scale(.79f, 1.15f, Offset.Zero) { branch(false) } }
    ellipse(Color(0xFFADB992).copy(alpha=.6f), 14f,82f,79f,11f)
    val glass = shape("M 34,23 H 73 V 27 Q 82,32 85,39 V 78 Q 84,85 76,87 Q 53,91 28,86 Q 23,83 23,78 V 40 Q 24,33 34,27 Z")
    drawPath(glass, Brush.horizontalGradient(listOf(Color(0xFFCADDC0), Color(0xC0F8FFF0), Color(0xFFB3CCAC)),23f,85f))
    drawPath(glass, Color(0xFF89AB7E), style=Stroke(1.2f))
    cap(30f,13f,47f,12f,Color(0xFFDDB476))
    val colors = listOf(Color(0xFF0298C9),Color(0xFF4A9A31),Color(0xFF207DD1),Color(0xFFE65A4E),
        Color(0xFFF2D15B),Color(0xFFE3F2EF),Color(0xFF2D81CB),Color(0xFF32A762))
    val pieces = listOf(Triple(33f,45f,-19f),Triple(52f,43f,31f),Triple(43f,55f,-28f),
        Triple(63f,50f,16f),Triple(67f,63f,25f),Triple(52f,58f,28f),
        Triple(32f,69f,-13f),Triple(47f,73f,19f),Triple(62f,73f,-19f),
        Triple(14f,80f,-10f),Triple(28f,84f,5f))
    pieces.forEachIndexed { index, (x,y,a) ->
        rotate(a, Offset(x+9f,y+4f)) { cap(x,y,19f,11f,colors[index%colors.size]) }
    }
    drawPath(glass, Brush.horizontalGradient(listOf(Color.White.copy(alpha=.38f), Color.Transparent, Color.White.copy(alpha=.24f)),23f,85f))
    line(Color.White.copy(alpha=.82f), "M 28,66 V 41 Q 29,35 36,31 M 73,33 Q 79,37 80,44 M 29,79 Q 52,85 77,79",1.3f)
    rect(Color(0xFFF9F7DE).copy(alpha=.93f), 38f, 48f, 33f, 22f, 3f)
    line(Forest,"M 49,56 L 53,50 H 57 L 61,56 M 57,55 L 61,57 62,52 M 62,59 L 65,64 H 57 M 59,61 L 56,64 59,67 M 53,64 H 45 L 48,58 M 46,59 L 49,57 51,61",1.4f)
}

private fun DrawScope.tree(x: Float, base: Float, w: Float, h: Float, light: Color, dark: Color, pine: Boolean) {
    if (pine) {
        val y = base - h
        fill(dark, "M $x,$y l ${-w*.24f},${h*.42f} h ${w*.13f} l ${-w*.28f},${h*.27f} h ${w*.14f} l ${-w*.26f},${h*.27f} h ${w*1.02f} l ${-w*.26f},${-h*.27f} h ${w*.14f} l ${-w*.28f},${-h*.27f} h ${w*.13f} z")
    } else {
        rect(Color(0xFF647748), x-.19f, base-h*.35f,.38f,h*.35f)
        ellipse(dark,x-w*.45f,base-h*.89f,w*.9f,h*.71f)
        ellipse(light,x-w*.35f,base-h,w*.58f,h*.64f)
        ellipse(light.copy(alpha=.82f),x+w*.05f,base-h*.77f,w*.5f,h*.48f)
        drawLine(dark,Offset(x,base-h*.15f),Offset(x,base-h*.69f),.24f)
    }
}

private fun DrawScope.lake() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFDCEEF5),Color(0xFFF7F9ED)),0f,61f), size=Size(100f,62f))
    drawRect(Brush.verticalGradient(listOf(Color(0xFF81ABA4),Color(0xFFC5E2E9)),60f,100f),
        Offset(0f,59f), Size(100f,41f))
    val rng = Random(717)
    val colors = listOf(Color(0xFF669280),Color(0xFF7FA48C),Color(0xFF47795C),Color(0xFF819A45),Color(0xFFB5C77C))
    for (i in 0..144) {
        val x = i * .7f
        val depth = kotlin.math.abs(x-41f)/59f
        val h = 2f + depth * 17f * rng.nextFloat()
        val shore = 59f + depth * 10f
        val color = colors[rng.nextInt(colors.size)]
        tree(x,shore,1.3f+depth*2.7f,h,color,color,i%4==0)
        ellipse(color.copy(alpha=.17f),x-.6f,shore,1.8f,h*.78f)
    }
    repeat(118) {
        val x = rng.nextFloat()*100
        val y = 64f+rng.nextFloat()*36
        drawLine(if (it%3==0) Color.White.copy(alpha=.48f) else Color(0xFF66948D).copy(alpha=.32f),
            Offset(x,y),Offset(x+1.6f+rng.nextFloat()*9,y),.22f)
    }
    for (i in 0..12) {
        val x=78f+i*1.75f
        val y=76f+rng.nextFloat()*15f
        line(if (i%2==0) Color(0xFF89A557) else Color(0xFFC8BE76),
            "M $x,101 Q ${x-1.5f},${y+13f} ${x-5f},$y", .55f)
        ellipse(Color(0xFFE2BE77),x-5.3f,y-1.2f,.7f,3.5f)
    }
}

private fun DrawScope.district() {
    drawRect(Brush.linearGradient(listOf(Color(0xFFBDD69A), Color(0xFFCADF88)),Offset.Zero,Offset(100f,100f)),
        size=Size(100f,100f))
    val rng=Random(401)
    for (i in 0..68) {
        val x=rng.nextFloat()*100
        val y=rng.nextFloat()*100
        tree(x,y,2.1f+rng.nextFloat()*3.2f,3.7f+rng.nextFloat()*5f,
            Color(0xFF9BBC60),Color(0xFF759A58),false)
    }
    fill(Color(0xFF8CC1C0), "M 0,75 Q 13,71 17,82 Q 18,87 26,88 Q 38,90 35,100 H 0 Z")
    for (i in 1..12) {
        val x=rng.nextFloat()*14
        val y=79+rng.nextFloat()*20
        drawLine(Color(0xFFACD6CF), Offset(x,y),Offset(x+3,y+.1f),.32f)
    }
    val road = Color(0xFFF5F2DB)
    line(road, "M -3,36 L 73,13 104,7 M 42,-2 L 45,25 50,51 M 81,-3 Q 80,30 103,51 M -5,32 Q 9,44 28,53 T 44,102 M 27,55 L 103,31 M 104,53 Q 82,60 80,72 Q 76,93 66,103 M 39,73 L 104,97",2.0f)
    val houses = listOf(Triple(9f,21f,-10f),Triple(31f,16f,-7f),Triple(19f,34f,19f),
        Triple(37f,44f,-14f),Triple(66f,35f,-16f),Triple(71f,48f,-16f),Triple(87f,46f,38f),
        Triple(55f,67f,18f),Triple(89f,71f,-20f),Triple(74f,22f,-13f))
    houses.forEachIndexed { index,(x,y,a) ->
        val w=if(index==7) 22f else 12f
        rotate(a,Offset(x,y)) {
            rect(Color(0x337F8D56), x+1,y+1,w,5f)
            rect(Color(0xFFE6DFCA),x,y,w,5f)
            fill(Color(0xFFF6F0DF),"M $x,$y l 2,-2.5 h ${w-4} l 2,2.5 z")
            rect(Color(0xFFCCBEA3),x+1,y+3.8f,w-1,1.3f)
            for (j in 1..4) rect(Color(0xFFA3B8AF),x+w*j/5f-.5f,y+1.3f,1f,1.45f)
        }
    }
}
