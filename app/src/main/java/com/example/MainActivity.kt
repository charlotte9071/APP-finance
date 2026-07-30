package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HomeScreen
import com.example.ui.TransactionViewModel
import com.example.ui.theme.FinancasTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      FinancasTheme {
        val viewModel: TransactionViewModel = viewModel(
          factory = TransactionViewModel.Factory(application)
        )
        HomeScreen(viewModel = viewModel)
      }
    }
  }
}

