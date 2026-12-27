package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProductEntity::class, StockMovementEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class WuleleDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao

    companion object {
        @Volatile
        private var INSTANCE: WuleleDatabase? = null

        fun getInstance(context: Context): WuleleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WuleleDatabase::class.java,
                    "wulelephone_stocklist.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
