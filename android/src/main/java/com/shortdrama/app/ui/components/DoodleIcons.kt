package com.shortdrama.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shortdrama.app.ui.theme.BrandLogoRed

enum class DoodleIcon {
    Home,
    Clips,
    Downloads,
    You,
    Search,
    Mic,
    Back,
}

private fun DoodleIcon.rotation(): Float = when (this) {
    DoodleIcon.Home -> -6f
    DoodleIcon.Clips -> 3f
    DoodleIcon.Downloads -> -3f
    DoodleIcon.You -> 5f
    DoodleIcon.Search -> 4f
    DoodleIcon.Mic -> -4f
    DoodleIcon.Back -> 3f
}

private fun DrawScope.stroke(
    path: Path,
    color: Color,
    width: Dp,
    fill: Boolean = false,
) {
    if (fill) {
        drawPath(path, color)
    } else {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = width.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

private fun DrawScope.homeIcon(color: Color, width: Dp) {
    val roof = Path().apply {
        moveTo(3.4f, 11.6f)
        quadraticTo(12f, 2.6f, 20.6f, 11.4f)
    }
    val walls = Path().apply {
        moveTo(6.2f, 9.4f)
        lineTo(6.0f, 19.6f)
        moveTo(17.9f, 9.3f)
        lineTo(18.1f, 19.5f)
        moveTo(6.0f, 19.6f)
        lineTo(18.1f, 19.5f)
    }
    val heart = Path().apply {
        moveTo(12.1f, 17.6f)
        cubicTo(10.3f, 15.7f, 8.9f, 14.4f, 8.9f, 13.0f)
        cubicTo(8.9f, 11.9f, 9.7f, 11.1f, 10.7f, 11.1f)
        cubicTo(11.3f, 11.1f, 11.8f, 11.4f, 12.1f, 11.9f)
        cubicTo(12.4f, 11.4f, 12.9f, 11.1f, 13.5f, 11.1f)
        cubicTo(14.5f, 11.1f, 15.3f, 11.9f, 15.3f, 13.0f)
        cubicTo(15.3f, 14.4f, 13.9f, 15.7f, 12.1f, 17.6f)
        close()
    }
    stroke(roof, color, width)
    stroke(walls, color, width)
    stroke(heart, color, width)
}

private fun DrawScope.clipsIcon(color: Color, width: Dp) {
    val frame = Path().apply {
        moveTo(4.2f, 6.2f)
        lineTo(19.9f, 6.0f)
        lineTo(20.0f, 18.4f)
        lineTo(4.0f, 18.6f)
        close()
    }
    val sprockets = Path().apply {
        moveTo(6.0f, 8.2f); lineTo(7.6f, 8.2f)
        moveTo(6.0f, 11.4f); lineTo(7.6f, 11.4f)
        moveTo(6.0f, 14.6f); lineTo(7.6f, 14.6f)
        moveTo(16.4f, 8.1f); lineTo(18.0f, 8.1f)
        moveTo(16.4f, 11.4f); lineTo(18.0f, 11.4f)
        moveTo(16.4f, 14.7f); lineTo(18.0f, 14.7f)
    }
    val play = Path().apply {
        moveTo(10.2f, 9.6f)
        lineTo(15.4f, 12.1f)
        lineTo(10.2f, 14.6f)
        close()
    }
    stroke(frame, color, width)
    stroke(sprockets, color, width)
    stroke(play, color, width, fill = true)
}

private fun DrawScope.downloadsIcon(color: Color, width: Dp) {
    val arrow = Path().apply {
        moveTo(12f, 3.8f)
        lineTo(12.2f, 13.6f)
    }
    val head = Path().apply {
        moveTo(8.0f, 10.1f)
        lineTo(12.2f, 13.8f)
        lineTo(16.2f, 9.9f)
    }
    val tray = Path().apply {
        moveTo(4.0f, 13.6f)
        lineTo(4.0f, 19.7f)
        lineTo(20.1f, 19.7f)
        lineTo(20.1f, 13.5f)
    }
    stroke(arrow, color, width)
    stroke(head, color, width)
    stroke(tray, color, width)
}

private fun DrawScope.youIcon(color: Color, width: Dp) {
    val head = Path().apply {
        moveTo(12.0f, 4.4f)
        cubicTo(14.4f, 4.4f, 16.1f, 6.2f, 16.1f, 8.7f)
        cubicTo(16.1f, 11.2f, 14.4f, 13.0f, 12.0f, 13.0f)
        cubicTo(9.6f, 13.0f, 7.9f, 11.2f, 7.9f, 8.7f)
        cubicTo(7.9f, 6.2f, 9.6f, 4.4f, 12.0f, 4.4f)
        close()
    }
    val ears = Path().apply {
        moveTo(6.6f, 7.4f)
        cubicTo(5.7f, 7.6f, 5.1f, 8.6f, 5.3f, 9.5f)
        cubicTo(5.5f, 10.4f, 6.5f, 10.8f, 7.3f, 10.5f)
        moveTo(17.4f, 7.4f)
        cubicTo(18.3f, 7.6f, 18.9f, 8.6f, 18.7f, 9.5f)
        cubicTo(18.5f, 10.4f, 17.5f, 10.8f, 16.7f, 10.5f)
    }
    val body = Path().apply {
        moveTo(5.4f, 20.4f)
        quadraticTo(12.0f, 12.6f, 18.6f, 20.4f)
    }
    stroke(head, color, width)
    stroke(ears, color, width)
    stroke(body, color, width)
}

private fun DrawScope.searchIcon(color: Color, width: Dp) {
    val lens = Path().apply {
        moveTo(15.9f, 9.3f)
        quadraticTo(15.1f, 4.2f, 10.0f, 4.3f)
        quadraticTo(4.8f, 4.4f, 4.6f, 9.5f)
        quadraticTo(4.5f, 14.6f, 9.8f, 14.8f)
        quadraticTo(14.9f, 15.0f, 15.9f, 9.3f)
        close()
    }
    val handle = Path().apply {
        moveTo(14.5f, 14.9f)
        lineTo(19.8f, 20.1f)
    }
    stroke(lens, color, width)
    stroke(handle, color, width)
}

private fun DrawScope.micIcon(color: Color, width: Dp) {
    val capsule = Path().apply {
        moveTo(9.2f, 10.2f)
        lineTo(9.2f, 6.6f)
        cubicTo(9.2f, 5.0f, 10.4f, 4.0f, 12.0f, 4.0f)
        cubicTo(13.6f, 4.0f, 14.8f, 5.0f, 14.8f, 6.6f)
        lineTo(14.8f, 10.2f)
        cubicTo(14.8f, 11.7f, 13.6f, 12.8f, 12.0f, 12.8f)
        cubicTo(10.4f, 12.8f, 9.2f, 11.7f, 9.2f, 10.2f)
        close()
    }
    val cradle = Path().apply {
        moveTo(6.6f, 11.4f)
        quadraticTo(6.8f, 17.2f, 12.0f, 17.2f)
        quadraticTo(17.2f, 17.2f, 17.4f, 11.4f)
    }
    val stand = Path().apply {
        moveTo(12.0f, 17.2f)
        lineTo(12.0f, 20.2f)
        moveTo(8.8f, 20.2f)
        lineTo(15.2f, 20.2f)
    }
    stroke(capsule, color, width)
    stroke(cradle, color, width)
    stroke(stand, color, width)
}

private fun DrawScope.backIcon(color: Color, width: Dp) {
    val arrow = Path().apply {
        moveTo(19.2f, 12.0f)
        lineTo(5.0f, 12.2f)
    }
    val head = Path().apply {
        moveTo(10.4f, 7.0f)
        lineTo(4.8f, 12.1f)
        lineTo(10.6f, 17.2f)
    }
    stroke(arrow, color, width)
    stroke(head, color, width)
}

@Composable
fun DoodleIconImage(
    icon: DoodleIcon,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF2B1A12),
    strokeWidth: Dp = 2.5.dp,
    size: Dp = 26.dp,
) {
    Canvas(modifier.size(size)) {
        val factor = this.size.minDimension / 24f
        rotate(icon.rotation(), pivot = Offset(this.size.width / 2f, this.size.height / 2f)) {
            scale(factor, factor, pivot = Offset.Zero) {
                when (icon) {
                    DoodleIcon.Home -> homeIcon(tint, strokeWidth)
                    DoodleIcon.Clips -> clipsIcon(tint, strokeWidth)
                    DoodleIcon.Downloads -> downloadsIcon(tint, strokeWidth)
                    DoodleIcon.You -> youIcon(tint, strokeWidth)
                    DoodleIcon.Search -> searchIcon(tint, strokeWidth)
                    DoodleIcon.Mic -> micIcon(tint, strokeWidth)
                    DoodleIcon.Back -> backIcon(tint, strokeWidth)
                }
            }
        }
    }
}

@Composable
fun DoodleLogo(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
) {
    Canvas(modifier.size(size)) {
        val factor = this.size.minDimension / 24f
        val funnel = Path().apply {
            moveTo(3.4f, 5.4f)
            quadraticTo(12f, 4.0f, 20.6f, 5.4f)
            quadraticTo(15.4f, 10.6f, 12.8f, 16.8f)
            lineTo(12.8f, 20.4f)
            lineTo(11.2f, 20.4f)
            lineTo(11.2f, 16.8f)
            quadraticTo(8.6f, 10.6f, 3.4f, 5.4f)
            close()
        }
        val play = Path().apply {
            moveTo(9.0f, 6.6f)
            lineTo(15.4f, 10.0f)
            lineTo(9.0f, 13.4f)
            close()
        }
        scale(factor, factor, pivot = Offset.Zero) {
            stroke(funnel, BrandLogoRed, 2.4.dp)
            stroke(play, BrandLogoRed, 2.4.dp, fill = true)
        }
    }
}
