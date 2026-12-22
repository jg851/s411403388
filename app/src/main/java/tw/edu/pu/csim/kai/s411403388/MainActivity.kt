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
    val strokeWidth: Float = 8f
)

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

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F2F8))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左側：標題、提示、目前選取動物指示、可上下捲動並支援觸控點選的清單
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
                                statusText = "請畫出 ${animal.chineseName} (${animal.key})"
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
                        statusText = if (strokes.isEmpty() && currentPoints.isEmpty()) {
                            "畫布尚無筆畫，請先畫出 ${selectedAnimal.chineseName}"
                        } else {
                            "辨識目標：${selectedAnimal.chineseName} (${selectedAnimal.key})"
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
                        statusText = "已清除，請畫出 ${selectedAnimal.chineseName} (${selectedAnimal.key})"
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
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + change.position
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(DrawStroke(currentPoints))
                                }
                                currentPoints = emptyList()
                            },
                            onDragCancel = {
                                currentPoints = emptyList()
                            }
                        )
                    }
            ) {
                val allStrokes = if (currentPoints.isNotEmpty()) {
                    strokes + DrawStroke(currentPoints)
                } else {
                    strokes
                }

                allStrokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        for (i in 0 until stroke.points.lastIndex) {
                            drawLine(
                                color = stroke.color,
                                start = stroke.points[i],
                                end = stroke.points[i + 1],
                                strokeWidth = stroke.strokeWidth,
                                cap = StrokeCap.Round
                            )
                        }
                    } else if (stroke.points.size == 1) {
                        drawCircle(
                            color = stroke.color,
                            radius = stroke.strokeWidth / 2f,
                            center = stroke.points.first(),
                            style = Stroke(width = stroke.strokeWidth, join = StrokeJoin.Round)
                        )
                    }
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