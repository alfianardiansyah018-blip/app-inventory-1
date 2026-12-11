package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StockVaultDarkColorScheme =
  darkColorScheme(
    primary = VaultCyan,
    onPrimary = VaultOnCyan,
    primaryContainer = VaultCyanContainer,
    onPrimaryContainer = VaultOnCyanContainer,
    secondary = VaultEmerald,
    onSecondary = VaultOnEmerald,
    secondaryContainer = VaultEmeraldContainer,
    onSecondaryContainer = VaultOnEmeraldContainer,
    tertiary = VaultAmber,
    onTertiary = VaultOnAmber,
    tertiaryContainer = VaultAmberContainer,
    onTertiaryContainer = VaultOnAmberContainer,
    error = VaultCoral,
    onError = VaultOnCoral,
    errorContainer = VaultCoralContainer,
    onErrorContainer = VaultOnCoralContainer,
    background = VaultObsidian,
    onBackground = VaultInk,
    surface = VaultObsidian,
    onSurface = VaultInk,
    surfaceVariant = VaultSurfaceHigh,
    onSurfaceVariant = VaultInkSecondary,
    surfaceContainerLowest = VaultObsidian,
    surfaceContainerLow = VaultObsidianElevated,
    surfaceContainer = VaultSlate,
    surfaceContainerHigh = VaultSurfaceHigh,
    surfaceContainerHighest = VaultSurfaceBright,
    outline = VaultBorderStrong,
    outlineVariant = VaultBorder,
  )

val StockVaultShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun StockVaultTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = StockVaultDarkColorScheme,
    typography = StockVaultTypography,
    shapes = StockVaultShapes,
    content = content,
  )
}
