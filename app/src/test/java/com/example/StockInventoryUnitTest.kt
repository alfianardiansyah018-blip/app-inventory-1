package com.example

import com.example.data.DuplicateSkuException
import com.example.data.InsufficientStockException
import com.example.data.InventoryDao
import com.example.data.InventoryRepository
import com.example.data.ItemEntity
import com.example.data.MovementType
import com.example.data.StockMovementEntity
import com.example.data.StockStatus
import com.example.data.stockStatus
import com.example.ui.viewmodel.DailyReportViewModel
import com.example.ui.viewmodel.InventoryViewModel
import com.example.ui.viewmodel.ItemFormViewModel
import com.example.ui.viewmodel.StockFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StockInventoryUnitTest {

  private val testDispatcher = StandardTestDispatcher()
  private lateinit var fakeDao: FakeInventoryDao
  private lateinit var repository: InventoryRepository

  @Before
  fun setup() {
    Dispatchers.setMain(testDispatcher)
    fakeDao = FakeInventoryDao()
    repository = InventoryRepository(dao = fakeDao)
  }

  @After
  fun teardown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `crud, sku uniqueness, and movement snapshots behave correctly`() = runTest {
    val now = System.currentTimeMillis()
    val id =
      repository
        .createItem(
          name = "Mechanical Keyboard",
          sku = "kb-101",
          category = "Electronics",
          unit = "pcs",
          quantity = 12,
          minThreshold = 5,
          notes = "Shelf B2",
          nowMillis = now,
        )
        .getOrThrow()

    val item = repository.getItemById(id)
    assertNotNull(item)
    assertEquals("KB-101", item!!.sku)
    assertEquals(StockStatus.IN_STOCK, item.stockStatus)

    val duplicate =
      repository.createItem(
        name = "Duplicate",
        sku = "KB-101",
        category = "Electronics",
        unit = "pcs",
        quantity = 1,
        minThreshold = 1,
        notes = "",
      )
    assertTrue(duplicate.exceptionOrNull() is DuplicateSkuException)

    val afterOut =
      repository.adjustStock(itemId = id, delta = -8, note = "Order #99", nowMillis = now + 500).getOrThrow()
    assertEquals(4, afterOut)
    assertEquals(StockStatus.LOW_STOCK, repository.getItemById(id)!!.stockStatus)

    val invalidOut = repository.adjustStock(itemId = id, delta = -10, note = "Over deduct")
    assertTrue(invalidOut.exceptionOrNull() is InsufficientStockException)

    repository
      .updateItem(
        itemId = id,
        name = "Mechanical Keyboard Pro",
        sku = "KB-101",
        category = "Electronics",
        unit = "pcs",
        newQuantity = 10,
        minThreshold = 5,
        notes = "Shelf B3",
        nowMillis = now + 1000,
      )
      .getOrThrow()
    assertEquals(10, repository.getItemById(id)!!.quantity)

    val movements = repository.observeMovementsBetween(now - 1000, now + 5000).first()
    assertEquals(3, movements.size)
    assertEquals(MovementType.STOCK_IN, movements[0].type)
    assertEquals(6, movements[0].delta)

    repository.deleteItem(id)
    assertNull(repository.getItemById(id))
    val preserved = repository.observeMovementsBetween(now - 1000, now + 5000).first()
    assertEquals(3, preserved.size)
    assertNull(preserved[0].itemId)
    assertEquals("KB-101", preserved[0].skuSnapshot)
  }

  @Test
  fun `inventory viewmodel fast search and filters narrow items accurately`() = runTest {
    repository.seedSampleInventory()
    val vm = InventoryViewModel(repository)
    val job = backgroundScope.launch { vm.uiState.collect {} }
    advanceUntilIdle()

    assertEquals(6, vm.uiState.value.totalSkus)

    vm.onSearchQueryChange("EL-104")
    advanceUntilIdle()
    assertEquals(1, vm.uiState.value.items.size)
    assertEquals("USB-C Braided Cable 2m", vm.uiState.value.items.first().name)

    vm.onSearchQueryChange("")
    vm.onFilterSelected(StockFilter.OUT_OF_STOCK)
    advanceUntilIdle()
    assertEquals(1, vm.uiState.value.items.size)
    assertEquals("PK-308", vm.uiState.value.items.first().sku)

    job.cancel()
  }

  @Test
  fun `form viewmodel validates required fields and saves new item`() = runTest {
    val vm = ItemFormViewModel(repository, itemId = null)
    var savedId = -1L
    vm.saveItem { savedId = it }
    advanceUntilIdle()
    assertNotNull(vm.uiState.value.nameError)
    assertNotNull(vm.uiState.value.skuError)
    assertEquals(-1L, savedId)

    vm.onNameChange("Barcode Label")
    vm.onSkuChange("lbl-99")
    vm.onQuantityChange("25")
    vm.onMinThresholdChange("5")
    vm.saveItem { savedId = it }
    advanceUntilIdle()

    assertTrue(savedId > 0L)
    assertEquals("LBL-99", repository.getItemById(savedId)?.sku)
  }

  @Test
  fun `daily report viewmodel aggregates today inflow outflow and alerts`() = runTest {
    val now = System.currentTimeMillis()
    val itemId =
      repository
        .createItem(
          name = "Thermal Paper",
          sku = "TP-01",
          category = "Packaging",
          unit = "roll",
          quantity = 10,
          minThreshold = 6,
          notes = "",
          nowMillis = now,
        )
        .getOrThrow()
    repository.adjustStock(itemId, delta = -6, note = "Daily dispatch", nowMillis = now + 1000)

    val reportVm = DailyReportViewModel(repository)
    val job = backgroundScope.launch { reportVm.uiState.collect {} }
    advanceUntilIdle()

    val state = reportVm.uiState.value
    assertEquals(10, state.totalIn)
    assertEquals(6, state.totalOut)
    assertEquals(4, state.netChange)
    assertEquals(1, state.lowStockAlerts.size)
    assertEquals(7, state.sevenDayActivity.size)

    job.cancel()
  }

  private class FakeInventoryDao : InventoryDao {
    private val itemsState = MutableStateFlow<List<ItemEntity>>(emptyList())
    private val movementsState = MutableStateFlow<List<StockMovementEntity>>(emptyList())
    private var nextItemId = 1L
    private var nextMoveId = 1L

    override fun observeAllItems(): Flow<List<ItemEntity>> =
      itemsState.map { list -> list.sortedByDescending { it.updatedAt } }

    override fun observeItemById(itemId: Long): Flow<ItemEntity?> =
      itemsState.map { list -> list.firstOrNull { it.id == itemId } }

    override suspend fun getItemById(itemId: Long): ItemEntity? =
      itemsState.value.firstOrNull { it.id == itemId }

    override suspend fun getItemBySku(sku: String): ItemEntity? =
      itemsState.value.firstOrNull { it.sku.equals(sku, ignoreCase = true) }

    override fun observeLowStockItems(): Flow<List<ItemEntity>> =
      itemsState.map { list ->
        list.filter { it.quantity <= it.minThreshold }.sortedBy { it.quantity }
      }

    override suspend fun insertItem(item: ItemEntity): Long {
      val id = nextItemId++
      itemsState.value = itemsState.value + item.copy(id = id)
      return id
    }

    override suspend fun updateItem(item: ItemEntity) {
      itemsState.value = itemsState.value.map { if (it.id == item.id) item else it }
    }

    override suspend fun deleteItemById(itemId: Long) {
      itemsState.value = itemsState.value.filterNot { it.id == itemId }
      movementsState.value =
        movementsState.value.map { if (it.itemId == itemId) it.copy(itemId = null) else it }
    }

    override suspend fun insertMovement(movement: StockMovementEntity): Long {
      val id = nextMoveId++
      movementsState.value = movementsState.value + movement.copy(id = id)
      return id
    }

    override fun observeMovementsForItem(itemId: Long): Flow<List<StockMovementEntity>> =
      movementsState.map { list ->
        list.filter { it.itemId == itemId }.sortedByDescending { it.timestamp }
      }

    override fun observeMovementsBetween(
      startMillis: Long,
      endMillis: Long,
    ): Flow<List<StockMovementEntity>> =
      movementsState.map { list ->
        list.filter { it.timestamp in startMillis until endMillis }.sortedByDescending { it.timestamp }
      }

    override suspend fun getItemCount(): Int = itemsState.value.size
  }
}
