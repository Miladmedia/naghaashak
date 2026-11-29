package ir.miladmedia.naghashak

import android.app.Activity
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme {
                    NaghashakApp()
                }
            }
        }
    }
}

@Composable
fun NaghashakApp() {
    val context = LocalContext.current
    val activity = context as? Activity

    val paletteColors = listOf(
        Color(0xFFE63946),
        Color(0xFFF77F00),
        Color(0xFFFCBF49),
        Color(0xFF2A9D8F),
        Color(0xFF43AA8B),
        Color(0xFF3A86FF),
        Color(0xFF8338EC),
        Color(0xFFFF6B9D),
        Color(0xFF7F4F24),
        Color(0xFF1D3557)
    )

    var selectedColor by remember { mutableStateOf(paletteColors.first()) }
    var brushWidth by remember { mutableFloatStateOf(18f) }
    var isEraser by remember { mutableStateOf(false) }
    var selectedTemplate by remember { mutableStateOf(ColoringTemplate.BLANK) }

    val paths = remember { mutableStateListOf<StrokePath>() }
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    var isChildLocked by remember { mutableStateOf(false) }
    var showPinGuideDialog by remember { mutableStateOf(false) }
    var unlockProgress by remember { mutableFloatStateOf(0f) }
    var isPressingUnlock by remember { mutableStateOf(false) }

    BackHandler(enabled = isChildLocked) {
        // در حالت قفل کودک دکمه بازگشت غیرفعال است
    }

    LaunchedEffect(isChildLocked) {
        activity?.let { setImmersiveMode(it, isChildLocked) }
    }

    LaunchedEffect(isPressingUnlock) {
        if (isPressingUnlock) {
            val steps = 30
            for (i in 1..steps) {
                delay(100)
                if (!isPressingUnlock) break
                unlockProgress = i / steps.toFloat()
            }
            if (unlockProgress >= 1f) {
                isChildLocked = false
                unlockProgress = 0f
                isPressingUnlock = false
            }
        } else {
            unlockProgress = 0f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF2))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "🎨 نقاشک",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2B2D42)
            )

            if (!isChildLocked) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = {
                            if (canvasSize.width > 0 && canvasSize.height > 0) {
                                val bmp = renderCanvasToBitmap(canvasSize, paths, selectedTemplate)
                                saveBitmapToGallery(context, bmp)
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("ذخیره", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            isChildLocked = true
                            showPinGuideDialog = true
                            activity?.startLockTask()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A9D8F)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("🔒 قفل کودک", fontSize = 13.sp)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFFFE5E5))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isPressingUnlock = true
                                    tryAwaitRelease()
                                    isPressingUnlock = false
                                }
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isPressingUnlock) "در حال باز کردن... ${(unlockProgress * 100).toInt()}%" else "🔓 نگه دارید (۳ ثانیه)",
                        color = Color(0xFFD90429),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!isChildLocked) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColoringTemplate.entries.forEach { template ->
                    FilterChip(
                        selected = selectedTemplate == template,
                        onClick = { selectedTemplate = template },
                        label = { Text(template.title, fontSize = 13.sp) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .border(2.dp, Color(0xFFE9ECEF), RoundedCornerShape(24.dp))
                .onSizeChanged { canvasSize = it }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedColor, brushWidth, isEraser) {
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
                                    paths.add(
                                        StrokePath(
                                            points = currentPoints,
                                            color = if (isEraser) Color.White else selectedColor,
                                            strokeWidth = if (isEraser) 42f else brushWidth,
                                            isEraser = isEraser
                                        )
                                    )
                                    currentPoints = emptyList()
                                }
                            }
                        )
                    }
            ) {
                drawRect(color = Color.White)

                paths.forEach { stroke ->
                    drawSmoothPath(stroke.points, stroke.color, stroke.strokeWidth)
                }

                if (currentPoints.isNotEmpty()) {
                    drawSmoothPath(
                        currentPoints,
                        if (isEraser) Color.White else selectedColor,
                        if (isEraser) 42f else brushWidth
                    )
                }

                drawTemplateOverlay(selectedTemplate)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                paletteColors.forEach { color ->
                    val isSelected = !isEraser && selectedColor == color
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 42.dp else 34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) Color.Black else Color.LightGray,
                                shape = CircleShape
                            )
                            .clickable {
                                isEraser = false
                                selectedColor = color
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(10f to 22.dp, 20f to 28.dp, 34f to 34.dp).forEach { (widthVal, circleSize) ->
                        Box(
                            modifier = Modifier
                                .size(circleSize)
                                .clip(CircleShape)
                                .background(if (!isEraser && brushWidth == widthVal) selectedColor else Color.LightGray)
                                .clickable {
                                    isEraser = false
                                    brushWidth = widthVal
                                }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isEraser,
                        onClick = { isEraser = !isEraser },
                        label = { Text("پاک‌کن") }
                    )

                    OutlinedButton(
                        onClick = { if (paths.isNotEmpty()) paths.removeAt(paths.lastIndex) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("↩️ قبلی")
                    }

                    if (!isChildLocked) {
                        OutlinedButton(
                            onClick = { paths.clear() },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("🗑️")
                        }
                    }
                }
            }
        }
    }

    if (showPinGuideDialog) {
        AlertDialog(
            onDismissRequest = { showPinGuideDialog = false },
            title = { Text("قفل کودک فعال شد 🔒", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "منوهای حساس قفل شدند و صفحه تمام‌صفحه شد.\n\n" +
                    "نکته برای والدین: اگر می‌خواهید دکمه خانه (Home) گوشی هم کاملاً قفل شود، در منوی برنامه‌های اخیر گوشی، آیکون «نقاشک» را لمس کرده و گزینه Pin (پین کردن) را بزنید.\n\n" +
                    "برای خروج از حالت قفل، دکمه قرمز بالای صفحه را ۳ ثانیه نگه دارید."
                )
            },
            confirmButton = {
                Button(onClick = { showPinGuideDialog = false }) {
                    Text("متوجه شدم")
                }
            }
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSmoothPath(
    points: List<Offset>,
    color: Color,
    strokeWidth: Float
) {
    if (points.size == 1) {
        drawCircle(color = color, radius = strokeWidth / 2f, center = points.first())
        return
    }
    val path = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) {
            lineTo(points[i].x, points[i].y)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun renderCanvasToBitmap(
    size: IntSize,
    paths: List<StrokePath>,
    template: ColoringTemplate
): Bitmap {
    val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val paint = android.graphics.Paint().apply {
        isAntiAlias = true
        style = android.graphics.Paint.Style.STROKE
        strokeCap = android.graphics.Paint.Cap.ROUND
        strokeJoin = android.graphics.Paint.Join.ROUND
    }

    paths.forEach { stroke ->
        paint.color = stroke.color.toArgb()
        paint.strokeWidth = stroke.strokeWidth
        if (stroke.points.size == 1) {
            paint.style = android.graphics.Paint.Style.FILL
            canvas.drawCircle(stroke.points[0].x, stroke.points[0].y, stroke.strokeWidth / 2f, paint)
            paint.style = android.graphics.Paint.Style.STROKE
        } else if (stroke.points.size > 1) {
            val androidPath = android.graphics.Path().apply {
                moveTo(stroke.points[0].x, stroke.points[0].y)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x, stroke.points[i].y)
                }
            }
            canvas.drawPath(androidPath, paint)
        }
    }
    return bitmap
}
