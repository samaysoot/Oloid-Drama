package com.shortdrama.app.data

import android.content.Context

/**
 * Simple provider for the watch history repository so screens can access it
 * without threading a context through every call site.
 */
object WatchHistoryProvider {
    @Volatile
    private var instance: WatchHistoryRepository? = null

    fun get(context: Context): WatchHistoryRepository = instance ?: synchronized(this) {
        instance ?: WatchHistoryRepository(context.applicationContext).also { instance = it }
    }
}
