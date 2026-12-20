package com.shortdrama.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shortdrama.app.R
import com.shortdrama.app.ui.theme.ExtraColorsProvider

@Composable
fun PlayerControls(
    isPlaying: Boolean,
    positionMs: Float,
    durationMs: Float,
    onPlayPause: () -> Unit,
    onSeek: (fraction: Float) -> Unit,
    onSkipNext: () -> Unit,
    onFullscreenToggle: () -> Unit,
    isFullscreen: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extraColors = ExtraColorsProvider.current

    Box(modifier = modifier) {
        // Top bar with the back button.
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0x66000000))
                .clickable { onBack() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.cd_back),
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }

        // Center play / pause.
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0x66000000))
                .clickable { onPlayPause() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(
                    if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play_circle,
                ),
                contentDescription = stringResource(
                    if (isPlaying) R.string.cd_pause else R.string.cd_play,
                ),
                tint = Color.White,
                modifier = Modifier.size(40.dp),
            )
        }

        // Bottom bar with seek bar, times and secondary actions.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0x99000000))
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            SeekBar(
                positionMs = positionMs,
                durationMs = durationMs,
                accentColor = extraColors.accentRed,
                onSeek = onSeek,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatPlaybackTime(positionMs),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                    )
                    Text(
                        text = " / ${formatPlaybackTime(durationMs)}",
                        fontSize = 12.sp,
                        color = Color(0xFFBFA896),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_skip_next),
                        contentDescription = stringResource(R.string.cd_skip_next),
                        tint = Color.White,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onSkipNext() },
                    )
                    Icon(
                        painter = painterResource(
                            if (isFullscreen) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen,
                        ),
                        contentDescription = stringResource(
                            if (isFullscreen) R.string.cd_fullscreen_exit else R.string.cd_fullscreen,
                        ),
                        tint = Color.White,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onFullscreenToggle() },
                    )
                }
            }
        }
    }
}

@Composable
private fun SeekBar(
    positionMs: Float,
    durationMs: Float,
    accentColor: Color,
    onSeek: (fraction: Float) -> Unit,
) {
    var dragFraction by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(-1f) }

    val fraction = if (dragFraction >= 0f) {
        dragFraction
    } else if (durationMs > 0f) {
        (positionMs / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onSeek((offset.x / size.width).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (size.width > 0) {
                            dragFraction = (offset.x / size.width).coerceIn(0f, 1f)
                        }
                    },
                    onDragEnd = {
                        if (dragFraction >= 0f) {
                            onSeek(dragFraction)
                        }
                        dragFraction = -1f
                    },
                    onHorizontalDrag = { change, _ ->
                        if (size.width > 0) {
                            dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                        }
                    },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0x55FFFFFF)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accentColor),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .height(4.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(accentColor),
            )
        }
    }
}

private fun formatPlaybackTime(millis: Float): String {
    val totalSeconds = (millis / 1000f).toInt().coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}
