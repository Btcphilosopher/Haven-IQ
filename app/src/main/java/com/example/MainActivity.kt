package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.data.model.Property
import com.example.ui.screens.MainScreen
import com.example.ui.screens.PropertyDetailScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.HavenViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: HavenViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        var selectedProperty by remember { mutableStateOf<Property?>(null) }

        Surface(modifier = Modifier.fillMaxSize()) {
          AnimatedContent(
            targetState = selectedProperty,
            transitionSpec = {
              if (targetState != null) {
                // Navigate into details: Slide standard right to left
                slideInHorizontally { width -> width } + fadeIn() togetherWith
                        slideOutHorizontally { width -> -width } + fadeOut()
              } else {
                // Navigate back from details: Slide standard left to right
                slideInHorizontally { width -> -width } + fadeIn() togetherWith
                        slideOutHorizontally { width -> width } + fadeOut()
              }
            },
            label = "ScreenTransition"
          ) { property ->
            if (property != null) {
              PropertyDetailScreen(
                property = property,
                viewModel = viewModel,
                onBack = {
                  viewModel.clearGeminiResult()
                  selectedProperty = null
                }
              )
            } else {
              MainScreen(
                viewModel = viewModel,
                onNavigateToDetail = { selectedProperty = it }
              )
            }
          }
        }
      }
    }
  }
}
