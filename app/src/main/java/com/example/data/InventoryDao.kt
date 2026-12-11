package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
  @Query("SELECT * FROM items ORDER BY updatedAt DESC, name ASC")
  fun observeAllItems(): Flow<List<ItemEntity>>

  @Query("SELECT * FROM items WHERE id = :itemId")
  fun observeItemById(itemId: Long): Flow<ItemEntity?>

  @Query("SELECT * FROM items WHERE id = :itemId")
  suspend fun getItemById(itemId: Long): ItemEntity?

  @Query("SELECT * FROM items WHERE UPPER(sku) = UPPER(:sku) LIMIT 1")
  suspend fun getItemBySku(sku: String): ItemEntity?

  @Query("SELECT * FROM items WHERE quantity <= minThreshold ORDER BY quantity ASC, name ASC")
  fun observeLowStockItems(): Flow<List<ItemEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertItem(item: ItemEntity): Long

  @Update
  suspend fun updateItem(item: ItemEntity)

  @Query("DELETE FROM items WHERE id = :itemId")
  suspend fun deleteItemById(itemId: Long)

  @Insert
  suspend fun insertMovement(movement: StockMovementEntity): Long

  @Query("SELECT * FROM stock_movements WHERE itemId = :itemId ORDER BY timestamp DESC")
  fun observeMovementsForItem(itemId: Long): Flow<List<StockMovementEntity>>

  @Query(
    "SELECT * FROM stock_movements WHERE timestamp >= :startMillis AND timestamp < :endMillis ORDER BY timestamp DESC"
  )
  fun observeMovementsBetween(
    startMillis: Long,
    endMillis: Long,
  ): Flow<List<StockMovementEntity>>

  @Query("SELECT COUNT(*) FROM items")
  suspend fun getItemCount(): Int
}
