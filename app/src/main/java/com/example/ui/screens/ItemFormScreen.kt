package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.stockTextFieldColors
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCoral
import com.example.ui.theme.VaultCyan
import com.example.ui.theme.VaultCyanContainer
import com.example.ui.theme.VaultInk
import com.example.ui.theme.VaultInkSecondary
import com.example.ui.theme.VaultObsidian
import com.example.ui.theme.VaultOnCyan
import com.example.ui.theme.VaultOnCyanContainer
import com.example.ui.theme.VaultSlate
import com.example.ui.viewmodel.ItemFormViewModel
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ItemFormScreen(
  viewModel: ItemFormViewModel,
  onNavigateBack: () -> Unit,
  onSaved: (Long) -> Unit,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Scaffold(
    containerColor = VaultObsidian,
    topBar = {
      TopAppBar(
        title = {
          Text(
            text =
              if (uiState.isEditMode) stringResource(R.string.form_title_edit)
              else stringResource(R.string.form_title_create),
            style = MaterialTheme.typography.titleLarge,
            color = VaultInk,
          )
        },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_navigate_back),
              tint = VaultInk,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = VaultObsidian),
      )
    },
    bottomBar = {
      Surface(
        color = VaultSlate,
        border = BorderStroke(1.dp, VaultBorder),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .navigationBarsPadding()
              .imePadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onNavigateBack,
            border = BorderStroke(1.dp, VaultBorder),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text(stringResource(R.string.action_cancel), color = VaultInkSecondary)
          }
          Button(
            onClick = { viewModel.saveItem(onSaved = onSaved) },
            enabled = !uiState.isSaving && !uiState.isLoading,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = VaultCyan,
                contentColor = VaultOnCyan,
              ),
            modifier = Modifier.weight(1.5f).height(48.dp).testTag("form_save_button"),
          ) {
            Text(
              text =
                if (uiState.isEditMode) stringResource(R.string.action_update)
                else stringResource(R.string.action_save),
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    },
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
        Column(
          modifier =
            Modifier.fillMaxSize()
              .widthIn(max = 720.dp)
              .verticalScroll(rememberScrollState())
              .padding(16.dp)
              .testTag("item_form_screen"),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          uiState.formError?.let { errorMsg ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = VaultCoral.copy(alpha = 0.18f),
              border = BorderStroke(1.dp, VaultCoral),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = errorMsg,
                color = VaultCoral,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          OutlinedTextField(
            value = uiState.name,
            onValueChange = viewModel::onNameChange,
            label = { Text(stringResource(R.string.field_name_label)) },
            placeholder = { Text("e.g. USB-C Braided Cable 2m") },
            singleLine = true,
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { err -> { Text(err, color = VaultCoral) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            colors = stockTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("form_name_input"),
          )

          OutlinedTextField(
            value = uiState.sku,
            onValueChange = viewModel::onSkuChange,
            label = { Text(stringResource(R.string.field_sku_label)) },
            placeholder = { Text("e.g. EL-104") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFamily),
            isError = uiState.skuError != null,
            supportingText = uiState.skuError?.let { err -> { Text(err, color = VaultCoral) } },
            trailingIcon = {
              if (!uiState.isEditMode) {
                TextButton(
                  onClick = {
                    val prefix = uiState.category.take(2).uppercase().ifBlank { "SV" }
                    val code = Random.nextInt(100, 999)
                    viewModel.onSkuChange("$prefix-$code")
                  }
                ) {
                  Text("Auto", color = VaultCyan)
                }
              }
            },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors = stockTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("form_sku_input"),
          )

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = uiState.category,
              onValueChange = viewModel::onCategoryChange,
              label = { Text(stringResource(R.string.field_category_label)) },
              singleLine = true,
              colors = stockTextFieldColors(),
              modifier = Modifier.fillMaxWidth().testTag("form_category_input"),
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              viewModel.categoryPresets.forEach { preset ->
                FilterChip(
                  selected = uiState.category.equals(preset, ignoreCase = true),
                  onClick = { viewModel.onCategoryChange(preset) },
                  label = { Text(preset) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      containerColor = VaultSlate,
                      labelColor = VaultInkSecondary,
                      selectedContainerColor = VaultCyanContainer,
                      selectedLabelColor = VaultOnCyanContainer,
                    ),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedTextField(
              value = uiState.quantityInput,
              onValueChange = viewModel::onQuantityChange,
              label = { Text(stringResource(R.string.field_quantity_label)) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              textStyle =
                MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
              isError = uiState.quantityError != null,
              supportingText =
                uiState.quantityError?.let { err -> { Text(err, color = VaultCoral) } },
              colors = stockTextFieldColors(),
              modifier = Modifier.weight(1f).testTag("form_quantity_input"),
            )

            OutlinedTextField(
              value = uiState.minThresholdInput,
              onValueChange = viewModel::onMinThresholdChange,
              label = { Text(stringResource(R.string.field_min_threshold_label)) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              textStyle =
                MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
              isError = uiState.minThresholdError != null,
              supportingText =
                uiState.minThresholdError?.let { err -> { Text(err, color = VaultCoral) } },
              colors = stockTextFieldColors(),
              modifier = Modifier.weight(1f).testTag("form_min_threshold_input"),
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = uiState.unit,
              onValueChange = viewModel::onUnitChange,
              label = { Text(stringResource(R.string.field_unit_label)) },
              singleLine = true,
              colors = stockTextFieldColors(),
              modifier = Modifier.fillMaxWidth().testTag("form_unit_input"),
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              viewModel.unitPresets.forEach { preset ->
                FilterChip(
                  selected = uiState.unit.equals(preset, ignoreCase = true),
                  onClick = { viewModel.onUnitChange(preset) },
                  label = { Text(preset) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      containerColor = VaultSlate,
                      labelColor = VaultInkSecondary,
                      selectedContainerColor = VaultCyanContainer,
                      selectedLabelColor = VaultOnCyanContainer,
                    ),
                )
              }
            }
          }

          OutlinedTextField(
            value = uiState.notes,
            onValueChange = viewModel::onNotesChange,
            label = { Text(stringResource(R.string.field_notes_label)) },
            placeholder = { Text("e.g. Aisle A1 - Bin 3") },
            minLines = 2,
            maxLines = 4,
            colors = stockTextFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("form_notes_input"),
          )

          Spacer(modifier = Modifier.height(24.dp))
        }
      }
    }
  }
}
