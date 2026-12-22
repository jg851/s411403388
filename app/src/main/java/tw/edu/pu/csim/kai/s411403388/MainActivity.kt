package tw.edu.pu.csim.kai.s411403388

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tw.edu.pu.csim.kai.s411403388.ui.theme.S411403388Theme

private data class AnimalItem(
    val key: String,
    val chineseName: String,
    val resId: Int
)

private data class DrawStroke(
    val points: List<Offset>,
    val color: Color = Color.Black,
    val strokeWidth: Float = 10f
)

private fun buildSmoothPath(points: List<Offset>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    if (points.size == 1) {
        path.lineTo(points.first().x + 0.1f, points.first().y + 0.1f)
        return path
    }
    for (i in 1 until points.size) {
        val prev = points[i - 1]
        val curr = points[i]
        val midX = (prev.x + curr.x) / 2f
        val midY = (prev.y + curr.y) / 2f
        path.quadraticTo(prev.x, prev.y, midX, midY)
    }
    val last = points.last()
    path.lineTo(last.x, last.y)
    return path
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S411403388Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    val animals = remember {
        listOf(
            AnimalItem("fish", "幸福魚", R.drawable.fish),
            AnimalItem("sheep", "喜樂羊", R.drawable.sheep),
            AnimalItem("dove", "平安鴿", R.drawable.dove)
        )
    }

    var selectedIndex by remember { mutableStateOf(0) }
    val selectedAnimal = animals[selectedIndex]

    var statusText by remember { mutableStateOf("請在畫布塗鴉，再按「辨識」") }

    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var drawRevision by remember { mutableStateOf(0) }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F2F8))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左側：標題、提示、可上下捲動並支援觸控點選的清單
        Column(
            modifier = Modifier
                .weight(0.32f)
                .fillMaxHeight()
                .background(Color.White)
                .padding(8.dp)
        ) {
            Text(
                text = "動物塗鴉 (魏仁楷)",
                fontSize = 18.sp,
                color = Color(0xFF1F1F1F)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "請畫出 ${selectedAnimal.chineseName} (${selectedAnimal.key})",
                fontSize = 16.sp,
                color = Color(0xFF1D4ED8)
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                itemsIndexed(animals) { index, animal ->
                    val isSelected = index == selectedIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isSelected) Color(0xFFEFF6FF) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color(0xFF1D4ED8) else Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                selectedIndex = index
                                statusText = "請在畫布塗鴉，再按「辨識」"
                            }
                            .padding(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = animal.resId),
                            contentDescription = animal.chineseName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(160.dp)
                        )
                    }
                }
            }
        }

        // 右側：辨識 / 清除按鈕、提示文字、塗鴉畫布
        Column(
            modifier = Modifier
                .weight(0.68f)
                .fillMaxHeight()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        val strokeCount = strokes.size + if (currentPoints.isNotEmpty()) 1 else 0
                        statusText = if (strokeCount == 0) {
                            "請在畫布塗鴉，再按「辨識」"
                        } else {
                            "已收到 $strokeCount 筆畫（目標：${selectedAnimal.chineseName}）"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5D5378),
                        contentColor = Color.White
                    )
                ) {
                    Text("辨識")
                }

                Button(
                    onClick = {
                        strokes.clear()
                        currentPoints = emptyList()
                        drawRevision++
                        statusText = "請在畫布塗鴉，再按「辨識」"
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF5D5378),
                        contentColor = Color.White
                    )
                ) {
                    Text("清除")
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = statusText,
                    fontSize = 15.sp,
                    color = Color(0xFF222222),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9F6FC))
                    .border(2.dp, Color(0xFF0000FF))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints = listOf(offset)
                                drawRevision++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                                drawRevision++
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(DrawStroke(currentPoints))
                                }
                                currentPoints = emptyList()
                                drawRevision++
                            },
                            onDragCancel = {
                                currentPoints = emptyList()
                                drawRevision++
                            }
                        )
                    }
            ) {
                // 讀取 drawRevision 以確保筆畫增減與清除時穩定重繪
                @Suppress("UNUSED_EXPRESSION")
                drawRevision

                val allStrokes = if (currentPoints.isNotEmpty()) {
                    strokes + DrawStroke(currentPoints)
                } else {
                    strokes
                }

                allStrokes.forEach { stroke ->
                    val path = buildSmoothPath(stroke.points)
                    drawPath(
                        path = path,
                        color = stroke.color,
                        style = Stroke(
                            width = stroke.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 960, heightDp = 540)
@Composable
fun ExamScreenPreview() {
    S411403388Theme {
        ExamScreen()
    }
}