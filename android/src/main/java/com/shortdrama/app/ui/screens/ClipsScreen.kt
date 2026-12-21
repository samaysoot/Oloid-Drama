package com.shortdrama.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.shortdrama.app.R
import com.shortdrama.app.data.Clip
import com.shortdrama.app.data.DramaRepositoryProvider
import com.shortdrama.app.data.stream.StreamLoader
import com.shortdrama.app.ui.theme.ExtraColorsProvider
import kotlinx.coroutines.delay

private const val FLASH_DURATION_MS = 600L
private const val HEART_POP_DURATION_MS = 900L

@Composable
fun ClipsScreen(
    onDramaClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extraColors = ExtraColorsProvider.current

    var clips by remember { mutableStateOf<List<Clip>>(emptyList()) }
    var likedClips by remember { mutableStateOf(setOf<String>()) }
    var isMuted by remember { mutableStateOf(false) }
    var flashIconRes by remember { mutableStateOf<Int?>(null) }
    var heartPopClipId by remember { mutableStateOf<String?>(null) }

    // Players are kept in a snapshot map so the pager can attach them to the
    // PlayerView as soon as the page is composed.
    val players = remember { mutableStateMapOf<Int, ExoPlayer>() }
    val pagerState = rememberPagerState(pageCount = { clips.size })

    LaunchedEffect(Unit) {
        clips = DramaRepositoryProvider.instance.getClips()
    }

    // Apply the global mute state to every live player.
    LaunchedEffect(isMuted) {
        players.values.forEach { player -> player.volume = if (isMuted) 0f else 1f }
    }

    // Clear the centre flash icon shortly after it appears.
    LaunchedEffect(flashIconRes) {
        if (flashIconRes != null) {
            delay(FLASH_DURATION_MS)
            flashIconRes = null
        }
    }

    // Pause everything when the app goes to the background.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                players.values.forEach { it.pause() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (clips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Loading clips...",
                    color = Color.White,
                    fontSize = 15.sp,
                )
            }
        } else {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
            ) { page ->
                val clip = clips[page]
                val player = remember(page) {
                    ExoPlayer.Builder(context).build().apply {
                        repeatMode = Player.REPEAT_MODE_ALL
                        volume = if (isMuted) 0f else 1f
                    }
                }
                var isLoading by remember(clip.id) { mutableStateOf(true) }
                var hasError by remember(clip.id) { mutableStateOf(false) }
                var retryKey by remember(clip.id) { mutableStateOf(0) }

                DisposableEffect(page, player) {
                    players[page] = player
                    onDispose {
                        players.remove(page)
                        player.release()
                    }
                }

                // Resolve the YouTube stream (with the MP4 fallback) and attach it.
                LaunchedEffect(clip.id, retryKey) {
                    isLoading = true
                    hasError = false
                    val stream = StreamLoader.resolveClip(clip)
                    if (stream == null) {
                        hasError = true
                        isLoading = false
                    } else {
                        StreamLoader.prepare(player, context, stream)
                        isLoading = false
                    }
                }

                // Only the visible page plays; the preloaded next one stays paused.
                LaunchedEffect(pagerState.currentPage, player) {
                    player.playWhenReady = page == pagerState.currentPage
                }

                ClipPage(
                    clip = clip,
                    player = player,
                    isLoading = isLoading,
                    hasError = hasError,
                    isLiked = clip.id in likedClips,
                    isMuted = isMuted,
                    flashIconRes = flashIconRes,
                    showHeartPop = heartPopClipId == clip.id,
                    onTap = {
                        if (player.isPlaying) {
                            player.pause()
                            flashIconRes = R.drawable.ic_pause
                        } else {
                            player.play()
                            flashIconRes = R.drawable.ic_play_circle
                        }
                    },
                    onDoubleTap = {
                        likedClips = likedClips + clip.id
                        heartPopClipId = clip.id
                    },
                    onToggleLike = {
                        likedClips = if (clip.id in likedClips) {
                            likedClips - clip.id
                        } else {
                            likedClips + clip.id
                        }
                    },
                    onToggleMute = {
                        isMuted = !isMuted
                    },
                    onRetry = { retryKey++ },
                    onWatchFullDrama = { onDramaClick(clip.dramaId) },
                )
            }
        }

        // Thin red progress line along the very bottom of the feed.
        ClipProgressLine(
            player = players[pagerState.currentPage],
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp),
        )
    }
}

@Composable
private fun ClipPage(
    clip: Clip,
    player: ExoPlayer?,
    isLoading: Boolean,
    hasError: Boolean,
    isLiked: Boolean,
    isMuted: Boolean,
    flashIconRes: Int?,
    showHeartPop: Boolean,
    onTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleMute: () -> Unit,
    onRetry: () -> Unit,
    onWatchFullDrama: () -> Unit,
) {
    val extraColors = ExtraColorsProvider.current
    val interactionSource = remember { MutableInteractionSource() }
    val heartScale = remember { Animatable(1f) }

    LaunchedEffect(showHeartPop) {
        if (showHeartPop) {
            heartScale.snapTo(0.6f)
            heartScale.animateTo(
                targetValue = 1.3f,
                animationSpec = tween(durationMillis = 250, easing = LinearEasing),
            )
            heartScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 250, easing = LinearEasing),
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(clip.id) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { onDoubleTap() },
                )
            },
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    this.player = player
                }
            },
            update = { view -> view.player = player },
            modifier = Modifier.fillMaxSize(),
        )

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        if (hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Video load nahi hua",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Box(
                        modifier = Modifier
                            .padding(top = 14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x33FFFFFF))
                            .clickable { onRetry() }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "Retry",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                        )
                    }
                }
            }
        }

        // Right side actions.
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (showHeartPop) {
                    Icon(
                        painter = painterResource(R.drawable.ic_heart),
                        contentDescription = null,
                        tint = extraColors.accentRed,
                        modifier = Modifier
                            .size(96.dp)
                            .scale(heartScale.value),
                    )
                }
            }

            ClipAction(
                iconRes = R.drawable.ic_heart,
                contentDescription = stringResource(R.string.cd_like),
                tint = if (isLiked) extraColors.accentRed else Color.White,
                count = clip.likeCount + if (isLiked) 1 else 0,
                onClick = onToggleLike,
            )
            ClipAction(
                iconRes = if (isMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_on,
                contentDescription = stringResource(
                    if (isMuted) R.string.cd_volume_off else R.string.cd_volume_on,
                ),
                tint = Color.White,
                count = null,
                onClick = onToggleMute,
            )
        }

        // Bottom-left overlay.
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xCC000000)),
                    ),
                )
                .padding(horizontal = 16.dp)
                .padding(top = 40.dp, bottom = 88.dp),
        ) {
            Text(
                text = clip.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x33FFFFFF))
                    .clickable { onWatchFullDrama() }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "Watch full drama",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                )
            }
        }

        // Centre flash for play / pause.
        if (flashIconRes != null) {
            Icon(
                painter = painterResource(flashIconRes),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(72.dp),
            )
        }
    }
}

@Composable
private fun ClipAction(
    iconRes: Int,
    contentDescription: String,
    tint: Color,
    count: Int?,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(34.dp)
                .clickable { onClick() },
        )
        if (count != null) {
            Text(
                text = formatCount(count),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

private fun formatCount(count: Int): String = when {
    count >= 1_000_000 -> "%.1fM".format(count / 1_000_000f)
    count >= 1_000 -> "%.1fK".format(count / 1_000f)
    else -> count.toString()
}

@Composable
private fun ClipProgressLine(
    player: ExoPlayer?,
    modifier: Modifier = Modifier,
) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(player) {
        while (true) {
            val duration = player?.duration ?: 0L
            val position = player?.currentPosition ?: 0L
            progress = if (duration > 0L) {
                (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            delay(200)
        }
    }

    Box(modifier = modifier.background(Color(0x33FFFFFF))) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(3.dp)
                .background(ExtraColorsProvider.current.accentRed),
        )
    }
}
