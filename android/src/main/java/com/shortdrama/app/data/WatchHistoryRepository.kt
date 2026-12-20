package com.shortdrama.app.data

import android.content.Context
import com.shortdrama.app.data.local.VeguDatabase
import com.shortdrama.app.data.local.WatchProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * Persists how far the user watched each episode and exposes watch history
 * entries grouped by recency.
 */
class WatchHistoryRepository(private val context: Context) {

    private val dao = VeguDatabase.get(context).watchProgressDao()

    fun observeProgress(): Flow<List<WatchProgress>> = dao.observeAll()

    suspend fun progressFor(episodeId: String): WatchProgress? = dao.findByEpisode(episodeId)

    suspend fun saveProgress(
        episodeId: String,
        dramaId: String,
        positionMs: Long,
        durationMs: Long,
    ) {
        dao.upsert(
            WatchProgress(
                episodeId = episodeId,
                dramaId = dramaId,
                positionMs = positionMs,
                durationMs = durationMs,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun remove(episodeId: String) = dao.deleteByEpisode(episodeId)

    suspend fun clear() = dao.clear()

    /**
     * Watch history entries enriched with drama and episode details, newest first.
     */
    fun observeHistory(): Flow<List<HistoryEntry>> = flow {
        val dramas = DramaRepositoryProvider.instance.getHomeDramas()
        emitAll(
            dao.observeAll().map { progressList ->
                progressList
                    .sortedByDescending { it.updatedAt }
                    .mapNotNull { progress ->
                        val drama = dramas.firstOrNull { it.id == progress.dramaId }
                        val episode = drama?.episodes?.firstOrNull { it.id == progress.episodeId }
                        HistoryEntry(
                            progress = progress,
                            drama = drama,
                            episode = episode,
                        )
                    }
            },
        )
    }
}

data class HistoryEntry(
    val progress: WatchProgress,
    val drama: Drama?,
    val episode: Episode?,
) {
    val title: String get() = drama?.title ?: "Unknown drama"

    val episodeTitle: String
        get() = episode?.let { "Ep ${it.number} - ${it.title}" } ?: "Episode"

    val percentWatched: Int
        get() {
            val duration = progress.durationMs
            if (duration <= 0L) return 0
            return ((progress.positionMs.toDouble() / duration) * 100).toInt().coerceIn(0, 100)
        }

    val durationLabel: String
        get() {
            val duration = progress.durationMs
            if (duration <= 0L) return ""
            val totalSeconds = duration / 1000
            return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
        }

    val group: HistoryGroup
        get() {
            val now = System.currentTimeMillis()
            val dayMillis = 24L * 60L * 60L * 1000L
            val age = now - progress.updatedAt
            return when {
                age < dayMillis -> HistoryGroup.Today
                age < dayMillis * 2 -> HistoryGroup.Yesterday
                else -> HistoryGroup.Earlier
            }
        }
}

enum class HistoryGroup(val title: String) {
    Today("Today"),
    Yesterday("Yesterday"),
    Earlier("Earlier"),
}
