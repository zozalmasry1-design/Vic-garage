package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BookingEntity::class],
    version = 1,
    exportSchema = false
)
abstract class VicGarageDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: VicGarageDatabase? = null

        fun getInstance(context: Context): VicGarageDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VicGarageDatabase::class.java,
                    "vic_garage.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
