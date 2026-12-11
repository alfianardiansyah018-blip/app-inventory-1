package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DuplicateSkuException
import com.example.data.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ItemFormUiState(
  val isEditMode: Boolean = false,
  val isLoading: Boolean = false,
  val isSaving: Boolean = false,
  val name: String = "",
  val sku: String = "",
  val category: String = "Electronics",
  val unit: String = "pcs",
  val quantityInput: String = "0",
  val minThresholdInput: String = "5",
  val notes: String = "",
  val nameError: String? = null,
  val skuError: String? = null,
  val quantityError: String? = null,
  val minThresholdError: String? = null,
  val formError: String? = null,
)

class ItemFormViewModel(
  private val repository: InventoryRepository,
  private val itemId: Long?,
) : ViewModel() {

  private val _uiState =
    MutableStateFlow(
      ItemFormUiState(
        isEditMode = itemId != null,
        isLoading = itemId != null,
      )
    )
  val uiState: StateFlow<ItemFormUiState> = _uiState.asStateFlow()

  val categoryPresets =
    listOf("Electronics", "Packaging", "Office", "Tools", "Beverages", "Hardware", "General")

  val unitPresets = listOf("pcs", "box", "roll", "set", "kg", "pack")

  init {
    if (itemId != null) {
      viewModelScope.launch {
        val existing = repository.getItemById(itemId)
        if (existing != null) {
          _uiState.update {
            it.copy(
              isLoading = false,
              name = existing.name,
              sku = existing.sku,
              category = existing.category,
              unit = existing.unit,
              quantityInput = existing.quantity.toString(),
              minThresholdInput = existing.minThreshold.toString(),
              notes = existing.notes,
            )
          }
        } else {
          _uiState.update { it.copy(isLoading = false, formError = "Item not found") }
        }
      }
    }
  }

  fun onNameChange(value: String) {
    _uiState.update { it.copy(name = value, nameError = null, formError = null) }
  }

  fun onSkuChange(value: String) {
    _uiState.update { it.copy(sku = value.uppercase(), skuError = null, formError = null) }
  }

  fun onCategoryChange(value: String) {
    _uiState.update { it.copy(category = value) }
  }

  fun onUnitChange(value: String) {
    _uiState.update { it.copy(unit = value) }
  }

  fun onQuantityChange(value: String) {
    val filtered = value.filter { it.isDigit() }
    _uiState.update { it.copy(quantityInput = filtered, quantityError = null, formError = null) }
  }

  fun onMinThresholdChange(value: String) {
    val filtered = value.filter { it.isDigit() }
    _uiState.update {
      it.copy(minThresholdInput = filtered, minThresholdError = null, formError = null)
    }
  }

  fun onNotesChange(value: String) {
    _uiState.update { it.copy(notes = value) }
  }

  fun saveItem(onSaved: (Long) -> Unit) {
    val current = _uiState.value
    if (current.isSaving) return

    val cleanName = current.name.trim()
    val cleanSku = current.sku.trim().uppercase()
    val qty = current.quantityInput.toIntOrNull()
    val minThreshold = current.minThresholdInput.toIntOrNull()

    var hasError = false
    var nameErr: String? = null
    var skuErr: String? = null
    var qtyErr: String? = null
    var minErr: String? = null

    if (cleanName.isEmpty()) {
      nameErr = "Item name is required"
      hasError = true
    }
    if (cleanSku.isEmpty()) {
      skuErr = "SKU code is required"
      hasError = true
    }
    if (qty == null || qty < 0) {
      qtyErr = "Enter a valid non-negative number"
      hasError = true
    }
    if (minThreshold == null || minThreshold < 0) {
      minErr = "Enter a valid non-negative number"
      hasError = true
    }

    if (hasError) {
      _uiState.update {
        it.copy(
          nameError = nameErr,
          skuError = skuErr,
          quantityError = qtyErr,
          minThresholdError = minErr,
        )
      }
      return
    }

    _uiState.update { it.copy(isSaving = true, formError = null) }

    viewModelScope.launch {
      val safeQty = qty ?: 0
      val safeMin = minThreshold ?: 0
      if (itemId == null) {
        val result =
          repository.createItem(
            name = cleanName,
            sku = cleanSku,
            category = current.category,
            unit = current.unit,
            quantity = safeQty,
            minThreshold = safeMin,
            notes = current.notes,
          )
        result
          .onSuccess { newId ->
            _uiState.update { it.copy(isSaving = false) }
            onSaved(newId)
          }
          .onFailure { error ->
            handleSaveFailure(error)
          }
      } else {
        val result =
          repository.updateItem(
            itemId = itemId,
            name = cleanName,
            sku = cleanSku,
            category = current.category,
            unit = current.unit,
            newQuantity = safeQty,
            minThreshold = safeMin,
            notes = current.notes,
          )
        result
          .onSuccess {
            _uiState.update { it.copy(isSaving = false) }
            onSaved(itemId)
          }
          .onFailure { error ->
            handleSaveFailure(error)
          }
      }
    }
  }

  private fun handleSaveFailure(error: Throwable) {
    if (error is DuplicateSkuException) {
      _uiState.update {
        it.copy(
          isSaving = false,
          skuError = "SKU already exists in inventory",
        )
      }
    } else {
      _uiState.update {
        it.copy(
          isSaving = false,
          formError = error.message ?: "Unable to save item",
        )
      }
    }
  }
}
