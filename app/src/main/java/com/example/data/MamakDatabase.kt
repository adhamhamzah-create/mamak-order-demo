package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MenuItemEntity::class,
        OrderEntity::class,
        OrderLineEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class MamakDatabase : RoomDatabase() {
    abstract fun mamakDao(): MamakDao

    companion object {
        @Volatile
        private var instance: MamakDatabase? = null

        fun getInstance(context: Context): MamakDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MamakDatabase::class.java,
                    "mamak_demo.db",
                ).build().also { instance = it }
            }
        }
    }
}
