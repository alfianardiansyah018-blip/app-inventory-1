package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.InventoryRepository
import com.example.data.StockDatabase
import com.example.ui.StockVaultApp
import com.example.ui.theme.StockVaultTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    val database = StockDatabase.getInstance(applicationContext)
    val repository = InventoryRepository(database)

    setContent {
      StockVaultTheme {
        StockVaultApp(repository = repository)
      }
    }
  }
}
