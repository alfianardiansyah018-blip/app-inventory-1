package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ItemEntity
import com.example.data.StockMovementEntity
import com.example.data.StockStatus
import com.example.data.stockStatus
import com.example.ui.components.MovementDeltaBadge
import com.example.ui.components.SkuBadge
import com.example.ui.components.StockAdjustSheet
import com.example.ui.components.formatTimeOnly
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VaultAmber
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCoral
import com.example.ui.theme.VaultCyan
import com.example.ui.theme.VaultCyanContainer
import com.example.ui.theme.VaultEmerald
import com.example.ui.theme.VaultEmeraldContainer
import com.example.ui.theme.VaultInk
import com.example.ui.theme.VaultInkMuted
import com.example.ui.theme.VaultInkSecondary
import com.example.ui.theme.VaultObsidian
import com.example.ui.theme.VaultOnCyanContainer
import com.example.ui.theme.VaultOnEmeraldContainer
import com.example.ui.theme.VaultSlate
import com.example.ui.theme.VaultSurfaceHigh
import com.example.ui.viewmodel.DailyBarPoint
import com.example.ui.viewmodel.DailyReportViewModel

@Composable
fun DailyReportScreen(
  viewModel: DailyReportViewModel,
  onNavigateToDetail: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var restockTarget by remember { mutableStateOf<ItemEntity?>(null) }

  LaunchedEffect(viewModel) {
    viewModel.feedbackEvents.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = VaultObsidian,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = VaultCyan)
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).testTag("daily_report_screen"),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stringResource(R.string.report_title),
                style = MaterialTheme.typography.headlineLarge,
                color = VaultInk,
              )
              Text(
                text = stringResource(R.string.report_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = VaultInkSecondary,
              )
            }
          }

          item {
            DateSwitcherCard(
              dateTitle = uiState.dateTitle,
              dateSubtitle = uiState.dateSubtitle,
              isToday = uiState.isToday,
              onPreviousDay = viewModel::previousDay,
              onNextDay = viewModel::nextDay,
              onJumpToToday = viewModel::jumpToToday,
            )
          }

          item {
            DailySummaryKpis(
              totalIn = uiState.totalIn,
              totalOut = uiState.totalOut,
              netChange = uiState.netChange,
            )
          }

          item {
            SevenDayActivityCard(
              bars = uiState.sevenDayActivity,
              onSelectBar = viewModel::selectDayOffset,
            )
          }

          item {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (uiState.lowStockAlerts.isEmpty()) VaultEmerald else VaultAmber,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text =
                  "${stringResource(R.string.report_alerts_title)} (${uiState.lowStockAlerts.size})",
                style = MaterialTheme.typography.titleMedium,
                color = VaultInk,
              )
            }
          }

          if (uiState.lowStockAlerts.isEmpty()) {
            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = VaultEmeraldContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, VaultEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircleOutline,
                    contentDescription = null,
                    tint = VaultEmerald,
                  )
                  Text(
                    text = stringResource(R.string.report_alerts_clear),
                    style = MaterialTheme.typography.bodyMedium,
                    color = VaultOnEmeraldContainer,
                  )
                }
              }
            }
          } else {
            items(items = uiState.lowStockAlerts, key = { "alert_${it.id}" }) { alertItem ->
              LowStockAlertCard(
                item = alertItem,
                onClick = { onNavigateToDetail(alertItem.id) },
                onRestock = { restockTarget = alertItem },
              )
            }
          }

          item {
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ReceiptLong,
                  contentDescription = null,
                  tint = VaultCyan,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = stringResource(R.string.report_ledger_title),
                  style = MaterialTheme.typography.titleMedium,
                  color = VaultInk,
                )
              }
              Text(
                text = "${uiState.movementCount} entries",
                style = MaterialTheme.typography.labelSmall,
                color = VaultInkSecondary,
              )
            }
          }

          if (uiState.dailyMovements.isEmpty()) {
            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = VaultSlate,
                border = BorderStroke(1.dp, VaultBorder),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = stringResource(R.string.report_ledger_empty),
                  style = MaterialTheme.typography.bodyMedium,
                  color = VaultInkSecondary,
                  modifier = Modifier.padding(16.dp),
                )
              }
            }
          } else {
            items(items = uiState.dailyMovements, key = { "ledger_${it.id}" }) { movement ->
              DailyLedgerRow(
                movement = movement,
                onClick = { movement.itemId?.let(onNavigateToDetail) },
              )
            }
          }
        }
      }
    }
  }

  restockTarget?.let { target ->
    StockAdjustSheet(
      item = target,
      initialIsStockIn = true,
      onDismiss = { restockTarget = null },
      onConfirm = { delta, note ->
        viewModel.quickRestock(item = target, quantity = delta, note = note)
        restockTarget = null
      },
    )
  }
}

@Composable
private fun DateSwitcherCard(
  dateTitle: String,
  dateSubtitle: String,
  isToday: Boolean,
  onPreviousDay: () -> Unit,
  onNextDay: () -> Unit,
  onJumpToToday: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, VaultBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      IconButton(
        onClick = onPreviousDay,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("report_prev_day"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = stringResource(R.string.cd_previous_day),
          tint = VaultCyan,
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = dateTitle,
          style = MaterialTheme.typography.titleMedium,
          color = VaultInk,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = dateSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = VaultInkSecondary,
          )
          if (!isToday) {
            TextButton(
              onClick = onJumpToToday,
              contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
              modifier = Modifier.height(24.dp),
            ) {
              Text(
                text = stringResource(R.string.label_today),
                style = MaterialTheme.typography.labelSmall,
                color = VaultCyan,
              )
            }
          }
        }
      }

      IconButton(
        onClick = onNextDay,
        enabled = !isToday,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("report_next_day"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = stringResource(R.string.cd_next_day),
          tint = if (isToday) VaultInkMuted else VaultCyan,
        )
      }
    }
  }
}

@Composable
private fun DailySummaryKpis(
  totalIn: Int,
  totalOut: Int,
  netChange: Int,
) {
  val netPrefix = if (netChange > 0) "+" else ""
  val netColor =
    when {
      netChange > 0 -> VaultEmerald
      netChange < 0 -> VaultCoral
      else -> VaultCyan
    }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    ReportKpiCard(
      label = stringResource(R.string.report_stock_in),
      value = "+$totalIn",
      accentColor = VaultEmerald,
      modifier = Modifier.weight(1f).testTag("report_kpi_in"),
    )
    ReportKpiCard(
      label = stringResource(R.string.report_stock_out),
      value = "-$totalOut",
      accentColor = VaultCoral,
      modifier = Modifier.weight(1f).testTag("report_kpi_out"),
    )
    ReportKpiCard(
      label = stringResource(R.string.report_net_change),
      value = "$netPrefix$netChange",
      accentColor = netColor,
      modifier = Modifier.weight(1f).testTag("report_kpi_net"),
    )
  }
}

@Composable
private fun ReportKpiCard(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, VaultBorder),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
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
          MaterialTheme.typography.headlineSmall.copy(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
          ),
        color = accentColor,
      )
    }
  }
}

@Composable
private fun SevenDayActivityCard(
  bars: List<DailyBarPoint>,
  onSelectBar: (Int) -> Unit,
) {
  val maxVal = (bars.maxOfOrNull { maxOf(it.stockIn, it.stockOut) } ?: 0).coerceAtLeast(4)

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, VaultBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.report_7day_title),
          style = MaterialTheme.typography.titleMedium,
          color = VaultInk,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          LegendDot(color = VaultEmerald, label = "In")
          LegendDot(color = VaultCoral, label = "Out")
        }
      }

      Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val barGroupCount = bars.size.coerceAtLeast(1)
        val groupWidth = size.width / barGroupCount
        val barWidth = (groupWidth * 0.24f).coerceIn(6.dp.toPx(), 18.dp.toPx())
        val gap = 4.dp.toPx()

        // Subtle baseline and mid grid lines
        drawLine(
          color = VaultBorder,
          start = Offset(0f, size.height - 2f),
          end = Offset(size.width, size.height - 2f),
          strokeWidth = 1.dp.toPx(),
        )
        drawLine(
          color = VaultBorder.copy(alpha = 0.45f),
          start = Offset(0f, size.height * 0.5f),
          end = Offset(size.width, size.height * 0.5f),
          strokeWidth = 1.dp.toPx(),
        )

        bars.forEachIndexed { index, point ->
          val centerX = groupWidth * index + groupWidth / 2f
          if (point.isSelected) {
            drawRoundRect(
              color = VaultCyanContainer.copy(alpha = 0.55f),
              topLeft = Offset(groupWidth * index + 4.dp.toPx(), 0f),
              size = Size(groupWidth - 8.dp.toPx(), size.height),
              cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )
          }

          val inHeight =
            if (point.stockIn > 0) ((point.stockIn.toFloat() / maxVal) * (size.height - 10f)).coerceAtLeast(6.dp.toPx())
            else 2.dp.toPx()
          val outHeight =
            if (point.stockOut > 0) ((point.stockOut.toFloat() / maxVal) * (size.height - 10f)).coerceAtLeast(6.dp.toPx())
            else 2.dp.toPx()

          drawRoundRect(
            color = if (point.stockIn > 0) VaultEmerald else VaultSurfaceHigh,
            topLeft = Offset(centerX - barWidth - gap / 2f, size.height - inHeight - 2f),
            size = Size(barWidth, inHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
          )

          drawRoundRect(
            color = if (point.stockOut > 0) VaultCoral else VaultSurfaceHigh,
            topLeft = Offset(centerX + gap / 2f, size.height - outHeight - 2f),
            size = Size(barWidth, outHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        bars.forEach { point ->
          Box(
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .clickable { onSelectBar(point.dayOffset) }
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = point.dayLabel,
              style =
                MaterialTheme.typography.labelSmall.copy(
                  fontWeight = if (point.isSelected) FontWeight.Bold else FontWeight.Normal,
                ),
              color = if (point.isSelected) VaultCyan else VaultInkSecondary,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = VaultInkSecondary)
  }
}

@Composable
private fun LowStockAlertCard(
  item: ItemEntity,
  onClick: () -> Unit,
  onRestock: () -> Unit,
) {
  val isOut = item.stockStatus == StockStatus.OUT_OF_STOCK
  val accentColor = if (isOut) VaultCoral else VaultAmber

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SkuBadge(sku = item.sku)
          Text(
            text = "${item.quantity} / ${item.minThreshold} ${item.unit}",
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
              ),
            color = accentColor,
          )
        }
        Text(
          text = item.name,
          style = MaterialTheme.typography.titleSmall,
          color = VaultInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      OutlinedButton(
        onClick = onRestock,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, VaultEmerald.copy(alpha = 0.6f)),
        colors =
          ButtonDefaults.outlinedButtonColors(
            containerColor = VaultEmeraldContainer.copy(alpha = 0.45f),
            contentColor = VaultOnEmeraldContainer,
          ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.height(40.dp).testTag("restock_alert_${item.sku}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text("Restock", style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

@Composable
private fun DailyLedgerRow(
  movement: StockMovementEntity,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(enabled = movement.itemId != null, onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = VaultSlate,
    border = BorderStroke(1.dp, VaultBorder),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f).padding(end = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SkuBadge(sku = movement.skuSnapshot)
          Text(
            text = formatTimeOnly(movement.timestamp),
            style = MaterialTheme.typography.labelSmall,
            color = VaultInkMuted,
          )
        }
        Text(
          text = movement.itemNameSnapshot,
          style = MaterialTheme.typography.titleSmall,
          color = VaultInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "${movement.note.ifBlank { movement.type.name }}  ·  Balance: ${movement.resultingQuantity} ${movement.unitSnapshot}",
          style = MaterialTheme.typography.bodySmall,
          color = VaultInkSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      MovementDeltaBadge(delta = movement.delta, type = movement.type)
    }
  }
}
