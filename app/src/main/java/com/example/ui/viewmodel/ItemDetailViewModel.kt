package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InsufficientStockException
import com.example.data.InventoryRepository
import com.example.data.ItemEntity
import com.example.data.StockMovementEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ItemDetailUiState(
  val isLoading: Boolean = true,
  val item: ItemEntity? = null,
  val movements: List<StockMovementEntity> = emptyList(),
)

class ItemDetailViewModel(
  private val repository: InventoryRepository,
  private val itemId: Long,
) : ViewModel() {

  private val _feedbackEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val feedbackEvents: SharedFlow<String> = _feedbackEvents.asSharedFlow()

  val uiState: StateFlow<ItemDetailUiState> =
    combine(
        repository.observeItem(itemId),
        repository.observeMovementsForItem(itemId),
      ) { item, movements ->
        ItemDetailUiState(
          isLoading = false,
          item = item,
          movements = movements,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ItemDetailUiState(isLoading = true),
      )

  fun adjustStock(delta: Int, note: String) {
    viewModelScope.launch {
      val result = repository.adjustStock(itemId = itemId, delta = delta, note = note)
      result.onSuccess { newQty ->
        val actionLabel = if (delta > 0) "+$delta added" else "$delta deducted"
        _feedbackEvents.tryEmit("$actionLabel · New stock: $newQty")
      }
      result.onFailure { error ->
        val msg =
          when (error) {
            is InsufficientStockException ->
              "Insufficient stock (available: ${error.available})"
            else -> error.message ?: "Could not update stock"
          }
        _feedbackEvents.tryEmit(msg)
      }
    }
  }

  fun deleteItem(onDeleted: () -> Unit) {
    viewModelScope.launch {
      repository.deleteItem(itemId)
      onDeleted()
    }
  }
}
