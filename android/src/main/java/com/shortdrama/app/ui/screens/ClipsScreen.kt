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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val FLASH_DURATION_MS = 600L
private const val HEART_POP_DURATION_MS = 900L

/**
 * A tiny pool of ExoPlayers: one for the visible page and one preloading the
 * next one. Everything else is released.
 */
private class PlayerPool {
    private val players = mutableMapOf<Int, ExoPlayer>()
    private val context = MutableStateFlow<android.content.Context?>(null)

    fun setContext(value: android.content.Context) {
        context.value = value
    }

    fun playerFor(index: Int): ExoPlayer? = players[index]

    fun ensure(index: Int): ExoPlayer? {
        val ctx = context.value ?: return null
        return players.getOrPut(index) {
            ExoPlayer.Builder(ctx).build().apply {
                repeatMode = Player.REPEAT_MODE_ALL
                volume = if (isMuted) 0f else 1f
            }
        }
    }

    var isMuted: Boolean = false
        set(value) {
            field = value
            players.values.forEach { it.volume = if (value) 0f else 1f }
        }

    fun pauseOthers(current: Int) {
        players.forEach { (index, player) ->
            if (index != current) player.playWhenReady = false
        }
    }

    fun pauseAll() {
        players.values.forEach { it.pause() }
    }

    fun keepOnly(indices: Set<Int>) {
        val toRelease = players.keys.filter { it !in indices }
        toRelease.forEach { index ->
            players.remove(index)?.release()
        }
    }

    fun releaseAll() {
        players.values.forEach { it.release() }
        players.clear()
    }
}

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

    val pool = remember { PlayerPool() }
    val pagerState = rememberPagerState(pageCount = { clips.size })

    DisposableEffect(context) {
        pool.setContext(context)
        onDispose { pool.releaseAll() }
    }

    LaunchedEffect(Unit) {
        clips = DramaRepositoryProvider.instance.getClips()
    }

    // Keep only the visible page and the next one loaded, resolving streams
    // through the FilterTube-style resolver with the MP4 URL as fallback.
    LaunchedEffect(pagerState.currentPage, clips.size) {
        val current = pagerState.currentPage
        pool.keepOnly(setOf(current, current + 1))
        val visibleClip = clips.getOrNull(current)
        if (visibleClip != null) {
            val stream = StreamLoader.resolveClip(visibleClip)
            if (stream != null) {
                pool.ensure(current)?.let { player ->
                    StreamLoader.prepare(player, context, stream)
                    if (pagerState.currentPage == current) player.playWhenReady = true
                }
            }
        }
        // Preload the next clip.
        val nextClip = clips.getOrNull(current + 1)
        if (nextClip != null) {
            val nextStream = StreamLoader.resolveClip(nextClip)
            if (nextStream != null) {
                pool.ensure(current + 1)?.let { next ->
                    StreamLoader.prepare(next, context, nextStream)
                    next.playWhenReady = false
                }
            }
        }
        // Everything else stays paused.
        pool.pauseOthers(current)
    }

    // Pause everything when the app goes to the background.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                pool.pauseAll()
            } else if (event == Lifecycle.Event.ON_START) {
                pool.isMuted = isMuted
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Clear the centre flash icon shortly after it appears.
    LaunchedEffect(flashIconRes) {
        if (flashIconRes != null) {
            delay(FLASH_DURATION_MS)
            flashIconRes = null
        }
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
                ClipPage(
                    clip = clip,
                    player = pool.ensure(page),
                    isLiked = clip.id in likedClips,
                    isMuted = isMuted,
                    flashIconRes = flashIconRes,
                    showHeartPop = heartPopClipId == clip.id,
                    onTap = {
                        val player = pool.playerFor(page) ?: return@ClipPage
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
                        pool.isMuted = isMuted
                    },
                    onWatchFullDrama = { onDramaClick(clip.dramaId) },
                )
            }
        }

        // Thin red progress line along the very bottom of the feed.
        ClipProgressLine(
            player = pool.playerFor(pagerState.currentPage),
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
    isLiked: Boolean,
    isMuted: Boolean,
    flashIconRes: Int?,
    showHeartPop: Boolean,
    onTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleMute: () -> Unit,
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
