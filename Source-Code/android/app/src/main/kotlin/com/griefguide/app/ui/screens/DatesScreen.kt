package com.griefguide.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.griefguide.app.data.local.ImportantDateEntity
import com.griefguide.app.data.local.ImportantDateType
import com.griefguide.app.ui.components.EmptyStateView
import com.griefguide.app.ui.components.GriefGuideCard
import com.griefguide.app.ui.components.GriefGuideConfirmationDialog
import com.griefguide.app.ui.components.GriefGuidePrimaryButton
import com.griefguide.app.ui.components.GriefGuideTextField
import com.griefguide.app.ui.components.LoadingIndicator
import com.griefguide.app.ui.components.Spacing
import com.griefguide.app.utils.DateTimeUtils

@Composable
fun DatesScreen(
    viewModel: DatesViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showEditor by remember { mutableStateOf(false) }
    var editingDate by remember { mutableStateOf<ImportantDateEntity?>(null) }
    var dateToDelete by remember { mutableStateOf<ImportantDateEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusMessage()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        GriefGuidePrimaryButton(
            text = "Add Important Date",
            onClick = {
                editingDate = null
                showEditor = true
            },
            modifier = Modifier.fillMaxWidth()
        )

        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.dates.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Outlined.CalendarToday,
                    title = "No important dates yet",
                    message = "Add birthdays, anniversaries, or meaningful days you want to hold space for.",
                    actionLabel = "Add Important Date",
                    onAction = {
                        editingDate = null
                        showEditor = true
                    }
                )
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    items(uiState.dates, key = { it.entity.id }) { item ->
                        ImportantDateItemCard(
                            item = item,
                            onClick = {
                                editingDate = item.entity
                                showEditor = true
                            },
                            onDeleteClick = { dateToDelete = item.entity }
                        )
                    }
                }
            }
        }

        SnackbarHost(hostState = snackbarHostState)
    }

    if (showEditor) {
        ImportantDateEditorDialog(
            existing = editingDate,
            onDismiss = {
                showEditor = false
                editingDate = null
            },
            onSave = { title, description, dateMillis, eventType, repeatAnnually, reminderEnabled ->
                viewModel.saveDate(
                    existing = editingDate,
                    title = title,
                    description = description,
                    dateMillis = dateMillis,
                    eventType = eventType,
                    repeatAnnually = repeatAnnually,
                    reminderEnabled = reminderEnabled
                )
                showEditor = false
                editingDate = null
            }
        )
    }

    dateToDelete?.let { entity ->
        GriefGuideConfirmationDialog(
            title = "Remove Important Date",
            message = "Are you sure you want to remove \"${entity.title}\"?",
            confirmLabel = "Remove",
            onConfirm = {
                viewModel.deleteDate(entity)
                dateToDelete = null
            },
            onDismiss = { dateToDelete = null }
        )
    }
}

@Composable
private fun ImportantDateItemCard(
    item: ImportantDateUiItem,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val countdownText = when {
        item.daysRemaining == 0L -> "Today"
        item.daysRemaining == 1L -> "In 1 day"
        item.daysRemaining > 1L -> "In ${item.daysRemaining} days"
        else -> "Past"
    }

    GriefGuideCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.entity.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${item.formattedDate} • $countdownText",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (item.entity.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(Spacing.xs))
                    Text(
                        text = item.entity.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete important date",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImportantDateEditorDialog(
    existing: ImportantDateEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, ImportantDateType, Boolean, Boolean) -> Unit
) {
    var title by remember(existing?.id) { mutableStateOf(existing?.title ?: "") }
    var description by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var dateMillis by remember(existing?.id) {
        mutableStateOf(existing?.dateMillis ?: System.currentTimeMillis())
    }
    var eventType by remember(existing?.id) {
        mutableStateOf(existing?.eventType ?: ImportantDateType.ANNIVERSARY)
    }
    var repeatAnnually by remember(existing?.id) { mutableStateOf(existing?.repeatAnnually ?: true) }
    var reminderEnabled by remember(existing?.id) { mutableStateOf(existing?.reminderEnabled ?: false) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "Add Important Date" else "Edit Important Date",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                GriefGuideTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Event title",
                    singleLine = true
                )
                GriefGuideTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Optional note",
                    minLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    ImportantDateType.entries.forEach { type ->
                        val label = when (type) {
                            ImportantDateType.BIRTHDAY -> "Birthday"
                            ImportantDateType.ANNIVERSARY -> "Anniversary"
                            ImportantDateType.CUSTOM -> "Custom"
                        }
                        FilterChip(
                            selected = eventType == type,
                            onClick = { eventType = type },
                            label = { Text(label) }
                        )
                    }
                }
                TextButton(onClick = { showDatePicker = true }) {
                    Text(text = "Date: ${DateTimeUtils.formatDate(dateMillis)}")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Repeat annually", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = repeatAnnually, onCheckedChange = { repeatAnnually = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable reminder", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(title, description, dateMillis, eventType, repeatAnnually, reminderEnabled)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { dateMillis = it }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
