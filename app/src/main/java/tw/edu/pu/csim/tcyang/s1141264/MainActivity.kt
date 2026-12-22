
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

    // 右上方提示文字
    var message by remember {
        mutableStateOf("請在畫布塗鴉，再按「辨識」")
    }

    // 目前選擇的動物
    var animal by remember {
        mutableStateOf("fish")
    }

    // 左上方提示文字
    var animalText by remember {
        mutableStateOf("上下捲動，點選動物")
    }

    // 儲存塗鴉線條
    val lines = remember {
        mutableStateListOf<Pair<Offset, Offset>>()
    }

    // 儲存塗鴉圓點
    val points = remember {
        mutableStateListOf<Offset>()
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {

        // 左邊動物選單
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

            // 動物圖片上下捲動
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
                        }
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 右邊按鈕及畫布
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // 辨識按鈕
                Button(
                    onClick = {
                        message = if (
                            lines.isEmpty() && points.isEmpty()
                        ) {
                            "請先在畫布塗鴉"
                        } else {
                            "目前選擇：$animal"
                        }
                    }
                ) {
                    Text("辨識", fontSize = 16.sp)
                }

                // 清除按鈕
                Button(
                    onClick = {

                        // 清空畫布
                        lines.clear()
                        points.clear()

                        // 重新顯示提示文字
                        message = "請在畫布塗鴉，再按「辨識」"
                    }
                ) {
                    Text("清除", fontSize = 16.sp)
                }

                // 顯示右上方提示文字
                Text(
                    text = message,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 自由塗鴉畫布
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.dp, Color.Blue)
                    .pointerInput(Unit) {

                        awaitEachGesture {

                            // 取得手指按下的位置
                            val down = awaitFirstDown()
                            var lastPosition = down.position

                            // 開始塗鴉時隱藏提示文字
                            message = ""

                            // 記錄圓點
                            points.add(lastPosition)
                            down.consume()

                            // 記錄手指移動的線條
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

                                    lastPosition =
                                        currentPosition

                                    change.consume()
                                }

                            } while (change.pressed)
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
