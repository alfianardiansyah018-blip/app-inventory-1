package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.InventoryRepository

class StockVaultViewModelFactory(
  private val repository: InventoryRepository,
  private val itemId: Long? = null,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(InventoryViewModel::class.java) ->
        InventoryViewModel(repository) as T
      modelClass.isAssignableFrom(ItemDetailViewModel::class.java) ->
        ItemDetailViewModel(repository, requireNotNull(itemId)) as T
      modelClass.isAssignableFrom(ItemFormViewModel::class.java) ->
        ItemFormViewModel(repository, itemId) as T
      modelClass.isAssignableFrom(DailyReportViewModel::class.java) ->
        DailyReportViewModel(repository) as T
      else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
