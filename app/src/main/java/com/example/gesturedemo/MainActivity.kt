package com.example.gesturedemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.roundToInt
import com.example.gesturedemo.ui.theme.GestureDemoTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GestureDemoTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    var currentDemo by remember { mutableStateOf(DemoType.CLICK) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Меню для выбора демонстрации
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Выберите жест:", color = Color.Black)
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                DemoType.values().forEach { demo ->
                    Button(onClick = { currentDemo = demo }) {
                        Text(demo.name)
                    }
                }
            }
        }

        // Отображение выбранной демонстрации
        Box(modifier = Modifier.weight(1f)) {
            when (currentDemo) {
                DemoType.CLICK -> ClickDemo()
                DemoType.TAP -> TapPressDemo()
                DemoType.DRAG -> PointerInputDrag()
                DemoType.SCROLLABLE -> ScrollableModifier()
                DemoType.SCROLL_IMAGE -> ScrollModifiers()
                DemoType.MULTITOUCH -> MultiTouchDemo()
            }
        }
    }
}

enum class DemoType {
    CLICK, TAP, DRAG, SCROLLABLE, SCROLL_IMAGE, MULTITOUCH
}

// ------------------------------------------------------------
// 1. Простой клик (clickable) – меняет цвет квадрата
// ------------------------------------------------------------
@Composable
fun ClickDemo(modifier: Modifier = Modifier) {
    var isBlue by remember { mutableStateOf(true) }
    val bgColor = if (isBlue) Color.Blue else Color.DarkGray

    Box(
        modifier = modifier
            .size(100.dp)
            .background(bgColor)
            .clickable {
                isBlue = !isBlue
            }
    )
}

// ------------------------------------------------------------
// 2. Различные нажатия (detectTapGestures) – отображаем статус
// ------------------------------------------------------------
@Composable
fun TapPressDemo(modifier: Modifier = Modifier) {
    var textState by remember { mutableStateOf("Ожидание...") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color.Blue)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = { textState = "onPress обнаружено" },
                        onDoubleTap = { textState = "onDoubleTap обнаружено" },
                        onLongPress = { textState = "onLongPress обнаружено" },
                        onTap = { textState = "onTap обнаружено" }
                    )
                }
        )
        Text(
            text = textState,
            modifier = Modifier.padding(16.dp),
            color = Color.Black
        )
    }
}

// ------------------------------------------------------------
// 3. Перетаскивание (detectDragGestures) – перемещаем синий квадрат
// ------------------------------------------------------------
@Composable
fun PointerInputDrag(modifier: Modifier = Modifier) {
    var xOffset by remember { mutableStateOf(0f) }
    var yOffset by remember { mutableStateOf(0f) }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .offset { IntOffset(xOffset.roundToInt(), yOffset.roundToInt()) }
                .size(100.dp)
                .background(Color.Blue)
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->
                        xOffset += dragAmount.x
                        yOffset += dragAmount.y
                    }
                }
        )
    }
}

// ------------------------------------------------------------
// 4. Вертикальная прокрутка (scrollable) – красный квадрат движется вверх/вниз
// ------------------------------------------------------------
@Composable
fun ScrollableModifier(modifier: Modifier = Modifier) {
    var offset by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .scrollable(
                orientation = Orientation.Vertical,
                state = rememberScrollableState { distance ->
                    offset += distance
                    distance
                }
            )
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .offset { IntOffset(0, offset.roundToInt()) }
                .background(Color.Red)
        )
    }
}

// ------------------------------------------------------------
// 5. Двумерная прокрутка изображения (verticalScroll + horizontalScroll)
// ------------------------------------------------------------
@Composable
fun ScrollModifiers(modifier: Modifier = Modifier) {
    // Изображение должно лежать в res/drawable/vacation.jpg
    // Если файла нет, используем стандартную иконку (ic_launcher_foreground)
    val painter = painterResource(
        id = try {
            R.drawable.vacation
        } catch (e: Exception) {
            R.drawable.ic_launcher_foreground
        }
    )

    Box(
        modifier = modifier
            .size(200.dp, 150.dp)   // область просмотра
            .border(2.dp, Color.Gray)
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
    ) {
        Image(
            painter = painter,
            contentDescription = "Scrollable image",
            modifier = Modifier.size(400.dp, 300.dp), // реальный размер изображения больше области просмотра
            contentScale = ContentScale.FillBounds
        )
    }
}

// ------------------------------------------------------------
// 6. Мультитач: масштабирование (pinch), поворот (rotation) и перемещение (translation)
// ------------------------------------------------------------
@Composable
fun MultiTouchDemo(modifier: Modifier = Modifier) {
    var scale by remember { mutableStateOf(1f) }
    var angle by remember { mutableStateOf(0f) }
    var translationX by remember { mutableStateOf(0f) }
    var translationY by remember { mutableStateOf(0f) }

    val state = rememberTransformableState { scaleChange, offsetChange, rotationChange ->
        scale *= scaleChange
        angle += rotationChange
        translationX += offsetChange.x
        translationY += offsetChange.y
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    rotationZ = angle,
                    translationX = translationX,
                    translationY = translationY
                )
                .transformable(state = state)
                .size(100.dp)
                .background(Color.Blue)
        )
    }
}