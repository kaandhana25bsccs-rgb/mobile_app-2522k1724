package com.griefguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.griefguide.app.ui.screens.HomeScreen
import com.griefguide.app.ui.screens.HomeViewModel
import com.griefguide.app.ui.theme.GriefGuideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as GriefGuideApplication).container

        setContent {
            GriefGuideTheme {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(appContainer.getWelcomeMessageUseCase)
                )
                HomeScreen(viewModel = homeViewModel)
            }
        }
    }
}
