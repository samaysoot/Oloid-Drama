package com.shortdrama.app.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.shortdrama.app.R
import com.shortdrama.app.data.Drama
import com.shortdrama.app.data.DramaRepositoryProvider
import com.shortdrama.app.data.Episode
import com.shortdrama.app.data.WatchHistoryProvider
import com.shortdrama.app.data.stream.StreamLoader
import com.shortdrama.app.data.stream.YouTubeStreamResolver
import com.shortdrama.app.ui.components.PlayerControls
import com.shortdrama.app.ui.components.sketchOutline
import com.shortdrama.app.ui.theme.ExtraColorsProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

private const val SEEK_STEP_MS = 10_000L
private const val CONTROLS_TIMEOUT_MS = 3_000L
private const val SAVE_INTERVAL_MS = 5_000L
private const val RESUME_THRESHOLD = 0.95

@Composable
fun PlayerScreen(
    dramaId: String,
    episodeId: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var drama by remember { mutableStateOf<Drama?>(null) }
    var currentEpisodeId by remember { mutableStateOf(episodeId) }
    var isPlaying by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var positionMs by remember { mutableFloatStateOf(0f) }
    var durationMs by remember { mutableFloatStateOf(0f) }
    var isFullscreen by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }

    val player = remember {
        ExoPlayer.Builder(context).build().apply { playWhenReady = true }
    }
    val historyRepository = remember { WatchHistoryProvider.get(context) }

    LaunchedEffect(dramaId) {
        drama = DramaRepositoryProvider.instance.getDrama(dramaId)
    }

    val episodes = drama?.episodes.orEmpty()
    val currentEpisode = episodes.firstOrNull { it.id == currentEpisodeId } ?: episodes.firstOrNull()
    val currentIndex = episodes.indexOfFirst { it.id == currentEpisode?.id }

    // Resolve the stream (YouTube via the FilterTube-style resolver, MP4 fallback).
    var stream by remember { mutableStateOf<YouTubeStreamResolver.Stream?>(null) }
    var resolving by remember { mutableStateOf(false) }

    var retryKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(currentEpisode?.id, retryKey) {
        val episode = currentEpisode ?: return@LaunchedEffect
        playbackError = null
        resolving = true
        stream = null
        val saved = historyRepository.progressFor(episode.id)
        val resumeAt = if (saved != null && saved.durationMs > 0L) {
            val ratio = saved.positionMs.toDouble() / saved.durationMs
            if (ratio < RESUME_THRESHOLD) saved.positionMs else 0L
        } else {
            0L
        }
        val resolved = StreamLoader.resolveEpisode(context, episode)
        resolving = false
        if (resolved == null) {
            playbackError = "No playable stream for this episode."
            return@LaunchedEffect
        }
        stream = resolved
        StreamLoader.prepare(player, context, resolved)
        player.seekTo(resumeAt)
        player.playWhenReady = true
    }


    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                durationMs = player.duration.coerceAtLeast(0L).toFloat()
                if (playbackState == Player.STATE_ENDED) {
                    val next = episodes.getOrNull(currentIndex + 1)
                    if (next != null) {
                        currentEpisodeId = next.id
                    } else {
                        player.pause()
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                playbackError = error.errorCodeName
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(player) {
        while (true) {
            positionMs = player.currentPosition.coerceAtLeast(0L).toFloat()
            durationMs = player.duration.coerceAtLeast(0L).toFloat()
            delay(200)
        }
    }

    LaunchedEffect(player, currentEpisode?.id) {
        while (true) {
            delay(SAVE_INTERVAL_MS)
            val episode = currentEpisode ?: continue
            if (player.currentPosition > 0L) {
                historyRepository.saveProgress(
                    episodeId = episode.id,
                    dramaId = episode.dramaId,
                    positionMs = player.currentPosition,
                    durationMs = player.duration.coerceAtLeast(0L),
                )
            }
        }
    }

    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(CONTROLS_TIMEOUT_MS)
            controlsVisible = false
        }
    }

    DisposableEffect(player, isPlaying) {
        val window = activity?.window
        if (isPlaying) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player, currentEpisode) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                player.pause()
                val episode = currentEpisode
                if (episode != null) {
                    scope.launch {
                        historyRepository.saveProgress(
                            episodeId = episode.id,
                            dramaId = episode.dramaId,
                            positionMs = player.currentPosition,
                            durationMs = player.duration.coerceAtLeast(0L),
                        )
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val episode = currentEpisode
            scope.launch {
                if (episode != null) {
                    historyRepository.saveProgress(
                        episodeId = episode.id,
                        dramaId = episode.dramaId,
                        positionMs = player.currentPosition,
                        durationMs = player.duration.coerceAtLeast(0L),
                    )
                }
            }
            player.release()
        }
    }

    DisposableEffect(isFullscreen, activity) {
        val window = activity?.window
        if (activity != null) {
            activity.requestedOrientation = if (isFullscreen) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
            if (isFullscreen) {
                controller?.hide(WindowInsetsCompat.Type.systemBars())
                controller?.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                controller?.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            if (activity != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                window?.let { WindowCompat.getInsetsController(it, it.decorView) }
                    ?.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    val playerArea: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
                .pointerInput(currentEpisode?.id) {
                    detectTapGestures(
                        onTap = { controlsVisible = !controlsVisible },
                        onDoubleTap = { offset ->
                            val target = if (offset.x < size.width / 2f) {
                                player.currentPosition - SEEK_STEP_MS
                            } else {
                                player.currentPosition + SEEK_STEP_MS
                            }
                            player.seekTo(target.coerceAtLeast(0L))
                        },
                    )
                },
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        this.player = player
                    }
                },
                update = { view -> view.player = player },
                modifier = Modifier.fillMaxSize(),
            )

            if (resolving) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x66000000)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "Loading stream...", color = Color.White, fontSize = 14.sp)
                }
            }

            if (playbackError != null) {
                PlaybackErrorState(onRetry = {
                    playbackError = null
                    retryKey += 1
                })
            }

            if (controlsVisible) {
                PlayerControls(
                    isPlaying = isPlaying,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    onPlayPause = {
                        if (player.isPlaying) player.pause() else player.play()
                    },
                    onSeek = { fraction ->
                        val target = (durationMs * fraction).roundToLong()
                        player.seekTo(target.coerceAtLeast(0L))
                    },
                    onSkipNext = {
                        episodes.getOrNull(currentIndex + 1)?.let { next ->
                            currentEpisodeId = next.id
                        }
                    },
                    onFullscreenToggle = { isFullscreen = !isFullscreen },
                    isFullscreen = isFullscreen,
                    onBack = {
                        if (isFullscreen) isFullscreen = false else onBack()
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (isFullscreen) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center,
        ) {
            playerArea()
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            playerArea()

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = drama?.title.orEmpty(),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Text(
                    text = currentEpisode?.let { "Ep ${it.number} - ${it.title}" }.orEmpty(),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 24.dp,
                ),
            ) {
                items(episodes) { episode ->
                    EpisodeListRow(
                        episode = episode,
                        isCurrent = episode.id == currentEpisode?.id,
                        onClick = { currentEpisodeId = episode.id },
                    )
                }
            }
        }
    }
}

@Composable
private fun EpisodeListRow(
    episode: Episode,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    val extraColors = ExtraColorsProvider.current
    val titleColor = if (isCurrent) extraColors.accentRed else MaterialTheme.colorScheme.onBackground

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (isCurrent) extraColors.accentRed else extraColors.iconBox),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_play_circle),
                contentDescription = stringResource(R.string.cd_play),
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
        ) {
            Text(
                text = "Ep ${episode.number} - ${episode.title}",
                fontSize = 15.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatEpisodeDuration(episode.durationSec),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun formatEpisodeDuration(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

@Composable
private fun PlaybackErrorState(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000)),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Something went wrong while playing this episode.",
                fontSize = 14.sp,
                color = Color.White,
            )
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .sketchOutline(strokeWidth = 1.8.dp, cornerRadius = 16.dp)
                    .clickable { onRetry() }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Retry",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}
