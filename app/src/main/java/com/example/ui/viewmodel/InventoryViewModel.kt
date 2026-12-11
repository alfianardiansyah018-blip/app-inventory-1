package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InsufficientStockException
import com.example.data.InventoryRepository
import com.example.data.ItemEntity
import com.example.data.StockStatus
import com.example.data.stockStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StockFilter {
  ALL,
  LOW_STOCK,
  OUT_OF_STOCK,
}

data class InventoryUiState(
  val isLoading: Boolean = true,
  val searchQuery: String = "",
  val selectedFilter: StockFilter = StockFilter.ALL,
  val selectedCategory: String? = null,
  val categories: List<String> = emptyList(),
  val items: List<ItemEntity> = emptyList(),
  val totalSkus: Int = 0,
  val totalUnits: Int = 0,
  val lowStockCount: Int = 0,
  val outOfStockCount: Int = 0,
  val hasAnyItems: Boolean = false,
)

class InventoryViewModel(
  private val repository: InventoryRepository,
) : ViewModel() {

  private val searchQuery = MutableStateFlow("")
  private val selectedFilter = MutableStateFlow(StockFilter.ALL)
  private val selectedCategory = MutableStateFlow<String?>(null)

  private val _feedbackEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val feedbackEvents: SharedFlow<String> = _feedbackEvents.asSharedFlow()

  val uiState: StateFlow<InventoryUiState> =
    combine(
        repository.allItems,
        searchQuery,
        selectedFilter,
        selectedCategory,
      ) { allItems, query, filter, category ->
        val trimmedQuery = query.trim()
        val categories = allItems.map { it.category }.distinct().sorted()
        val activeCategory = if (category != null && category in categories) category else null

        val filtered =
          allItems.filter { item ->
            val matchesQuery =
              trimmedQuery.isEmpty() ||
                item.name.contains(trimmedQuery, ignoreCase = true) ||
                item.sku.contains(trimmedQuery, ignoreCase = true) ||
                item.category.contains(trimmedQuery, ignoreCase = true) ||
                item.notes.contains(trimmedQuery, ignoreCase = true)

            val matchesStatus =
              when (filter) {
                StockFilter.ALL -> true
                StockFilter.LOW_STOCK -> item.stockStatus == StockStatus.LOW_STOCK
                StockFilter.OUT_OF_STOCK -> item.stockStatus == StockStatus.OUT_OF_STOCK
              }

            val matchesCategory = activeCategory == null || item.category == activeCategory
            matchesQuery && matchesStatus && matchesCategory
          }

        val totalUnits = allItems.sumOf { it.quantity }
        val lowCount = allItems.count { it.stockStatus == StockStatus.LOW_STOCK }
        val outCount = allItems.count { it.stockStatus == StockStatus.OUT_OF_STOCK }

        InventoryUiState(
          isLoading = false,
          searchQuery = query,
          selectedFilter = filter,
          selectedCategory = activeCategory,
          categories = categories,
          items = filtered,
          totalSkus = allItems.size,
          totalUnits = totalUnits,
          lowStockCount = lowCount,
          outOfStockCount = outCount,
          hasAnyItems = allItems.isNotEmpty(),
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InventoryUiState(isLoading = true),
      )

  fun onSearchQueryChange(query: String) {
    searchQuery.value = query
  }

  fun onFilterSelected(filter: StockFilter) {
    selectedFilter.value = filter
  }

  fun onCategorySelected(category: String?) {
    selectedCategory.value = if (selectedCategory.value == category) null else category
  }

  fun adjustStock(itemId: Long, delta: Int, note: String = "") {
    viewModelScope.launch {
      val result = repository.adjustStock(itemId = itemId, delta = delta, note = note)
      result.onFailure { error ->
        val message =
          when (error) {
            is InsufficientStockException ->
              "Cannot deduct below 0 (available: ${error.available})"
            else -> error.message ?: "Unable to update stock"
          }
        _feedbackEvents.tryEmit(message)
      }
    }
  }

  fun deleteItem(item: ItemEntity) {
    viewModelScope.launch {
      repository.deleteItem(item.id)
      _feedbackEvents.tryEmit("Deleted ${item.name} (${item.sku})")
    }
  }

  fun loadSampleInventory() {
    viewModelScope.launch {
      repository.seedSampleInventory()
      _feedbackEvents.tryEmit("Sample inventory loaded")
    }
  }
}
