package com.example.doodletechnical

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.doodletechnical.ui.theme.DoodleTechnicalTheme

// starts the app
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DoodleTechnicalTheme {
                DoodleScreen()
            }
        }
    }
}

// preview of the screen
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DoodleScreenPreview() {
    DoodleTechnicalTheme {
        DoodleScreen()
    }
}

// layout of screen, toolbar on top and drawing area below
@Composable
fun DoodleScreen() {
    val strokes = remember { mutableStateListOf<DoodleStroke>() }
    var brushSize by remember { mutableFloatStateOf(12f) }
    var brushColor by remember { mutableStateOf(Color.Black) }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(8.dp)) {
        ToolBar(
            brushSize = brushSize,
            onBrushSizeChange = { brushSize = it },
            brushColor = brushColor,
            onBrushColorChange = { brushColor = it },
            onClear = { strokes.clear() },
        )

        Spacer(Modifier.height(8.dp))

        DrawingArea(
            strokes = strokes,
            modifier = Modifier.weight(1f),
            brushColor = brushColor,
            brushSize = brushSize,
        )
    }
}

data class DoodleStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
)

// where the user draws
@Composable
fun DrawingArea(
    strokes: MutableList<DoodleStroke>,
    modifier: Modifier = Modifier,
    brushColor: Color = Color.Black,
    brushSize: Float = 12f,
) {
    val currentPoints = remember { mutableStateListOf<Offset>() }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, Color.Blue)
            .background(Color.White)
            .clipToBounds()
            // tap to draw
            .pointerInput(brushColor, brushSize) {
                detectTapGestures { offset ->
                    strokes.add(DoodleStroke(listOf(offset), brushColor, brushSize))
                }
            }
            // drag to draw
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
        strokes.forEach { drawStroke(it.points, it.color, it.width) }
        drawStroke(currentPoints, brushColor, brushSize)
    }
}

// draws one line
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

// colors to choose from
private val PALETTE = listOf(
    Color.Black, Color.Red, Color(0xFFFF9800), Color.Yellow,
    Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFF9C27B0), Color(0xFF795548),
)

// toolbar at top
@Composable
fun ToolBar(
    brushSize: Float,
    onBrushSizeChange: (Float) -> Unit,
    brushColor: Color,
    onBrushColorChange: (Color) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .border(2.dp, Color.Gray)
            .background(Color(0xFFEEEEEE))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // brush size
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Size: ${brushSize.toInt()}", Modifier.width(72.dp))
            Slider(
                value = brushSize,
                onValueChange = onBrushSizeChange,
                valueRange = 2f..60f,
                modifier = Modifier.weight(1f),
            )
        }

        // color + clear buttons
        Row(verticalAlignment = Alignment.CenterVertically) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(PALETTE) { color ->
                    val selected = color == brushColor
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                if (selected) 3.dp else 1.dp,
                                if (selected) Color.Blue else Color.DarkGray,
                                CircleShape,
                            )
                            .clickable { onBrushColorChange(color) }
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onClear) { Text("Clear") }
        }
    }
}