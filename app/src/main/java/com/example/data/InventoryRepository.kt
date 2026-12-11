package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class DuplicateSkuException(sku: String) : IllegalArgumentException("SKU $sku already exists")

class InsufficientStockException(val available: Int) :
  IllegalArgumentException("Cannot deduct more than available stock ($available)")

class InventoryRepository(
  private val dao: InventoryDao,
  private val executeTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() },
) {
  constructor(database: StockDatabase) :
    this(
      dao = database.inventoryDao(),
      executeTransaction = { block -> database.withTransaction { block() } },
    )

  val allItems: Flow<List<ItemEntity>> = dao.observeAllItems()
  val lowStockItems: Flow<List<ItemEntity>> = dao.observeLowStockItems()

  fun observeItem(itemId: Long): Flow<ItemEntity?> = dao.observeItemById(itemId)

  suspend fun getItemById(itemId: Long): ItemEntity? = dao.getItemById(itemId)

  fun observeMovementsForItem(itemId: Long): Flow<List<StockMovementEntity>> =
    dao.observeMovementsForItem(itemId)

  fun observeMovementsBetween(
    startMillis: Long,
    endMillis: Long,
  ): Flow<List<StockMovementEntity>> = dao.observeMovementsBetween(startMillis, endMillis)

  suspend fun createItem(
    name: String,
    sku: String,
    category: String,
    unit: String,
    quantity: Int,
    minThreshold: Int,
    notes: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<Long> = runCatching {
    val cleanName = name.trim()
    val cleanSku = sku.trim().uppercase()
    val cleanCategory = category.trim().ifEmpty { "General" }
    val cleanUnit = unit.trim().ifEmpty { "pcs" }
    val cleanNotes = notes.trim()

    require(cleanName.isNotEmpty()) { "Item name is required" }
    require(cleanSku.isNotEmpty()) { "SKU code is required" }
    require(quantity >= 0) { "Stock quantity cannot be negative" }
    require(minThreshold >= 0) { "Minimum threshold cannot be negative" }

    var createdId = 0L
    executeTransaction {
      val existing = dao.getItemBySku(cleanSku)
      if (existing != null) {
        throw DuplicateSkuException(cleanSku)
      }

      createdId =
        dao.insertItem(
          ItemEntity(
            sku = cleanSku,
            name = cleanName,
            category = cleanCategory,
            unit = cleanUnit,
            quantity = quantity,
            minThreshold = minThreshold,
            notes = cleanNotes,
            createdAt = nowMillis,
            updatedAt = nowMillis,
          )
        )

      if (quantity > 0) {
        dao.insertMovement(
          StockMovementEntity(
            itemId = createdId,
            itemNameSnapshot = cleanName,
            skuSnapshot = cleanSku,
            unitSnapshot = cleanUnit,
            type = MovementType.INITIAL,
            delta = quantity,
            resultingQuantity = quantity,
            note = "Initial stock entry",
            timestamp = nowMillis,
          )
        )
      }
    }
    createdId
  }

  suspend fun updateItem(
    itemId: Long,
    name: String,
    sku: String,
    category: String,
    unit: String,
    newQuantity: Int,
    minThreshold: Int,
    notes: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<Unit> = runCatching {
    val cleanName = name.trim()
    val cleanSku = sku.trim().uppercase()
    val cleanCategory = category.trim().ifEmpty { "General" }
    val cleanUnit = unit.trim().ifEmpty { "pcs" }
    val cleanNotes = notes.trim()

    require(cleanName.isNotEmpty()) { "Item name is required" }
    require(cleanSku.isNotEmpty()) { "SKU code is required" }
    require(newQuantity >= 0) { "Stock quantity cannot be negative" }
    require(minThreshold >= 0) { "Minimum threshold cannot be negative" }

    executeTransaction {
      val current = dao.getItemById(itemId) ?: error("Item not found")
      val skuOwner = dao.getItemBySku(cleanSku)
      if (skuOwner != null && skuOwner.id != itemId) {
        throw DuplicateSkuException(cleanSku)
      }

      dao.updateItem(
        current.copy(
          sku = cleanSku,
          name = cleanName,
          category = cleanCategory,
          unit = cleanUnit,
          quantity = newQuantity,
          minThreshold = minThreshold,
          notes = cleanNotes,
          updatedAt = nowMillis,
        )
      )

      val delta = newQuantity - current.quantity
      if (delta != 0) {
        dao.insertMovement(
          StockMovementEntity(
            itemId = itemId,
            itemNameSnapshot = cleanName,
            skuSnapshot = cleanSku,
            unitSnapshot = cleanUnit,
            type = if (delta > 0) MovementType.STOCK_IN else MovementType.STOCK_OUT,
            delta = delta,
            resultingQuantity = newQuantity,
            note = "Updated via item edit",
            timestamp = nowMillis,
          )
        )
      }
    }
  }

  suspend fun adjustStock(
    itemId: Long,
    delta: Int,
    note: String = "",
    nowMillis: Long = System.currentTimeMillis(),
  ): Result<Int> = runCatching {
    require(delta != 0) { "Adjustment quantity must be non-zero" }

    var nextQuantity = 0
    executeTransaction {
      val current = dao.getItemById(itemId) ?: error("Item not found")
      nextQuantity = current.quantity + delta
      if (nextQuantity < 0) {
        throw InsufficientStockException(current.quantity)
      }

      dao.updateItem(
        current.copy(
          quantity = nextQuantity,
          updatedAt = nowMillis,
        )
      )

      val cleanNote = note.trim().ifEmpty {
        if (delta > 0) "Manual restock" else "Manual stock out"
      }

      dao.insertMovement(
        StockMovementEntity(
          itemId = itemId,
          itemNameSnapshot = current.name,
          skuSnapshot = current.sku,
          unitSnapshot = current.unit,
          type = if (delta > 0) MovementType.STOCK_IN else MovementType.STOCK_OUT,
          delta = delta,
          resultingQuantity = nextQuantity,
          note = cleanNote,
          timestamp = nowMillis,
        )
      )
    }
    nextQuantity
  }

  suspend fun deleteItem(itemId: Long) {
    dao.deleteItemById(itemId)
  }

  suspend fun seedSampleInventory() {
    val count = dao.getItemCount()
    if (count > 0) return

    val now = System.currentTimeMillis()
    val dayMs = 24L * 60L * 60L * 1000L

    val samples =
      listOf(
        SampleSeed("EL-104", "USB-C Braided Cable 2m", "Electronics", "pcs", 42, 15, "Aisle A1 - Bin 3", 12, -4),
        SampleSeed("EL-209", "Wireless Barcode Scanner", "Electronics", "pcs", 5, 8, "Aisle A2 - Shelf 1", 6, -3),
        SampleSeed("PK-301", "Corrugated Shipping Box M", "Packaging", "box", 120, 40, "Zone B - Pallet 4", 50, -18),
        SampleSeed("PK-308", "Thermal Label Roll 4x6", "Packaging", "roll", 0, 10, "Zone B - Drawer 2", 10, -10),
        SampleSeed("OF-412", "Heavy Duty Packing Tape", "Office", "roll", 18, 12, "Supply Cabinet C", 24, -6),
        SampleSeed("TL-505", "Precision Screwdriver Kit", "Tools", "set", 9, 5, "Workbench Bay 2", 4, -1),
      )

    executeTransaction {
      samples.forEachIndexed { index, seed ->
        val createdTime = now - (4 - (index % 4)) * dayMs
        val itemId =
          dao.insertItem(
            ItemEntity(
              sku = seed.sku,
              name = seed.name,
              category = seed.category,
              unit = seed.unit,
              quantity = seed.qty,
              minThreshold = seed.min,
              notes = seed.notes,
              createdAt = createdTime,
              updatedAt = now - index * 1800_000L,
            )
          )
        val initialQty = seed.qty - seed.inDelta - seed.outDelta
        if (initialQty > 0) {
          dao.insertMovement(
            StockMovementEntity(
              itemId = itemId,
              itemNameSnapshot = seed.name,
              skuSnapshot = seed.sku,
              unitSnapshot = seed.unit,
              type = MovementType.INITIAL,
              delta = initialQty,
              resultingQuantity = initialQty,
              note = "Initial vault stock",
              timestamp = createdTime,
            )
          )
        }
        dao.insertMovement(
          StockMovementEntity(
            itemId = itemId,
            itemNameSnapshot = seed.name,
            skuSnapshot = seed.sku,
            unitSnapshot = seed.unit,
            type = MovementType.STOCK_IN,
            delta = seed.inDelta,
            resultingQuantity = initialQty + seed.inDelta,
            note = "Supplier restock delivery",
            timestamp = now - (index % 3) * dayMs - 7200_000L,
          )
        )
        dao.insertMovement(
          StockMovementEntity(
            itemId = itemId,
            itemNameSnapshot = seed.name,
            skuSnapshot = seed.sku,
            unitSnapshot = seed.unit,
            type = MovementType.STOCK_OUT,
            delta = seed.outDelta,
            resultingQuantity = seed.qty,
            note = "Order fulfillment dispatch",
            timestamp = now - (index % 2) * 3600_000L - 600_000L,
          )
        )
      }
    }
  }

  private data class SampleSeed(
    val sku: String,
    val name: String,
    val category: String,
    val unit: String,
    val qty: Int,
    val min: Int,
    val notes: String,
    val inDelta: Int,
    val outDelta: Int,
  )
}
