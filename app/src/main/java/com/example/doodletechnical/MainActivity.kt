package com.example.doodletechnical

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.doodletechnical.ui.theme.DoodleTechnicalTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DoodleScreen()
        }
    }
}

@Preview (showBackground = true, showSystemUi = true)
@Composable
fun DoodleScreen() {
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(8.dp)) {
        DrawingArea(Modifier.weight(1f))
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(100.dp).border(2.dp, Color.Gray).background(Color(0xFFEEEEEE)).padding(8.dp)) {Text("Tool bar area")}
    }
}

data class DoodleStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
)

@Composable
fun DrawingArea(
    modifier: Modifier = Modifier,
    brushColor: Color = Color.Black,
    brushSize: Float = 12f,
) {
    // Finished strokes, plus the stroke currently being drawn.
    val strokes = remember { mutableStateListOf<DoodleStroke>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, Color.Blue)
            .background(Color.White)
            .clipToBounds()
            // Tap -> a single dot
            .pointerInput(brushColor, brushSize) {
                detectTapGestures { offset ->
                    strokes.add(DoodleStroke(listOf(offset), brushColor, brushSize))
                }
            }
            // Drag -> a freehand line
            .pointerInput(brushColor, brushSize) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints.clear()
                        currentPoints.add(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentPoints.add(change.position)
                    },
                    onDragEnd = {
                        if (currentPoints.isNotEmpty()) {
                            strokes.add(DoodleStroke(currentPoints.toList(), brushColor, brushSize))
                        }
                        currentPoints.clear()
                    },
                    onDragCancel = { currentPoints.clear() },
                )
            }
    ) {
        // Reading the state lists here makes Compose redraw automatically.
        strokes.forEach { drawStroke(it.points, it.color, it.width) }
        drawStroke(currentPoints, brushColor, brushSize)
    }
}

private fun DrawScope.drawStroke(points: List<Offset>, color: Color, width: Float) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(color, radius = width / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val cur = points[i]
            quadraticTo(prev.x, prev.y, (prev.x + cur.x) / 2f, (prev.y + cur.y) / 2f)
        }
        lineTo(points.last().x, points.last().y)
    }
    drawPath(path, color, style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}