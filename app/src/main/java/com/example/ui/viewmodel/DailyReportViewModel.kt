package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InventoryRepository
import com.example.data.ItemEntity
import com.example.data.StockMovementEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DailyBarPoint(
  val dayOffset: Int,
  val dayLabel: String,
  val stockIn: Int,
  val stockOut: Int,
  val isSelected: Boolean,
)

data class DailyReportUiState(
  val isLoading: Boolean = true,
  val dayOffset: Int = 0,
  val isToday: Boolean = true,
  val dateTitle: String = "",
  val dateSubtitle: String = "",
  val totalIn: Int = 0,
  val totalOut: Int = 0,
  val netChange: Int = 0,
  val movementCount: Int = 0,
  val dailyMovements: List<StockMovementEntity> = emptyList(),
  val sevenDayActivity: List<DailyBarPoint> = emptyList(),
  val lowStockAlerts: List<ItemEntity> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class DailyReportViewModel(
  private val repository: InventoryRepository,
) : ViewModel() {

  private val selectedDayOffset = MutableStateFlow(0)

  private val _feedbackEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val feedbackEvents: SharedFlow<String> = _feedbackEvents.asSharedFlow()

  private val dayTitleFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
  private val shortDayFormat = SimpleDateFormat("EEE", Locale.US)
  private val fullDateFormat = SimpleDateFormat("MMMM d, yyyy", Locale.US)

  val uiState: StateFlow<DailyReportUiState> =
    selectedDayOffset
      .flatMapLatest { offset ->
        val windowStart = dayStartMillis(offset - 6)
        val windowEnd = dayStartMillis(offset + 1)
        combine(
          repository.observeMovementsBetween(windowStart, windowEnd),
          repository.lowStockItems,
        ) { windowMovements, lowStockItems ->
          val selectedStart = dayStartMillis(offset)
          val selectedEnd = dayStartMillis(offset + 1)

          val selectedMovements =
            windowMovements.filter { it.timestamp in selectedStart until selectedEnd }

          val totalIn = selectedMovements.filter { it.delta > 0 }.sumOf { it.delta }
          val totalOut = selectedMovements.filter { it.delta < 0 }.sumOf { -it.delta }

          val sevenDayBars =
            (offset - 6..offset).map { barOffset ->
              val start = dayStartMillis(barOffset)
              val end = dayStartMillis(barOffset + 1)
              val dayMoves = windowMovements.filter { it.timestamp in start until end }
              val inSum = dayMoves.filter { it.delta > 0 }.sumOf { it.delta }
              val outSum = dayMoves.filter { it.delta < 0 }.sumOf { -it.delta }
              DailyBarPoint(
                dayOffset = barOffset,
                dayLabel =
                  if (barOffset == 0) "Today" else shortDayFormat.format(Date(start)),
                stockIn = inSum,
                stockOut = outSum,
                isSelected = barOffset == offset,
              )
            }

          val dateObj = Date(selectedStart)
          val title =
            when (offset) {
              0 -> "Today · ${dayTitleFormat.format(dateObj)}"
              -1 -> "Yesterday · ${dayTitleFormat.format(dateObj)}"
              else -> dayTitleFormat.format(dateObj)
            }

          DailyReportUiState(
            isLoading = false,
            dayOffset = offset,
            isToday = offset == 0,
            dateTitle = title,
            dateSubtitle = fullDateFormat.format(dateObj),
            totalIn = totalIn,
            totalOut = totalOut,
            netChange = totalIn - totalOut,
            movementCount = selectedMovements.size,
            dailyMovements = selectedMovements,
            sevenDayActivity = sevenDayBars,
            lowStockAlerts = lowStockItems,
          )
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DailyReportUiState(isLoading = true),
      )

  fun previousDay() {
    selectedDayOffset.value -= 1
  }

  fun nextDay() {
    if (selectedDayOffset.value < 0) {
      selectedDayOffset.value += 1
    }
  }

  fun selectDayOffset(offset: Int) {
    if (offset <= 0) {
      selectedDayOffset.value = offset
    }
  }

  fun jumpToToday() {
    selectedDayOffset.value = 0
  }

  fun quickRestock(item: ItemEntity, quantity: Int, note: String) {
    viewModelScope.launch {
      val result = repository.adjustStock(itemId = item.id, delta = quantity, note = note)
      result.onSuccess { newQty ->
        _feedbackEvents.tryEmit("Restocked ${item.sku} (+$quantity) · Now $newQty ${item.unit}")
      }
      result.onFailure { error ->
        _feedbackEvents.tryEmit(error.message ?: "Unable to restock item")
      }
    }
  }

  private fun dayStartMillis(dayOffset: Int): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    cal.add(Calendar.DAY_OF_YEAR, dayOffset)
    return cal.timeInMillis
  }
}
