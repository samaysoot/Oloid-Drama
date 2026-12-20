package com.shortdrama.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [WatchProgress::class], version = 1, exportSchema = false)
abstract class VeguDatabase : RoomDatabase() {

    abstract fun watchProgressDao(): WatchProgressDao

    companion object {
        @Volatile
        private var instance: VeguDatabase? = null

        fun get(context: Context): VeguDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                VeguDatabase::class.java,
                "vegu.db",
            ).build().also { instance = it }
        }
    }
}
