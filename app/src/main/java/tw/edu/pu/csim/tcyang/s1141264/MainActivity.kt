
package tw.edu.pu.csim.tcyang.s1141264

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.*

import tw.edu.pu.csim.tcyang.s1141264.ui.theme.S1141264Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            S1141264Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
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

    var message by remember {
        mutableStateOf("請在畫布塗鴉，再按「辨識」")
    }

    var animal by remember {
        mutableStateOf("fish")
    }

    var animalText by remember {
        mutableStateOf("上下捲動，點選動物")
    }

    var modelReady by remember {
        mutableStateOf(false)
    }

    var recognizing by remember {
        mutableStateOf(false)
    }

    var requestId by remember {
        mutableStateOf(0)
    }

    val lines = remember {
        mutableStateListOf<Pair<Offset, Offset>>()
    }

    val points = remember {
        mutableStateListOf<Offset>()
    }

    // 儲存 AI 辨識需要的筆跡
    val strokes = remember {
        mutableStateListOf<Ink.Stroke>()
    }

    // 建立 AutoDraw 辨識模型
    val modelIdentifier = remember {
        DigitalInkRecognitionModelIdentifier
            .fromLanguageTag("zxx-Zsym-x-autodraw")!!
    }

    val model = remember {
        DigitalInkRecognitionModel
            .builder(modelIdentifier)
            .build()
    }

    val recognizer = remember {
        DigitalInkRecognition.getClient(
            DigitalInkRecognizerOptions
                .builder(model)
                .build()
        )
    }

    // 下載辨識模型
    LaunchedEffect(Unit) {
        RemoteModelManager.getInstance()
            .download(
                model,
                DownloadConditions.Builder().build()
            )
            .addOnSuccessListener {
                modelReady = true
            }
            .addOnFailureListener {
                message = "模型下載失敗，請檢查網路"
            }
    }

    DisposableEffect(Unit) {
        onDispose {
            recognizer.close()
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        // 左側動物選單
        Column(
            modifier = Modifier
                .width(180.dp)
                .fillMaxHeight()
        ) {

            Text(
                text = "動物塗鴉 (王景陽)",
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = animalText,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // 幸福魚
                Image(
                    painter = painterResource(R.drawable.fish),
                    contentDescription = "fish",
                    modifier = Modifier
                        .size(150.dp)
                        .clickable {
                            animal = "fish"
                            animalText = "請畫出 幸福魚 (fish)"
                            requestId++
                            recognizing = false
                        }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 喜樂羊
                Image(
                    painter = painterResource(R.drawable.sheep),
                    contentDescription = "sheep",
                    modifier = Modifier
                        .size(150.dp)
                        .clickable {
                            animal = "sheep"
                            animalText = "請畫出 喜樂羊 (sheep)"
                            requestId++
                            recognizing = false
                        }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 平安鴿
                Image(
                    painter = painterResource(R.drawable.dove),
                    contentDescription = "dove",
                    modifier = Modifier
                        .size(150.dp)
                        .clickable {
                            animal = "dove"
                            animalText = "請畫出 平安鴿 (dove)"
                            requestId++
                            recognizing = false
                        }
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 右側版面
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // 第五題：AI 辨識按鈕
                Button(
                    enabled = !recognizing,
                    onClick = {

                        if (strokes.isEmpty()) {

                            message = "請先塗鴉"

                        } else if (!modelReady) {

                            message = "辨識模型尚未下載完成"

                        } else {

                            message = "辨識中..."
                            recognizing = true

                            val currentRequest = ++requestId
                            val targetAnimal = animal

                            // 建立辨識資料
                            val inkBuilder = Ink.builder()

                            strokes.forEach { stroke ->
                                inkBuilder.addStroke(stroke)
                            }

                            val ink = inkBuilder.build()

                            // 執行 AI 辨識
                            recognizer.recognize(ink)
                                .addOnSuccessListener { result ->

                                    if (currentRequest == requestId) {

                                        recognizing = false

                                        val answer = result.candidates
                                            .firstOrNull()
                                            ?.text
                                            ?.trim()
                                            ?.lowercase()

                                        message = when {
                                            answer == null ->
                                                "無法辨識，請重新塗鴉"

                                            answer == targetAnimal ->
                                                "辨識結果：$answer，答對了！"

                                            else ->
                                                "辨識結果：$answer，答錯了！"
                                        }
                                    }
                                }
                                .addOnFailureListener {

                                    if (currentRequest == requestId) {
                                        recognizing = false
                                        message = "辨識失敗，請再試一次"
                                    }
                                }
                        }
                    }
                ) {
                    Text("辨識", fontSize = 16.sp)
                }

                // 清除按鈕
                Button(
                    onClick = {

                        lines.clear()
                        points.clear()
                        strokes.clear()

                        requestId++
                        recognizing = false

                        message = "請在畫布塗鴉，再按「辨識」"
                    }
                ) {
                    Text("清除", fontSize = 16.sp)
                }

                // 顯示提示與辨識結果
                Text(
                    text = message,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 自由塗鴉畫布
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.dp, Color.Blue)
                    .clipToBounds()
                    .pointerInput(Unit) {

                        awaitEachGesture {

                            val down = awaitFirstDown()
                            var lastPosition = down.position

                            requestId++
                            recognizing = false
                            message = ""

                            // 建立一筆新的 AI 筆跡
                            val strokeBuilder =
                                Ink.Stroke.builder()

                            strokeBuilder.addPoint(
                                Ink.Point.create(
                                    down.position.x,
                                    down.position.y,
                                    down.uptimeMillis
                                )
                            )

                            points.add(lastPosition)
                            down.consume()

                            do {
                                val event = awaitPointerEvent()

                                val change = event.changes
                                    .firstOrNull {
                                        it.id == down.id
                                    } ?: break

                                if (change.pressed) {

                                    val currentPosition =
                                        change.position

                                    lines.add(
                                        Pair(
                                            lastPosition,
                                            currentPosition
                                        )
                                    )

                                    // 記錄 AI 辨識座標
                                    strokeBuilder.addPoint(
                                        Ink.Point.create(
                                            currentPosition.x,
                                            currentPosition.y,
                                            change.uptimeMillis
                                        )
                                    )

                                    lastPosition =
                                        currentPosition

                                    change.consume()
                                }

                            } while (change.pressed)

                            // 完成一筆塗鴉
                            strokes.add(
                                strokeBuilder.build()
                            )
                        }
                    }
            ) {

                // 畫出黑色線條
                lines.forEach { line ->
                    drawLine(
                        color = Color.Black,
                        start = line.first,
                        end = line.second,
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // 畫出黑色圓點
                points.forEach { point ->
                    drawCircle(
                        color = Color.Black,
                        radius = 2.dp.toPx(),
                        center = point
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    widthDp = 800,
    heightDp = 400
)
@Composable
fun ExamScreenPreview() {
    S1141264Theme {
        ExamScreen()
    }
}
