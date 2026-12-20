package com.shortdrama.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shortdrama.app.ui.theme.ExtraColorsProvider

/**
 * Deterministic pseudo-random value in the range -1f..1f for a given seed.
 * Using a hash of the index keeps the "wobble" stable across recompositions
 * while still looking hand-drawn and slightly irregular.
 */
private fun wobble(seed: Int, index: Int): Float {
    var h = seed * 374761393 + index * 668265263
    h = (h xor (h ushr 13)) * 1274126177
    h = h xor (h ushr 16)
    return ((h and 0x7FFFFFFF) / 1073741823.5f) - 1f
}

/**
 * Draws a hand-drawn, slightly wobbly rounded rectangle outline around the content.
 *
 * The outline is stroked only (never filled) and the content itself is not clipped,
 * so children can overflow the sketched border freely.
 */
@Composable
fun Modifier.sketchOutline(
    color: Color? = null,
    strokeWidth: Dp = 2.dp,
    cornerRadius: Dp = 16.dp,
    seed: Int = 7,
): Modifier {
    val resolved = color ?: MaterialTheme.colorScheme.outline
    return this.drawBehind { drawSketchOutline(resolved, strokeWidth, cornerRadius, seed) }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSketchOutline(
    color: Color,
    strokeWidth: Dp,
    cornerRadius: Dp,
    seed: Int,
) {
    val inset = strokeWidth.toPx()
    val left = inset
    val top = inset
    val right = size.width - inset
    val bottom = size.height - inset
    if (right <= left || bottom <= top) return

    val radius = cornerRadius.toPx().coerceAtMost(minOf((right - left) / 2f, (bottom - top) / 2f))
    val jitter = 1.2.dp.toPx()

    // Slight per-corner offsets give the hand-drawn feel.
    val j0 = Offset(wobble(seed, 0) * jitter, wobble(seed, 1) * jitter)
    val j1 = Offset(wobble(seed, 2) * jitter, wobble(seed, 3) * jitter)
    val j2 = Offset(wobble(seed, 4) * jitter, wobble(seed, 5) * jitter)
    val j3 = Offset(wobble(seed, 6) * jitter, wobble(seed, 7) * jitter)

    val path = Path().apply {
        // Start on the top edge, a little after the top-left corner.
        moveTo(left + radius + j0.x, top + j0.y)
        lineTo(right - radius + j1.x, top + j1.y)

        // Top-right corner
        quadraticTo(
            right + j1.x, top + j1.y,
            right + j1.x, top + radius + j1.y,
        )
        lineTo(right + j2.x, bottom - radius + j2.y)

        // Bottom-right corner
        quadraticTo(
            right + j2.x, bottom + j2.y,
            right - radius + j2.x, bottom + j2.y,
        )
        lineTo(left + radius + j3.x, bottom + j3.y)

        // Bottom-left corner
        quadraticTo(
            left + j3.x, bottom + j3.y,
            left + j3.x, bottom - radius + j3.y,
        )
        lineTo(left + j0.x, top + radius + j0.y)

        // Top-left corner
        quadraticTo(
            left + j0.x, top + j0.y,
            left + radius + j0.x, top + j0.y,
        )
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

/**
 * A wavy, hand-drawn squiggle line placed under a section heading.
 */
@Composable
fun SketchUnderline(
    color: Color? = null,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 3.dp,
) {
    val resolved = color ?: ExtraColorsProvider.current.accentRed
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(strokeWidth * 2f)
            .offset(y = 2.dp)
            .drawBehind {
                val amplitude = strokeWidth.toPx() * 0.9f
                val step = size.width / 6f
                val path = Path().apply {
                    moveTo(0f, size.height / 2f)
                    var x = 0f
                    var up = true
                    while (x < size.width) {
                        val nextX = (x + step).coerceAtMost(size.width)
                        val controlY = if (up) {
                            size.height / 2f - amplitude
                        } else {
                            size.height / 2f + amplitude
                        }
                        quadraticTo(
                            (x + nextX) / 2f, controlY,
                            nextX, size.height / 2f,
                        )
                        x = nextX
                        up = !up
                    }
                }
                drawPath(
                    path = path,
                    color = resolved,
                    style = Stroke(
                        width = strokeWidth.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            },
    )
}
