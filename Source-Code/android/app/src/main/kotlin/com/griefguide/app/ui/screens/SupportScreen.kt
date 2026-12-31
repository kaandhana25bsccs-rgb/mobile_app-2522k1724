package com.griefguide.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.griefguide.app.data.model.SupportResource
import com.griefguide.app.data.model.SupportResourceType
import com.griefguide.app.ui.components.EmptyStateView
import com.griefguide.app.ui.components.GriefGuideCard
import com.griefguide.app.ui.components.GriefGuidePrimaryButton
import com.griefguide.app.ui.components.GriefGuideSecondaryButton
import com.griefguide.app.ui.components.GriefGuideTextField
import com.griefguide.app.ui.components.Spacing

@Composable
fun SupportScreen(
    viewModel: SupportViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val selected = uiState.selectedResource

    if (selected != null) {
        SupportResourceDetailView(
            resource = selected,
            onBack = { viewModel.closeDetails() },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        GriefGuideCard {
            Text(
                text = "Demonstration Directory: Entries below are sample placeholders for offline preview.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        GriefGuideTextField(
            value = uiState.nameQuery,
            onValueChange = viewModel::updateNameQuery,
            label = "Search counsellor or organization",
            singleLine = true
        )

        GriefGuideTextField(
            value = uiState.cityQuery,
            onValueChange = viewModel::updateCityQuery,
            label = "Filter by city",
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            SupportResourceType.entries.forEach { type ->
                FilterChip(
                    selected = uiState.selectedType == type,
                    onClick = { viewModel.selectType(type) },
                    label = { Text(type.label) }
                )
            }
            uiState.availableLanguages.forEach { language ->
                FilterChip(
                    selected = uiState.selectedLanguage == language,
                    onClick = { viewModel.selectLanguage(language) },
                    label = { Text(language) }
                )
            }
        }

        if (uiState.nameQuery.isNotBlank() ||
            uiState.cityQuery.isNotBlank() ||
            uiState.selectedLanguage != null ||
            uiState.selectedType != null
        ) {
            TextButton(onClick = viewModel::clearFilters) {
                Text("Clear Filters")
            }
        }

        if (uiState.resources.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.FavoriteBorder,
                title = "No matching resources",
                message = "Try clearing or adjusting your search filters.",
                actionLabel = "Clear Filters",
                onAction = viewModel::clearFilters
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.weight(1f)
            ) {
                items(uiState.resources, key = { it.id }) { resource ->
                    SupportResourceCard(
                        resource = resource,
                        onClick = { viewModel.openDetails(resource) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SupportResourceCard(
    resource: SupportResource,
    onClick: () -> Unit
) {
    GriefGuideCard(onClick = onClick) {
        Text(
            text = resource.resourceType.label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(Spacing.xs))
        Text(text = resource.name, style = MaterialTheme.typography.titleMedium)
        Text(
            text = "${resource.city}, ${resource.state} • ${resource.languages.joinToString(", ")}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SupportResourceDetailView(
    resource: SupportResource,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Text(
            text = resource.resourceType.label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text = resource.name, style = MaterialTheme.typography.headlineMedium)

        GriefGuideCard {
            Text(text = resource.description, style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                text = "Location: ${resource.address ?: "${resource.city}, ${resource.state}"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Languages: ${resource.languages.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            resource.phone?.let { phone ->
                Text(
                    text = "Phone: $phone",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            resource.website?.let { website ->
                Text(
                    text = "Website: $website",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        resource.phone?.takeIf { it.isNotBlank() }?.let { phone ->
            GriefGuidePrimaryButton(
                text = "Call",
                onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                    context.startActivity(dialIntent)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        resource.website?.takeIf { it.startsWith("http://") || it.startsWith("https://") }?.let { url ->
            GriefGuideSecondaryButton(
                text = "Open Website",
                onClick = {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(browserIntent)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        GriefGuideSecondaryButton(
            text = "Share Resource Info",
            onClick = {
                val shareText = buildString {
                    appendLine(resource.name)
                    appendLine("${resource.city}, ${resource.state}")
                    resource.phone?.let { appendLine("Phone: $it") }
                    resource.website?.let { appendLine("Website: $it") }
                }.trim()
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share support resource"))
            },
            modifier = Modifier.fillMaxWidth()
        )

        GriefGuideSecondaryButton(
            text = "Back to Directory",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
