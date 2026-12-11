package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
  entities = [ItemEntity::class, StockMovementEntity::class],
  version = 1,
  exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class StockDatabase : RoomDatabase() {
  abstract fun inventoryDao(): InventoryDao

  companion object {
    @Volatile private var INSTANCE: StockDatabase? = null

    fun getInstance(context: Context): StockDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                StockDatabase::class.java,
                "stockvault.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
