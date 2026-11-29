package ir.miladmedia.naghashak

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

fun DrawScope.drawTemplateOverlay(template: ColoringTemplate) {
    val lineColor = Color(0xFF2B2D42)
    val stroke = Stroke(width = 8f)
    val w = size.width
    val h = size.height

    when (template) {
        ColoringTemplate.BLANK -> Unit

        ColoringTemplate.SUN_AND_CLOUD -> {
            val sunCenter = Offset(w * 0.28f, h * 0.25f)
            drawCircle(color = lineColor, radius = w * 0.12f, center = sunCenter, style = stroke)
            for (i in 0 until 8) {
                val angle = Math.toRadians((i * 45).toDouble())
                val start = Offset(
                    sunCenter.x + (w * 0.15f * Math.cos(angle)).toFloat(),
                    sunCenter.y + (w * 0.15f * Math.sin(angle)).toFloat()
                )
                val end = Offset(
                    sunCenter.x + (w * 0.21f * Math.cos(angle)).toFloat(),
                    sunCenter.y + (w * 0.21f * Math.sin(angle)).toFloat()
                )
                drawLine(color = lineColor, start = start, end = end, strokeWidth = 7f)
            }
            drawCircle(color = lineColor, radius = w * 0.11f, center = Offset(w * 0.62f, h * 0.45f), style = stroke)
            drawCircle(color = lineColor, radius = w * 0.14f, center = Offset(w * 0.74f, h * 0.43f), style = stroke)
            drawCircle(color = lineColor, radius = w * 0.10f, center = Offset(w * 0.85f, h * 0.46f), style = stroke)
        }

        ColoringTemplate.HOUSE -> {
            val left = w * 0.22f
            val right = w * 0.78f
            val top = h * 0.42f
            val bottom = h * 0.78f
            drawRect(
                color = lineColor,
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top),
                style = stroke
            )
            val roof = Path().apply {
                moveTo(left - 25f, top)
                lineTo(w * 0.5f, h * 0.22f)
                lineTo(right + 25f, top)
                close()
            }
            drawPath(path = roof, color = lineColor, style = stroke)
            drawRect(
                color = lineColor,
                topLeft = Offset(w * 0.43f, h * 0.58f),
                size = Size(w * 0.14f, h * 0.20f),
                style = stroke
            )
            drawCircle(color = lineColor, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.34f), style = stroke)
        }

        ColoringTemplate.FISH -> {
            drawOval(
                color = lineColor,
                topLeft = Offset(w * 0.25f, h * 0.36f),
                size = Size(w * 0.55f, h * 0.28f),
                style = stroke
            )
            val tail = Path().apply {
                moveTo(w * 0.25f, h * 0.50f)
                lineTo(w * 0.10f, h * 0.38f)
                lineTo(w * 0.10f, h * 0.62f)
                close()
            }
            drawPath(path = tail, color = lineColor, style = stroke)
            drawCircle(color = lineColor, radius = 14f, center = Offset(w * 0.68f, h * 0.47f), style = stroke)
        }
    }
}
