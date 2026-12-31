package com.griefguide.app.ui.screens

import androidx.biometric.BiometricManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.griefguide.app.data.local.ThemeMode
import com.griefguide.app.ui.components.GriefGuideCard
import com.griefguide.app.ui.components.GriefGuideConfirmationDialog
import com.griefguide.app.ui.components.GriefGuideSecondaryButton
import com.griefguide.app.ui.components.SectionHeading
import com.griefguide.app.ui.components.Spacing

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val biometricAvailable = remember(context) {
        val manager = BiometricManager.from(context)
        manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusMessage()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        SectionHeading(title = "Appearance")
        GriefGuideCard {
            Text(text = "Theme", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(Spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                ThemeMode.entries.forEach { mode ->
                    val label = when (mode) {
                        ThemeMode.SYSTEM -> "System"
                        ThemeMode.LIGHT -> "Light"
                        ThemeMode.DARK -> "Dark"
                    }
                    FilterChip(
                        selected = uiState.themeMode == mode,
                        onClick = { viewModel.setThemeMode(mode) },
                        label = { Text(label) }
                    )
                }
            }
        }

        SectionHeading(title = "Preferences & Security")
        GriefGuideCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Important Date Reminders", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Allow gentle local notifications for saved dates.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = viewModel::setNotificationsEnabled
                )
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Biometric App Lock", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (biometricAvailable) {
                            "Require device biometric or credential unlock when opening GriefGuide."
                        } else {
                            "Biometric or device credential lock is not set up on this device."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = uiState.biometricLockEnabled,
                    enabled = biometricAvailable,
                    onCheckedChange = viewModel::setBiometricLockEnabled
                )
            }
        }

        SectionHeading(title = "Privacy & Data")
        GriefGuideCard {
            Text(
                text = "Your memories, unsent letters, and important dates are stored locally on your device. GriefGuide never transmits your personal journal data to external servers.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            GriefGuideSecondaryButton(
                text = "Delete All Journal Data",
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth()
            )
        }

        SectionHeading(title = "About GriefGuide")
        GriefGuideCard {
            Text(text = "GriefGuide", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Version 1.0.0",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "A calm, offline-first companion for remembrance, reflection, and gentle self-care.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SnackbarHost(hostState = snackbarHostState)
    }

    if (showDeleteConfirm) {
        GriefGuideConfirmationDialog(
            title = "Delete All Journal Data?",
            message = "This will permanently remove all saved memories and unsent letters from this device. This action cannot be undone.",
            confirmLabel = "Delete Everything",
            onConfirm = {
                viewModel.deleteAllJournalData()
                showDeleteConfirm = false
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
