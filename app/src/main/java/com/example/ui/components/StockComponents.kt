package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ItemEntity
import com.example.data.MovementType
import com.example.data.StockStatus
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VaultAmber
import com.example.ui.theme.VaultAmberContainer
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCoral
import com.example.ui.theme.VaultCoralContainer
import com.example.ui.theme.VaultCyan
import com.example.ui.theme.VaultCyanContainer
import com.example.ui.theme.VaultEmerald
import com.example.ui.theme.VaultEmeraldContainer
import com.example.ui.theme.VaultInk
import com.example.ui.theme.VaultInkSecondary
import com.example.ui.theme.VaultObsidian
import com.example.ui.theme.VaultOnAmberContainer
import com.example.ui.theme.VaultOnCoralContainer
import com.example.ui.theme.VaultOnCyan
import com.example.ui.theme.VaultOnCyanContainer
import com.example.ui.theme.VaultOnEmerald
import com.example.ui.theme.VaultOnEmeraldContainer
import com.example.ui.theme.VaultSlate
import com.example.ui.theme.VaultSurfaceHigh
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SkuBadge(sku: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(6.dp),
    color = VaultSurfaceHigh,
    border = BorderStroke(1.dp, VaultBorder),
  ) {
    Text(
      text = sku,
      style =
        MaterialTheme.typography.labelSmall.copy(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Medium,
        ),
      color = VaultCyan,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun StockStatusBadge(status: StockStatus, modifier: Modifier = Modifier) {
  val (bgColor, textColor, dotColor, label) =
    when (status) {
      StockStatus.IN_STOCK ->
        Quadruple(
          VaultEmeraldContainer,
          VaultOnEmeraldContainer,
          VaultEmerald,
          stringResource(R.string.status_in_stock),
        )
      StockStatus.LOW_STOCK ->
        Quadruple(
          VaultAmberContainer,
          VaultOnAmberContainer,
          VaultAmber,
          stringResource(R.string.status_low_stock),
        )
      StockStatus.OUT_OF_STOCK ->
        Quadruple(
          VaultCoralContainer,
          VaultOnCoralContainer,
          VaultCoral,
          stringResource(R.string.status_out_of_stock),
        )
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(999.dp),
    color = bgColor,
    border = BorderStroke(1.dp, dotColor.copy(alpha = 0.4f)),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = textColor,
      )
    }
  }
}

@Composable
fun MovementDeltaBadge(delta: Int, type: MovementType, modifier: Modifier = Modifier) {
  val (bgColor, fgColor, text) =
    when {
      type == MovementType.INITIAL ->
        Triple(VaultCyanContainer, VaultOnCyanContainer, "+$delta INIT")
      delta > 0 -> Triple(VaultEmeraldContainer, VaultOnEmeraldContainer, "+$delta IN")
      else -> Triple(VaultCoralContainer, VaultOnCoralContainer, "$delta OUT")
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = bgColor,
    border = BorderStroke(1.dp, fgColor.copy(alpha = 0.25f)),
  ) {
    Text(
      text = text,
      style =
        MaterialTheme.typography.labelSmall.copy(
          fontFamily = JetBrainsMonoFamily,
          fontWeight = FontWeight.Bold,
        ),
      color = fgColor,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StockAdjustSheet(
  item: ItemEntity,
  initialIsStockIn: Boolean = true,
  onDismiss: () -> Unit,
  onConfirm: (delta: Int, note: String) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var isStockIn by remember { mutableStateOf(initialIsStockIn) }
  var qtyText by remember { mutableStateOf("1") }
  var noteText by remember { mutableStateOf("") }

  val parsedQty = qtyText.toIntOrNull() ?: 0
  val delta = if (isStockIn) parsedQty else -parsedQty
  val resultingQty = item.quantity + delta
  val isValid = parsedQty > 0 && resultingQty >= 0

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = VaultSlate,
    contentColor = VaultInk,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 20.dp)
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.adjust_sheet_title),
          style = MaterialTheme.typography.headlineSmall,
          color = VaultInk,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SkuBadge(sku = item.sku)
          Text(
            text = item.name,
            style = MaterialTheme.typography.bodyMedium,
            color = VaultInkSecondary,
          )
        }
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = isStockIn,
          onClick = { isStockIn = true },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          colors =
            SegmentedButtonDefaults.colors(
              activeContainerColor = VaultEmeraldContainer,
              activeContentColor = VaultOnEmeraldContainer,
              inactiveContainerColor = VaultObsidian,
              inactiveContentColor = VaultInkSecondary,
              activeBorderColor = VaultEmerald,
              inactiveBorderColor = VaultBorder,
            ),
          modifier = Modifier.testTag("adjust_mode_in"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.action_stock_in))
        }
        SegmentedButton(
          selected = !isStockIn,
          onClick = { isStockIn = false },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          colors =
            SegmentedButtonDefaults.colors(
              activeContainerColor = VaultCoralContainer,
              activeContentColor = VaultOnCoralContainer,
              inactiveContainerColor = VaultObsidian,
              inactiveContentColor = VaultInkSecondary,
              activeBorderColor = VaultCoral,
              inactiveBorderColor = VaultBorder,
            ),
          modifier = Modifier.testTag("adjust_mode_out"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Remove,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.action_stock_out))
        }
      }

      OutlinedTextField(
        value = qtyText,
        onValueChange = { input -> qtyText = input.filter { it.isDigit() } },
        label = { Text(stringResource(R.string.adjust_quantity_label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        suffix = { Text(item.unit, color = VaultInkSecondary) },
        isError = !isStockIn && parsedQty > item.quantity,
        supportingText = {
          if (!isStockIn && parsedQty > item.quantity) {
            Text(
              text = stringResource(R.string.error_insufficient_stock, item.quantity),
              color = VaultCoral,
            )
          } else {
            Text(
              text = "Current: ${item.quantity} ${item.unit}  →  After: ${resultingQty.coerceAtLeast(0)} ${item.unit}",
              color = VaultInkSecondary,
            )
          }
        },
        colors = stockTextFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("adjust_quantity_input"),
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(1, 5, 10, 25, 50).forEach { preset ->
          FilterChip(
            selected = parsedQty == preset,
            onClick = { qtyText = preset.toString() },
            label = {
              Text(
                text = if (isStockIn) "+$preset" else "-$preset",
                fontFamily = JetBrainsMonoFamily,
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                containerColor = VaultObsidian,
                labelColor = VaultInkSecondary,
                selectedContainerColor = VaultCyanContainer,
                selectedLabelColor = VaultOnCyanContainer,
              ),
          )
        }
      }

      OutlinedTextField(
        value = noteText,
        onValueChange = { noteText = it },
        label = { Text(stringResource(R.string.adjust_note_label)) },
        placeholder = {
          Text(if (isStockIn) "e.g. Supplier delivery #402" else "e.g. Customer order #118")
        },
        singleLine = true,
        colors = stockTextFieldColors(),
        modifier = Modifier.fillMaxWidth().testTag("adjust_note_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).height(48.dp),
          border = BorderStroke(1.dp, VaultBorder),
        ) {
          Text(stringResource(R.string.action_cancel), color = VaultInkSecondary)
        }
        Button(
          onClick = {
            if (isValid) {
              onConfirm(delta, noteText)
            }
          },
          enabled = isValid,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (isStockIn) VaultEmerald else VaultCoral,
              contentColor = if (isStockIn) VaultOnEmerald else VaultInk,
            ),
          modifier = Modifier.weight(1.4f).height(48.dp).testTag("adjust_confirm_button"),
        ) {
          Text(
            text =
              if (isStockIn) "Add +$parsedQty ${item.unit}" else "Deduct -$parsedQty ${item.unit}",
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
fun DeleteItemDialog(
  itemName: String,
  itemSku: String,
  onDismiss: () -> Unit,
  onConfirmDelete: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = VaultSlate,
    titleContentColor = VaultInk,
    textContentColor = VaultInkSecondary,
    icon = {
      Icon(
        imageVector = Icons.Rounded.DeleteOutline,
        contentDescription = null,
        tint = VaultCoral,
      )
    },
    title = { Text(stringResource(R.string.delete_dialog_title)) },
    text = { Text(stringResource(R.string.delete_dialog_message, itemName, itemSku)) },
    confirmButton = {
      Button(
        onClick = onConfirmDelete,
        colors = ButtonDefaults.buttonColors(containerColor = VaultCoral, contentColor = VaultInk),
        modifier = Modifier.testTag("confirm_delete_button"),
      ) {
        Text(stringResource(R.string.action_delete))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(stringResource(R.string.action_cancel), color = VaultInkSecondary)
      }
    },
  )
}

@Composable
fun stockTextFieldColors() =
  OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VaultCyan,
    unfocusedBorderColor = VaultBorder,
    focusedLabelColor = VaultCyan,
    unfocusedLabelColor = VaultInkSecondary,
    focusedTextColor = VaultInk,
    unfocusedTextColor = VaultInk,
    cursorColor = VaultCyan,
    focusedContainerColor = VaultObsidian,
    unfocusedContainerColor = VaultObsidian,
    errorBorderColor = VaultCoral,
    errorLabelColor = VaultCoral,
  )

fun formatMovementTime(timestamp: Long): String {
  val fmt = SimpleDateFormat("HH:mm · MMM d", Locale.US)
  return fmt.format(Date(timestamp))
}

fun formatTimeOnly(timestamp: Long): String {
  val fmt = SimpleDateFormat("HH:mm", Locale.US)
  return fmt.format(Date(timestamp))
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
