package com.griefguide.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.griefguide.app.navigation.GriefGuideNavHost
import com.griefguide.app.ui.theme.GriefGuideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as GriefGuideApplication).container

        setContent {
            GriefGuideTheme {
                GriefGuideNavHost(appContainer = appContainer)
            }
        }
    }
}
