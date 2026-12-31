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
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.griefguide.app.data.local.JournalEntryEntity
import com.griefguide.app.data.local.JournalEntryType
import com.griefguide.app.ui.components.EmptyStateView
import com.griefguide.app.ui.components.GriefGuideCard
import com.griefguide.app.ui.components.GriefGuideConfirmationDialog
import com.griefguide.app.ui.components.GriefGuidePrimaryButton
import com.griefguide.app.ui.components.GriefGuideSecondaryButton
import com.griefguide.app.ui.components.GriefGuideTextField
import com.griefguide.app.ui.components.LoadingIndicator
import com.griefguide.app.ui.components.Spacing
import com.griefguide.app.utils.DateTimeUtils

@Composable
fun JournalScreen(
    viewModel: JournalViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var composerType by remember { mutableStateOf<JournalEntryType?>(null) }
    var entryToDelete by remember { mutableStateOf<JournalEntryEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            GriefGuidePrimaryButton(
                text = "Add Memory",
                onClick = { composerType = JournalEntryType.MEMORY },
                modifier = Modifier.weight(1f)
            )
            GriefGuideSecondaryButton(
                text = "Add Letter",
                onClick = { composerType = JournalEntryType.UNSENT_LETTER },
                modifier = Modifier.weight(1f)
            )
        }

        val selectedIndex = if (uiState.selectedType == JournalEntryType.MEMORY) 0 else 1
        TabRow(selectedTabIndex = selectedIndex) {
            Tab(
                selected = selectedIndex == 0,
                onClick = { viewModel.selectTab(JournalEntryType.MEMORY) },
                text = { Text("Memories (${uiState.memories.size})") }
            )
            Tab(
                selected = selectedIndex == 1,
                onClick = { viewModel.selectTab(JournalEntryType.UNSENT_LETTER) },
                text = { Text("Unsent Letters (${uiState.letters.size})") }
            )
        }

        when {
            uiState.isLoading -> LoadingIndicator()
            uiState.visibleEntries.isEmpty() -> {
                val isMemory = uiState.selectedType == JournalEntryType.MEMORY
                EmptyStateView(
                    icon = if (isMemory) Icons.Outlined.Book else Icons.Outlined.MailOutline,
                    title = if (isMemory) "No memories saved yet" else "No unsent letters yet",
                    message = if (isMemory) {
                        "Whenever you feel ready, you can record a cherished moment or story here."
                    } else {
                        "Write whatever is on your heart—these letters stay privately on your device."
                    },
                    actionLabel = if (isMemory) "Write a Memory" else "Write a Letter",
                    onAction = { composerType = uiState.selectedType }
                )
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.visibleEntries, key = { it.id }) { entry ->
                        JournalEntryCard(
                            entry = entry,
                            onDeleteClick = { entryToDelete = entry }
                        )
                    }
                }
            }
        }
    }

    composerType?.let { type ->
        JournalComposerDialog(
            type = type,
            onDismiss = { composerType = null },
            onSave = { title, content ->
                viewModel.saveEntry(title = title, content = content, type = type)
                viewModel.selectTab(type)
                composerType = null
            }
        )
    }

    entryToDelete?.let { entry ->
        GriefGuideConfirmationDialog(
            title = "Delete Entry",
            message = "Are you sure you want to remove \"${entry.title}\"?",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteEntry(entry)
                entryToDelete = null
            },
            onDismiss = { entryToDelete = null }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntryEntity,
    onDeleteClick: () -> Unit
) {
    GriefGuideCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = DateTimeUtils.formatDate(entry.createdAt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (entry.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = entry.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun JournalComposerDialog(
    type: JournalEntryType,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val heading = if (type == JournalEntryType.MEMORY) "New Memory" else "New Unsent Letter"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = heading, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                GriefGuideTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = "Title",
                    singleLine = true
                )
                GriefGuideTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = if (type == JournalEntryType.MEMORY) "Share your memory..." else "Write your letter...",
                    minLines = 4
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, content) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
