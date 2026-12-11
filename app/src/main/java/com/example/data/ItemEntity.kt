package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class StockStatus {
  IN_STOCK,
  LOW_STOCK,
  OUT_OF_STOCK,
}

@Entity(
  tableName = "items",
  indices = [Index(value = ["sku"], unique = true)],
)
data class ItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val sku: String,
  val name: String,
  val category: String,
  val unit: String,
  val quantity: Int,
  val minThreshold: Int,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

val ItemEntity.stockStatus: StockStatus
  get() =
    when {
      quantity <= 0 -> StockStatus.OUT_OF_STOCK
      quantity <= minThreshold -> StockStatus.LOW_STOCK
      else -> StockStatus.IN_STOCK
    }
