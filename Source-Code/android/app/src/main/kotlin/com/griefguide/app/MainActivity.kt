package com.griefguide.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.griefguide.app.data.local.ThemeMode
import com.griefguide.app.navigation.GriefGuideNavHost
import com.griefguide.app.ui.components.GriefGuidePrimaryButton
import com.griefguide.app.ui.components.Spacing
import com.griefguide.app.ui.theme.GriefGuideTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as GriefGuideApplication).container

        setContent {
            val themeMode by appContainer.userPreferencesRepository.themeMode
                .collectAsState(initial = ThemeMode.SYSTEM)
            val biometricLockEnabled by appContainer.userPreferencesRepository.biometricLockEnabled
                .collectAsState(initial = false)
            var isUnlocked by remember { mutableStateOf(false) }

            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(biometricLockEnabled) {
                if (!biometricLockEnabled) {
                    isUnlocked = true
                }
            }

            GriefGuideTheme(darkTheme = darkTheme) {
                if (biometricLockEnabled && !isUnlocked) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(Spacing.lg),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "GriefGuide is Locked",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.height(Spacing.md))
                            GriefGuidePrimaryButton(
                                text = "Unlock",
                                onClick = {
                                    authenticateWithBiometrics(
                                        onSuccess = { isUnlocked = true }
                                    )
                                }
                            )
                        }
                    }
                } else {
                    GriefGuideNavHost(appContainer = appContainer)
                }
            }
        }
    }

    private fun authenticateWithBiometrics(onSuccess: () -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock GriefGuide")
            .setSubtitle("Verify your identity to access your private journal")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        prompt.authenticate(promptInfo)
    }
}
