package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ItemEntity
import com.example.data.StockStatus
import com.example.data.stockStatus
import com.example.ui.components.SkuBadge
import com.example.ui.components.StockAdjustSheet
import com.example.ui.components.StockStatusBadge
import com.example.ui.components.stockTextFieldColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VaultAmber
import com.example.ui.theme.VaultAmberContainer
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCoral
import com.example.ui.theme.VaultCyan
import com.example.ui.theme.VaultCyanContainer
import com.example.ui.theme.VaultEmerald
import com.example.ui.theme.VaultInk
import com.example.ui.theme.VaultInkMuted
import com.example.ui.theme.VaultInkSecondary
import com.example.ui.theme.VaultObsidian
import com.example.ui.theme.VaultOnCyan
import com.example.ui.theme.VaultOnCyanContainer
import com.example.ui.theme.VaultSlate
import com.example.ui.theme.VaultSurfaceHigh
import com.example.ui.viewmodel.InventoryUiState
import com.example.ui.viewmodel.InventoryViewModel
import com.example.ui.viewmodel.StockFilter

@Composable
fun InventoryScreen(
  viewModel: InventoryViewModel,
  onNavigateToAdd: () -> Unit,
  onNavigateToDetail: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var adjustSheetItem by remember { mutableStateOf<ItemEntity?>(null) }

  LaunchedEffect(viewModel) {
    viewModel.feedbackEvents.collect { message -> snackbarHostState.showSnackbar(message) }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = VaultObsidian,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    floatingActionButton = {
      FloatingActionButton(
        onClick = onNavigateToAdd,
        containerColor = VaultCyan,
        contentColor = VaultOnCyan,
        modifier = Modifier.testTag("add_item_fab"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 16.dp),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.add_item),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      ) {
        InventoryHeader(
          uiState = uiState,
          onAlertsClick = {
            val next =
              if (uiState.selectedFilter == StockFilter.LOW_STOCK) StockFilter.ALL
              else StockFilter.LOW_STOCK
            viewModel.onFilterSelected(next)
          },
        )

        SearchAndFilters(
          uiState = uiState,
          onSearchQueryChange = viewModel::onSearchQueryChange,
          onFilterSelected = viewModel::onFilterSelected,
          onCategorySelected = viewModel::onCategorySelected,
        )

        when {
          uiState.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(color = VaultCyan)
            }
          }
          !uiState.hasAnyItems -> {
            EmptyVaultState(
              onAddItem = onNavigateToAdd,
              onLoadSample = viewModel::loadSampleInventory,
            )
          }
          uiState.items.isEmpty() -> {
            EmptySearchState(
              onResetFilters = {
                viewModel.onSearchQueryChange("")
                viewModel.onFilterSelected(StockFilter.ALL)
                viewModel.onCategorySelected(null)
              }
            )
          }
          else -> {
            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("inventory_list"),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(items = uiState.items, key = { it.id }) { item ->
                InventoryItemCard(
                  item = item,
                  onClick = { onNavigateToDetail(item.id) },
                  onQuickMinus = {
                    viewModel.adjustStock(itemId = item.id, delta = -1, note = "Quick stock out")
                  },
                  onQuickPlus = {
                    viewModel.adjustStock(itemId = item.id, delta = 1, note = "Quick restock")
                  },
                  onOpenAdjustSheet = { adjustSheetItem = item },
                  modifier = Modifier.animateItem(),
                )
              }
            }
          }
        }
      }
    }
  }

  adjustSheetItem?.let { targetItem ->
    StockAdjustSheet(
      item = targetItem,
      initialIsStockIn = true,
      onDismiss = { adjustSheetItem = null },
      onConfirm = { delta, note ->
        viewModel.adjustStock(itemId = targetItem.id, delta = delta, note = note)
        adjustSheetItem = null
      },
    )
  }
}

@Composable
private fun InventoryHeader(
  uiState: InventoryUiState,
  onAlertsClick: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.inventory_title),
          style = MaterialTheme.typography.headlineLarge,
          color = VaultInk,
        )
        Text(
          text = stringResource(R.string.inventory_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = VaultInkSecondary,
        )
      }

      Surface(
        shape = RoundedCornerShape(999.dp),
        color = VaultSlate,
        border = BorderStroke(1.dp, VaultBorder),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
          Box(
            modifier =
              Modifier.size(7.dp)
                .clip(RoundedCornerShape(50))
                .background(VaultEmerald)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "OFFLINE SQLITE",
            style = MaterialTheme.typography.labelSmall,
            color = VaultInkSecondary,
          )
        }
      }
    }

    val alertTotal = uiState.lowStockCount + uiState.outOfStockCount
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      KpiMiniCard(
        label = stringResource(R.string.kpi_total_skus),
        value = uiState.totalSkus.toString(),
        accentColor = VaultCyan,
        modifier = Modifier.weight(1f),
      )
      KpiMiniCard(
        label = stringResource(R.string.kpi_total_units),
        value = uiState.totalUnits.toString(),
        accentColor = VaultEmerald,
        modifier = Modifier.weight(1f),
      )
      KpiMiniCard(
        label = stringResource(R.string.kpi_low_stock),
        value = alertTotal.toString(),
        accentColor = if (alertTotal > 0) VaultAmber else VaultInkSecondary,
        containerColor = if (alertTotal > 0) VaultAmberContainer.copy(alpha = 0.45f) else VaultSlate,
        onClick = onAlertsClick,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun KpiMiniCard(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  containerColor: Color = VaultSlate,
  onClick: (() -> Unit)? = null,
) {
  Surface(
    modifier =
      modifier.clip(RoundedCornerShape(12.dp)).then(
        if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
      ),
    shape = RoundedCornerShape(12.dp),
    color = containerColor,
    border = BorderStroke(1.dp, VaultBorder),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = VaultInkSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = accentColor,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchAndFilters(
  uiState: InventoryUiState,
  onSearchQueryChange: (String) -> Unit,
  onFilterSelected: (StockFilter) -> Unit,
  onCategorySelected: (String?) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedTextField(
      value = uiState.searchQuery,
      onValueChange = onSearchQueryChange,
      placeholder = {
        Text(
          text = stringResource(R.string.search_hint),
          color = VaultInkMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = stringResource(R.string.cd_search_icon),
          tint = VaultCyan,
        )
      },
      trailingIcon = {
        if (uiState.searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Clear,
              contentDescription = stringResource(R.string.cd_clear_search),
              tint = VaultInkSecondary,
            )
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors = stockTextFieldColors(),
      modifier = Modifier.fillMaxWidth().testTag("inventory_search_input"),
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      StatusChip(
        label = stringResource(R.string.filter_all),
        selected = uiState.selectedFilter == StockFilter.ALL,
        onClick = { onFilterSelected(StockFilter.ALL) },
        testTag = "filter_chip_all",
      )
      StatusChip(
        label = "${stringResource(R.string.filter_low_stock)} (${uiState.lowStockCount})",
        selected = uiState.selectedFilter == StockFilter.LOW_STOCK,
        onClick = { onFilterSelected(StockFilter.LOW_STOCK) },
        testTag = "filter_chip_low",
      )
      StatusChip(
        label = "${stringResource(R.string.filter_out_of_stock)} (${uiState.outOfStockCount})",
        selected = uiState.selectedFilter == StockFilter.OUT_OF_STOCK,
        onClick = { onFilterSelected(StockFilter.OUT_OF_STOCK) },
        testTag = "filter_chip_out",
      )

      uiState.categories.forEach { category ->
        FilterChip(
          selected = uiState.selectedCategory == category,
          onClick = { onCategorySelected(category) },
          label = { Text(category) },
          colors =
            FilterChipDefaults.filterChipColors(
              containerColor = VaultSlate,
              labelColor = VaultInkSecondary,
              selectedContainerColor = VaultCyanContainer,
              selectedLabelColor = VaultOnCyanContainer,
            ),
          border =
            FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = uiState.selectedCategory == category,
              borderColor = VaultBorder,
              selectedBorderColor = VaultCyan,
            ),
        )
      }
    }
  }
}

@Composable
private fun StatusChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(label) },
    colors =
      FilterChipDefaults.filterChipColors(
        containerColor = VaultSlate,
        labelColor = VaultInkSecondary,
        selectedContainerColor = VaultCyan,
        selectedLabelColor = VaultOnCyan,
      ),
    border =
      FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = selected,
        borderColor = VaultBorder,
        selectedBorderColor = VaultCyan,
      ),
    modifier = Modifier.testTag(testTag),
  )
}

@Composable
private fun InventoryItemCard(
  item: ItemEntity,
  onClick: () -> Unit,
  onQuickMinus: () -> Unit,
  onQuickPlus: () -> Unit,
  onOpenAdjustSheet: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val status = item.stockStatus
  val borderColor =
    when (status) {
      StockStatus.OUT_OF_STOCK -> VaultCoral.copy(alpha = 0.55f)
      StockStatus.LOW_STOCK -> VaultAmber.copy(alpha = 0.5f)
      StockStatus.IN_STOCK -> VaultBorder
    }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag("item_card_${item.sku}"),
    shape = RoundedCornerShape(16.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          SkuBadge(sku = item.sku)
          Text(
            text = item.category,
            style = MaterialTheme.typography.bodySmall,
            color = VaultInkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        StockStatusBadge(status = status)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Column(
          modifier = Modifier.weight(1f).padding(end = 12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleMedium,
            color = VaultInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              buildString {
                append("Min threshold: ${item.minThreshold} ${item.unit}")
                if (item.notes.isNotBlank()) {
                  append("  ·  ${item.notes}")
                }
              },
            style = MaterialTheme.typography.bodySmall,
            color = VaultInkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = item.quantity.toString(),
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
              ),
            color =
              when (status) {
                StockStatus.OUT_OF_STOCK -> VaultCoral
                StockStatus.LOW_STOCK -> VaultAmber
                StockStatus.IN_STOCK -> VaultInk
              },
          )
          Text(
            text = item.unit,
            style = MaterialTheme.typography.labelSmall,
            color = VaultInkSecondary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onOpenAdjustSheet,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, VaultBorder),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.height(40.dp).testTag("adjust_button_${item.sku}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Tune,
            contentDescription = null,
            tint = VaultCyan,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Stock In / Out",
            style = MaterialTheme.typography.labelMedium,
            color = VaultInk,
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = VaultSurfaceHigh,
            border = BorderStroke(1.dp, VaultBorder),
          ) {
            IconButton(
              onClick = onQuickMinus,
              enabled = item.quantity > 0,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(44.dp)
                  .testTag("quick_minus_${item.sku}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.cd_decrease_stock),
                tint = if (item.quantity > 0) VaultCoral else VaultInkMuted,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = VaultSurfaceHigh,
            border = BorderStroke(1.dp, VaultBorder),
          ) {
            IconButton(
              onClick = onQuickPlus,
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(44.dp)
                  .testTag("quick_plus_${item.sku}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_increase_stock),
                tint = VaultEmerald,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyVaultState(
  onAddItem: () -> Unit,
  onLoadSample: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = VaultSlate,
      border = BorderStroke(1.dp, VaultBorder),
      modifier = Modifier.widthIn(max = 320.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_empty_inventory_1797008647721),
        contentDescription = "Empty inventory shelf illustration",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().height(190.dp),
      )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = stringResource(R.string.empty_inventory_title),
      style = MaterialTheme.typography.headlineSmall,
      color = VaultInk,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.empty_inventory_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = VaultInkSecondary,
      modifier = Modifier.widthIn(max = 320.dp),
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Button(
        onClick = onAddItem,
        colors = ButtonDefaults.buttonColors(containerColor = VaultCyan, contentColor = VaultOnCyan),
        modifier = Modifier.height(48.dp),
      ) {
        Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.add_item))
      }

      OutlinedButton(
        onClick = onLoadSample,
        border = BorderStroke(1.dp, VaultBorder),
        modifier = Modifier.height(48.dp).testTag("load_sample_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Inventory2,
          contentDescription = null,
          tint = VaultCyan,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(stringResource(R.string.load_sample_data), color = VaultInk)
      }
    }
  }
}

@Composable
private fun EmptySearchState(onResetFilters: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Icon(
      imageVector = Icons.Rounded.WarningAmber,
      contentDescription = null,
      tint = VaultAmber,
      modifier = Modifier.size(44.dp),
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.empty_search_title),
      style = MaterialTheme.typography.titleLarge,
      color = VaultInk,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = stringResource(R.string.empty_search_subtitle),
      style = MaterialTheme.typography.bodyMedium,
      color = VaultInkSecondary,
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedButton(
      onClick = onResetFilters,
      border = BorderStroke(1.dp, VaultBorder),
      modifier = Modifier.height(48.dp),
    ) {
      Text("Clear Filters", color = VaultCyan)
    }
  }
}
