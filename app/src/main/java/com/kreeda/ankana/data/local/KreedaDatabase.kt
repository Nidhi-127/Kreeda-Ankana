package com.kreeda.ankana.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kreeda.ankana.data.model.Booking
import com.kreeda.ankana.data.model.MatchResult
import com.kreeda.ankana.data.model.TeamProfile

@Database(
    entities = [Booking::class, TeamProfile::class, MatchResult::class],
    version = 2,
    exportSchema = false
)
abstract class KreedaDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao
    abstract fun teamProfileDao(): TeamProfileDao
    abstract fun matchResultDao(): MatchResultDao

    companion object {
        @Volatile
        private var INSTANCE: KreedaDatabase? = null

        fun getDatabase(context: Context): KreedaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KreedaDatabase::class.java,
                    "kreeda_ankana_db"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
