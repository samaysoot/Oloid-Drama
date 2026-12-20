package com.shortdrama.app.data.stream

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.datasource.DefaultHttpDataSource
import com.shortdrama.app.data.Clip
import com.shortdrama.app.data.Episode

/**
 * Turns a clip/episode into an ExoPlayer media source, resolving YouTube
 * streams through [YouTubeStreamResolver] and falling back to the direct
 * MP4 [videoUrl] when there is no YouTube id or resolution fails.
 */
object StreamLoader {

    private val resolver = YouTubeStreamResolver()
    private val cache = mutableMapOf<String, YouTubeStreamResolver.Stream>()

    /**
     * Resolves the playable source for an episode. Returns null when nothing
     * could be resolved, so the caller can show its error state.
     */
    suspend fun resolveEpisode(context: Context, episode: Episode): YouTubeStreamResolver.Stream? {
        val videoId = episode.youtubeVideoId
        if (videoId != null) {
            cache[videoId]?.let { return it }
            when (val result = resolver.resolve(videoId)) {
                is YouTubeStreamResolver.Result.Success -> {
                    cache[videoId] = result.stream
                    return result.stream
                }

                is YouTubeStreamResolver.Result.Failure -> Unit
            }
        }
        return episode.videoUrl.takeIf { it.isNotBlank() }
            ?.let { YouTubeStreamResolver.Stream(videoUrl = it) }
    }

    suspend fun resolveClip(clip: Clip): YouTubeStreamResolver.Stream? {
        val videoId = clip.youtubeVideoId
        if (videoId != null) {
            cache[videoId]?.let { return it }
            when (val result = resolver.resolve(videoId)) {
                is YouTubeStreamResolver.Result.Success -> {
                    cache[videoId] = result.stream
                    return result.stream
                }

                is YouTubeStreamResolver.Result.Failure -> Unit
            }
        }
        return clip.videoUrl.takeIf { it.isNotBlank() }
            ?.let { YouTubeStreamResolver.Stream(videoUrl = it) }
    }

    /**
     * Builds a MediaItem set for the stream. When the resolver returned separate
     * audio and video URLs they must be merged, so callers should use
     * [buildMediaSource] instead of a plain [MediaItem].
     */
    fun buildMediaSource(
        context: Context,
        stream: YouTubeStreamResolver.Stream,
    ): androidx.media3.exoplayer.source.MediaSource {
        val factory = ProgressiveMediaSource.Factory(DefaultHttpDataSource.Factory())
        val videoSource = factory.createMediaSource(MediaItem.fromUri(stream.videoUrl))
        val audioUrl = stream.audioUrl ?: return videoSource
        val audioSource = factory.createMediaSource(MediaItem.fromUri(audioUrl))
        return MergingMediaSource(videoSource, audioSource)
    }

    fun prepare(player: ExoPlayer, context: Context, stream: YouTubeStreamResolver.Stream) {
        player.setMediaSource(buildMediaSource(context, stream))
        player.prepare()
    }
}
