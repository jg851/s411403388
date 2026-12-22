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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import tw.edu.pu.csim.kai.s411403388.ui.theme.S411403388Theme

private data class AnimalItem(
    val key: String,
    val chineseName: String,
    val resId: Int
)

private data class TimedPoint(
    val offset: Offset,
    val timeMillis: Long
)

private data class DrawStroke(
    val points: List<TimedPoint>,
    val color: Color = Color.Black,
    val strokeWidth: Float = 10f
)

private fun buildSmoothPath(points: List<TimedPoint>): Path {
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().offset.x, points.first().offset.y)
    if (points.size == 1) {
        path.lineTo(points.first().offset.x + 0.1f, points.first().offset.y + 0.1f)
        return path
    }
    for (i in 1 until points.size) {
        val prev = points[i - 1].offset
        val curr = points[i].offset
        val midX = (prev.x + curr.x) / 2f
        val midY = (prev.y + curr.y) / 2f
        path.quadraticTo(prev.x, prev.y, midX, midY)
    }
    val last = points.last().offset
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
    var isModelReady by remember { mutableStateOf(false) }

    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var currentPoints by remember { mutableStateOf<List<TimedPoint>>(emptyList()) }
    var drawRevision by remember { mutableStateOf(0) }

    // 初始化 ML Kit 塗鴉辨識模型 (zxx-Zsym-x-autodraw)
    val modelIdentifier = remember {
        DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw")
    }
    val model = remember(modelIdentifier) {
        modelIdentifier?.let { DigitalInkRecognitionModel.builder(it).build() }
    }
    val recognizer = remember(model) {
        model?.let {
            DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(it).build()
            )
        }
    }

    LaunchedEffect(model) {
        if (model == null) {
            statusText = "找不到辨識模型"
            return@LaunchedEffect
        }
        val remoteModelManager = RemoteModelManager.getInstance()
        remoteModelManager.isModelDownloaded(model)
            .addOnSuccessListener { downloaded ->
                if (downloaded) {
                    isModelReady = true
                } else {
                    statusText = "正在下載辨識模型..."
                    val conditions = DownloadConditions.Builder().build()
                    remoteModelManager.download(model, conditions)
                        .addOnSuccessListener {
                            isModelReady = true
                            statusText = "請在畫布塗鴉，再按「辨識」"
                        }
                        .addOnFailureListener {
                            statusText = "模型下載失敗"
                        }
                }
            }
            .addOnFailureListener {
                statusText = "模型狀態檢查失敗"
            }
    }

    DisposableEffect(recognizer) {
        onDispose {
            recognizer?.close()
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F2F8))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 左側：標題、題目提示、可上下捲動並點選的動物清單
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

        // 右側：辨識 / 清除按鈕、結果顯示文字、塗鴉畫布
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
                        val allStrokes = if (currentPoints.isNotEmpty()) {
                            strokes + DrawStroke(currentPoints)
                        } else {
                            strokes
                        }

                        if (allStrokes.isEmpty()) {
                            statusText = "請先塗鴉"
                            return@Button
                        }

                        if (!isModelReady || recognizer == null) {
                            statusText = "辨識模型尚未準備完成，請稍候"
                            return@Button
                        }

                        // 將筆畫轉成 ML Kit 的 Ink 物件
                        val inkBuilder = Ink.builder()
                        allStrokes.forEach { stroke ->
                            val strokeBuilder = Ink.Stroke.builder()
                            stroke.points.forEach { pt ->
                                strokeBuilder.addPoint(
                                    Ink.Point.create(pt.offset.x, pt.offset.y, pt.timeMillis)
                                )
                            }
                            inkBuilder.addStroke(strokeBuilder.build())
                        }

                        recognizer.recognize(inkBuilder.build())
                            .addOnSuccessListener { result ->
                                val predicted = result.candidates.firstOrNull()?.text ?: "unknown"
                                statusText = if (predicted.equals(selectedAnimal.key, ignoreCase = true)) {
                                    "辨識結果: $predicted，答對了！"
                                } else {
                                    "辨識結果: $predicted，與題目不符！"
                                }
                            }
                            .addOnFailureListener { e ->
                                statusText = "辨識失敗：${e.localizedMessage ?: "未知錯誤"}"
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
                                currentPoints = listOf(
                                    TimedPoint(offset, System.currentTimeMillis())
                                )
                                drawRevision++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints = currentPoints + TimedPoint(
                                    change.position,
                                    System.currentTimeMillis()
                                )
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