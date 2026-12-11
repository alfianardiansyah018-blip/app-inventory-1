package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class MovementType {
  INITIAL,
  STOCK_IN,
  STOCK_OUT,
  ADJUSTMENT,
}

@Entity(
  tableName = "stock_movements",
  foreignKeys =
    [
      ForeignKey(
        entity = ItemEntity::class,
        parentColumns = ["id"],
        childColumns = ["itemId"],
        onDelete = ForeignKey.SET_NULL,
      )
    ],
  indices = [Index(value = ["itemId"]), Index(value = ["timestamp"])],
)
data class StockMovementEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val itemId: Long?,
  val itemNameSnapshot: String,
  val skuSnapshot: String,
  val unitSnapshot: String,
  val type: MovementType,
  val delta: Int,
  val resultingQuantity: Int,
  val note: String = "",
  val timestamp: Long = System.currentTimeMillis(),
)
