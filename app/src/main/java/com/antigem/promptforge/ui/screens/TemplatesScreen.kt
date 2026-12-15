package com.antigem.promptforge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptTemplate
import com.antigem.promptforge.ui.components.EmptyState
import com.antigem.promptforge.ui.components.SelectablePill
import com.antigem.promptforge.ui.components.ScreenTitle
import com.antigem.promptforge.ui.components.TemplateListCard
import com.antigem.promptforge.ui.theme.levelColors

@Composable
fun TemplatesScreen(
    templates: List<PromptTemplate>,
    onTemplateClick: (PromptTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedLevel by rememberSaveable { mutableStateOf<String>("all") }
    val selected = PromptLevel.entries.firstOrNull { it.name == selectedLevel }
    val filtered = remember(search, selectedLevel, templates) {
        templates.filter { template ->
            val matchesLevel = selected == null || template.level == selected
            val query = search.trim().lowercase()
            val matchesSearch = query.isBlank() ||
                template.title.lowercase().contains(query) ||
                template.description.lowercase().contains(query) ||
                template.category.lowercase().contains(query) ||
                template.tags.any { it.lowercase().contains(query) }
            matchesLevel && matchesSearch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "title") {
            ScreenTitle(
                title = "Template library",
                subtitle = "Proven starting points for the work you actually do.",
                modifier = Modifier.padding(top = 12.dp),
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        IconButton(
                            onClick = { filtered.randomOrNull()?.let(onTemplateClick) },
                            enabled = filtered.isNotEmpty(),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Open a random template",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )
        }

        item(key = "search") {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = {
                    Text(
                        text = "Search templates, categories or tags…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailingIcon = if (search.isNotBlank()) {
                    {
                        IconButton(onClick = { search = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }

        item(key = "filters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    SelectablePill(
                        text = "All",
                        selected = selected == null,
                        onClick = { selectedLevel = "all" },
                    )
                }
                items(PromptLevel.entries) { level ->
                    SelectablePill(
                        text = level.label,
                        selected = selected == level,
                        accent = level.levelColors().accent,
                        onClick = { selectedLevel = level.name },
                    )
                }
            }
        }

        item(key = "count") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${filtered.size} ${if (filtered.size == 1) "starter" else "starters"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.weight(1f))
                if (selected != null) {
                    Text(
                        text = selected.description,
                        style = MaterialTheme.typography.labelSmall,
                        color = selected.levelColors().accent,
                        maxLines = 1,
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    symbol = "⌕",
                    title = "No templates found",
                    body = "Try a shorter search or switch the depth filter.",
                    actionText = "Clear filters",
                    onAction = {
                        search = ""
                        selectedLevel = "all"
                    },
                )
            }
        } else {
            items(filtered, key = { it.id }) { template ->
                TemplateListCard(
                    template = template,
                    onClick = { onTemplateClick(template) },
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }
    }
}
