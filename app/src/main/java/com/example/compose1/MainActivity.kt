package com.example.compose1

import com.google.accompanist.pager.*
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.rememberPagerState
import com.google.accompanist.pager.pagerTabIndicatorOffset
import androidx.compose.foundation.pager.rememberPagerState
import com.google.accompanist.pager.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.PagerState
import com.google.accompanist.pager.rememberPagerState
import com.google.accompanist.pager.pagerTabIndicatorOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.mariuszgromada.math.mxparser.Expression
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorWithTabs()
        }
    }
}

@Composable
fun RotatingDodecagon(
    size: Dp,
    rotationDegrees: Float = 0f,
    color: Color,
    modifier: Modifier = Modifier,
    pivot: Alignment,
) {
    val pxSize = with(LocalDensity.current) { size.toPx() }
    val center = Offset(pxSize / 2, pxSize / 2)
    val radius = pxSize / 2
    Canvas(modifier = modifier.size(size)) {
        val path = Path()
        val sides = 12
        for (i in 0 until sides) {
            val angle = 2.0 * PI * i / sides - PI / 2
            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        withTransform({
            translate(left = center.x, top = center.y)
            rotate(rotationDegrees)
            translate(left = -center.x, top = -center.y)
        }) {
            drawPath(path, color = color)
        }
    }
}

@Composable
fun AnimatedBackground() {
    val density = LocalDensity.current
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }
    val shapeSizePx = with(density) { 150.dp.toPx() }

    var pos1 by remember { mutableStateOf(Offset(100f, 100f)) }
    var velocity1 by remember { mutableStateOf(Offset(3f, 4f)) }

    var pos2 by remember { mutableStateOf(Offset(200f, 200f)) }
    var velocity2 by remember { mutableStateOf(Offset(4f, -3f)) }

    LaunchedEffect(Unit) {
        while (true) {
            pos1 += velocity1
            if (pos1.x < 0 || pos1.x + shapeSizePx > screenWidthPx) velocity1 = Offset(-velocity1.x, velocity1.y)
            if (pos1.y < 0 || pos1.y + shapeSizePx > screenHeightPx) velocity1 = Offset(velocity1.x, -velocity1.y)

            pos2 += velocity2
            if (pos2.x < 0 || pos2.x + shapeSizePx > screenWidthPx) velocity2 = Offset(-velocity2.x, velocity2.y)
            if (pos2.y < 0 || pos2.y + shapeSizePx > screenHeightPx) velocity2 = Offset(velocity2.x, -velocity2.y)

            delay(16L) // roughly 60fps
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        RotatingDodecagon(
            size = 150.dp,
            color = Color(0xFFBB86FC).copy(alpha = 0.13f),
            modifier = Modifier.offset { IntOffset(pos1.x.toInt(), pos1.y.toInt()) },
            pivot = Alignment.TopStart
        )
        RotatingDodecagon(
            size = 150.dp,
            color = Color(0xFF03DAC5).copy(alpha = 0.13f),
            modifier = Modifier.offset { IntOffset(pos2.x.toInt(), pos2.y.toInt()) },
            pivot = Alignment.TopStart
        )
    }
}

fun previewResult(expr: String): String {
    val evaluated = expr
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace("%", "/100")
    val result = Expression(evaluated).calculate()
    return if (result.isNaN()) "" else result.toString()
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun CalculatorWithTabs() {
    val tabTitles = listOf("Simple", "Scientific")
    val pagerState = rememberPagerState()
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedBackground()
        Column {
            TabRow(
                selectedTabIndex = pagerState.currentPage,
                indicator = { tabPositions ->
                }
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                        text = { Text(title) }
                    )
                }
            }
            HorizontalPager(
                count = tabTitles.size,
                state = pagerState,
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top
            ) { page ->
                when (page) {
                    0 -> CalculatorAppWithVibrantButtons()
                    1 -> ScientificCalculator()
                }
            }
        }
    }
}

@Composable
fun CalculatorAppWithVibrantButtons() {
    var expression by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("") }
    var clearDisplayOnNext by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = expression,
            color = Color(0xFF3A3A3A),
            fontSize = 32.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, end = 16.dp, bottom = 4.dp),
            textAlign = TextAlign.Right
        )
        Text(
            text = result,
            color = Color(0xFF018786),
            fontSize = 60.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp, bottom = 8.dp),
            textAlign = TextAlign.Right
        )
        val buttonRows = listOf(
            listOf("AC", "%", "⌫", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "=")
        )
        val buttonColors = mapOf(
            "AC" to Color(0xFFE53935),
            "⌫" to Color(0xFFEF5350),
            "%" to Color(0xFF8E24AA),
            "÷" to Color(0xFF3949AB),
            "×" to Color(0xFF1E88E5),
            "−" to Color(0xFF039BE5),
            "+" to Color(0xFF00ACC1),
            "=" to Color(0xFF43A047),
            "default" to Color(0xFFFB8C00)
        )
        buttonRows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                row.forEach { label ->
                    val bgColor = buttonColors[label] ?: buttonColors["default"]!!
                    Button(
                        onClick = {
                            when (label) {
                                in "0".."9", "00", "." -> {
                                    if (clearDisplayOnNext) {
                                        input = if (label == ".") "0." else label
                                        clearDisplayOnNext = false
                                    } else {
                                        input = if (input == "0" && label != ".") label else input + label
                                    }
                                    expression += label
                                    result = previewResult(expression)
                                }
                                "AC" -> {
                                    input = "0"
                                    expression = ""
                                    result = ""
                                }
                                "⌫" -> {
                                    input = if (input.length > 1) input.dropLast(1) else "0"
                                    expression = if (expression.isNotEmpty()) expression.dropLast(1) else ""
                                    result = previewResult(expression)
                                }
                                "+", "−", "×", "÷" -> {
                                    expression += label
                                    input = ""
                                    clearDisplayOnNext = false
                                    result = previewResult(expression)
                                }
                                "=" -> {
                                    result = previewResult(expression)
                                    input = result
                                    expression = ""
                                }
                                "%" -> {
                                    expression += "%"
                                    result = previewResult(expression)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).aspectRatio(1f).padding(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = Color.White),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 12.dp)
                    ) {
                        Text(text = label, fontSize = 24.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ScientificCalculator() {
    var expression by remember { mutableStateOf("") }
    var input by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("") }
    var clearDisplayOnNext by remember { mutableStateOf(false) }


    val scientificButtons = listOf(
        listOf("=", "AC", "cos(", "tan(", "⌫"),
        listOf("%", "√(", "sin(", "log(", "ln("),
        listOf("π", "^", "e", "(", ")"),
        listOf("7", "8", "9", "÷", "×"),
        listOf("4", "5", "6", "−", "+"),
        listOf("1", "2", "3", "0", "00")
    )

    val buttonColors = mapOf(
        "AC" to Color(0xFFE53935),
        "⌫" to Color(0xFFEF5350),
        "%" to Color(0xFF8E24AA),
        "÷" to Color(0xFF3949AB),
        "×" to Color(0xFF1E88E5),
        "−" to Color(0xFF039BE5),
        "+" to Color(0xFF00ACC1),
        "=" to Color(0xFF43A047),
        "default" to Color(0xFFFB8C00)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
    ) {
        Text(
            text = expression,
            color = Color(0xFF3A3A3A),
            fontSize = 32.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, end = 16.dp, bottom = 4.dp),
            textAlign = TextAlign.Right
        )
        Text(
            text = result,
            color = Color(0xFF018786),
            fontSize = 60.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp, bottom = 8.dp),
            textAlign = TextAlign.Right
        )
        Spacer(modifier = Modifier.weight(1f))

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = {
                items(scientificButtons.flatten()) { label ->
                    val bgColor = buttonColors[label] ?: buttonColors["default"]!!
                    Button(
                        onClick = {
                            when (label) {
                                "AC" -> {
                                    expression = ""
                                    input = "0"
                                    result = ""
                                }
                                "⌫" -> {
                                    expression = expression.dropLast(1)
                                    if (expression.isEmpty()) input = "0"
                                    else input = expression
                                    result = ""
                                }
                                "=" -> result = previewResult(expression)
                                "%" -> expression += "*0.01"
                                "π" -> expression += "pi"
                                "e" -> expression += "e"
                                else -> expression += label
                            }
                        },
                        modifier = Modifier
                            .height(70.dp)
                            .width(70.dp),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(containerColor = bgColor, contentColor = Color.White),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp, pressedElevation = 10.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontSize = 17.sp,
                                textAlign = TextAlign.Left,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    CalculatorWithTabs()
}
