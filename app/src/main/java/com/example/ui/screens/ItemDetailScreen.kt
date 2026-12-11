package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ItemEntity
import com.example.data.StockMovementEntity
import com.example.data.StockStatus
import com.example.data.stockStatus
import com.example.ui.components.DeleteItemDialog
import com.example.ui.components.MovementDeltaBadge
import com.example.ui.components.SkuBadge
import com.example.ui.components.StockAdjustSheet
import com.example.ui.components.StockStatusBadge
import com.example.ui.components.formatMovementTime
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VaultAmber
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCoral
import com.example.ui.theme.VaultCoralContainer
import com.example.ui.theme.VaultCyan
import com.example.ui.theme.VaultEmerald
import com.example.ui.theme.VaultEmeraldContainer
import com.example.ui.theme.VaultInk
import com.example.ui.theme.VaultInkMuted
import com.example.ui.theme.VaultInkSecondary
import com.example.ui.theme.VaultObsidian
import com.example.ui.theme.VaultOnCoralContainer
import com.example.ui.theme.VaultOnEmeraldContainer
import com.example.ui.theme.VaultSlate
import com.example.ui.theme.VaultSurfaceHigh
import com.example.ui.viewmodel.ItemDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
  viewModel: ItemDetailViewModel,
  onNavigateBack: () -> Unit,
  onNavigateToEdit: (Long) -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var showDeleteDialog by remember { mutableStateOf(false) }
  var adjustSheetInitialIn by remember { mutableStateOf<Boolean?>(null) }

  LaunchedEffect(viewModel) {
    viewModel.feedbackEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  Scaffold(
    containerColor = VaultObsidian,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.detail_title),
            style = MaterialTheme.typography.titleLarge,
            color = VaultInk,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_navigate_back),
              tint = VaultInk,
            )
          }
        },
        actions = {
          val currentItem = uiState.item
          if (currentItem != null) {
            IconButton(
              onClick = { onNavigateToEdit(currentItem.id) },
              modifier = Modifier.testTag("detail_edit_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = stringResource(R.string.cd_edit_item),
                tint = VaultCyan,
              )
            }
            IconButton(
              onClick = { showDeleteDialog = true },
              modifier = Modifier.testTag("detail_delete_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_item),
                tint = VaultCoral,
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = VaultObsidian),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val item = uiState.item
      when {
        uiState.isLoading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = VaultCyan)
          }
        }
        item == null -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Item no longer exists", color = VaultInkSecondary)
          }
        }
        else -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            item {
              ItemOverviewCard(
                item = item,
                onStockIn = { adjustSheetInitialIn = true },
                onStockOut = { adjustSheetInitialIn = false },
              )
            }

            item {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = null,
                  tint = VaultCyan,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.item_history_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = VaultInk,
                )
              }
            }

            if (uiState.movements.isEmpty()) {
              item {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = VaultSlate,
                  border = BorderStroke(1.dp, VaultBorder),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = stringResource(R.string.item_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = VaultInkSecondary,
                    modifier = Modifier.padding(16.dp),
                  )
                }
              }
            } else {
              items(items = uiState.movements, key = { it.id }) { movement ->
                ItemMovementRow(movement = movement)
              }
            }
          }
        }
      }
    }
  }

  val item = uiState.item
  if (showDeleteDialog && item != null) {
    DeleteItemDialog(
      itemName = item.name,
      itemSku = item.sku,
      onDismiss = { showDeleteDialog = false },
      onConfirmDelete = {
        showDeleteDialog = false
        viewModel.deleteItem(onDeleted = onNavigateBack)
      },
    )
  }

  val sheetIsIn = adjustSheetInitialIn
  if (sheetIsIn != null && item != null) {
    StockAdjustSheet(
      item = item,
      initialIsStockIn = sheetIsIn,
      onDismiss = { adjustSheetInitialIn = null },
      onConfirm = { delta, note ->
        viewModel.adjustStock(delta = delta, note = note)
        adjustSheetInitialIn = null
      },
    )
  }
}

@Composable
private fun ItemOverviewCard(
  item: ItemEntity,
  onStockIn: () -> Unit,
  onStockOut: () -> Unit,
) {
  val status = item.stockStatus
  val targetMax = (item.minThreshold.coerceAtLeast(1) * 2).coerceAtLeast(item.quantity).toFloat()
  val animatedFraction by
    animateFloatAsState(
      targetValue = (item.quantity / targetMax).coerceIn(0f, 1f),
      animationSpec = spring(),
      label = "stock_progress",
    )

  val statusColor =
    when (status) {
      StockStatus.IN_STOCK -> VaultEmerald
      StockStatus.LOW_STOCK -> VaultAmber
      StockStatus.OUT_OF_STOCK -> VaultCoral
    }

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, VaultBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SkuBadge(sku = item.sku)
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = VaultSurfaceHigh,
          ) {
            Text(
              text = item.category,
              style = MaterialTheme.typography.labelMedium,
              color = VaultInkSecondary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        StockStatusBadge(status = status)
      }

      Text(
        text = item.name,
        style = MaterialTheme.typography.headlineMedium,
        color = VaultInk,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Current Stock",
            style = MaterialTheme.typography.bodySmall,
            color = VaultInkSecondary,
          )
          Row(verticalAlignment = Alignment.Bottom) {
            Text(
              text = item.quantity.toString(),
              style =
                MaterialTheme.typography.displayLarge.copy(
                  fontFamily = JetBrainsMonoFamily,
                  fontWeight = FontWeight.Bold,
                ),
              color = statusColor,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = item.unit,
              style = MaterialTheme.typography.titleMedium,
              color = VaultInkSecondary,
              modifier = Modifier.padding(bottom = 6.dp),
            )
          }
        }

        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = "Min Threshold",
            style = MaterialTheme.typography.bodySmall,
            color = VaultInkSecondary,
          )
          Text(
            text = "${item.minThreshold} ${item.unit}",
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = VaultInk,
          )
        }
      }

      LinearProgressIndicator(
        progress = { animatedFraction },
        color = statusColor,
        trackColor = VaultSurfaceHigh,
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
      )

      if (item.notes.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = VaultObsidian,
          border = BorderStroke(1.dp, VaultBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = "Location / Notes",
              style = MaterialTheme.typography.labelSmall,
              color = VaultInkMuted,
            )
            Text(
              text = item.notes,
              style = MaterialTheme.typography.bodyMedium,
              color = VaultInk,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onStockIn,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = VaultEmeraldContainer,
              contentColor = VaultOnEmeraldContainer,
            ),
          border = BorderStroke(1.dp, VaultEmerald.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).height(52.dp).testTag("detail_stock_in_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_stock_in),
            style = MaterialTheme.typography.labelLarge,
          )
        }

        Button(
          onClick = onStockOut,
          enabled = item.quantity > 0,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = VaultCoralContainer,
              contentColor = VaultOnCoralContainer,
            ),
          border = BorderStroke(1.dp, VaultCoral.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).height(52.dp).testTag("detail_stock_out_button"),
        ) {
          Icon(imageVector = Icons.Rounded.Remove, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.action_stock_out),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun ItemMovementRow(movement: StockMovementEntity) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, VaultBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Text(
          text = movement.note.ifBlank { movement.type.name },
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
          color = VaultInk,
        )
        Text(
          text = "${formatMovementTime(movement.timestamp)}  ·  Balance: ${movement.resultingQuantity} ${movement.unitSnapshot}",
          style = MaterialTheme.typography.bodySmall,
          color = VaultInkSecondary,
        )
      }

      MovementDeltaBadge(delta = movement.delta, type = movement.type)
    }
  }
}
