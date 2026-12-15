package com.antigem.promptforge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.PromptTemplate
import com.antigem.promptforge.ui.components.Chip
import com.antigem.promptforge.ui.components.EmptyState
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.components.MonoLabel
import com.antigem.promptforge.ui.components.PFButton
import com.antigem.promptforge.ui.components.TemplateRow

@Composable
fun TemplatesScreen(
    templates: List<PromptTemplate>,
    onTemplateClick: (PromptTemplate) -> Unit,
    onStartBlank: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    val categories = remember(templates) {
        listOf("All") + templates.map { it.category }.distinct().sorted()
    }
    val filtered = remember(query, category, templates) {
        templates.filter { template ->
            (category == "All" || template.category == category) &&
                (
                    query.isBlank() ||
                        template.title.contains(query, ignoreCase = true) ||
                        template.description.contains(query, ignoreCase = true) ||
                        template.tags.any { it.contains(query, ignoreCase = true) } ||
                        template.category.contains(query, ignoreCase = true)
                    )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                MonoLabel("Starters")
                Spacer(Modifier.height(10.dp))
                Text(
                    "Templates",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "${templates.size} prompts across writing, code, research, planning and visual work. Open one and make it yours.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search templates", style = MaterialTheme.typography.bodyMedium)
                    },
                    leadingIcon = {
                        Text("⌕", fontFamily = FontFamily.Monospace, fontSize = 16.sp)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories) { c ->
                    Chip(
                        text = c,
                        selected = c == category,
                        onClick = { category = c },
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                    .clickable(onClick = onStartBlank)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(34.dp)
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("+", color = MaterialTheme.colorScheme.onPrimaryContainer, fontFamily = FontFamily.Monospace, fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Start from a blank page",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            "Pick a model, a depth and write one line.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("→", color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonoLabel(if (category == "All") "All categories" else category)
                Spacer(Modifier.weight(1f))
                MonoLabel("${filtered.size} shown")
            }
            Spacer(Modifier.height(6.dp))
            Hairline(Modifier.padding(horizontal = 20.dp))
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    glyph = "⌕",
                    title = "Nothing matches",
                    body = "Try a shorter search, or clear the category filter.",
                    action = {
                        PFButton(
                            text = "Clear filters",
                            onClick = {
                                query = ""
                                category = "All"
                            },
                            fill = false,
                        )
                    },
                )
            }
        } else {
            items(filtered) { template ->
                TemplateRow(
                    title = template.title,
                    description = template.description,
                    mode = template.resolvedMode,
                    level = template.level,
                    target = template.target,
                    onClick = { onTemplateClick(template) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }
    }
}
