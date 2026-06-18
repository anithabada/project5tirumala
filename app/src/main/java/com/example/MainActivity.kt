package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AuthScreens
import com.example.ui.MainContainer
import com.example.ui.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppScreen
import com.example.viewmodel.TirumalaViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: TirumalaViewModel = viewModel()
      MyApplicationTheme(darkTheme = viewModel.isDarkMode) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          when (viewModel.currentScreen) {
            is AppScreen.Splash -> SplashScreen(viewModel = viewModel)
            is AppScreen.Auth -> AuthScreens(viewModel = viewModel)
            is AppScreen.MainContainer -> MainContainer(viewModel = viewModel)
          }
        }
      }
    }
  }
}
