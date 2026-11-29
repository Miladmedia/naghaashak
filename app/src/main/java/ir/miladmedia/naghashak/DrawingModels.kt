package ir.miladmedia.naghashak

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

data class StrokePath(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val isEraser: Boolean = false
)

enum class ColoringTemplate(val title: String) {
    BLANK("بوم آزاد"),
    SUN_AND_CLOUD("خورشید و ابر"),
    HOUSE("خانه کوچک"),
    FISH("ماهی کوچولو")
}
