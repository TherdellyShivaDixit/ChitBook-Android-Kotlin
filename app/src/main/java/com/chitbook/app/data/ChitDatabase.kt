package com.chitbook.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChitEntity::class,
        MemberEntity::class,
        PaymentEntity::class,
        PayoutEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChitDatabase : RoomDatabase() {
    abstract fun chitDao(): ChitDao

    companion object {
        @Volatile
        private var INSTANCE: ChitDatabase? = null

        fun getInstance(context: Context): ChitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChitDatabase::class.java,
                    "chitbook_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
