package com.antigem.promptforge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.GeneratedPrompt
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.model.defaultSavedTitle
import com.antigem.promptforge.ui.components.BorderedSurface
import com.antigem.promptforge.ui.components.CopyGlyph
import com.antigem.promptforge.ui.components.DeleteButton
import com.antigem.promptforge.ui.components.FavoriteButton
import com.antigem.promptforge.ui.components.GradientButton
import com.antigem.promptforge.ui.components.LevelBadge
import com.antigem.promptforge.ui.components.OverlayTopBar
import com.antigem.promptforge.ui.components.PromptMetaRow
import com.antigem.promptforge.ui.components.QualityRing
import com.antigem.promptforge.ui.components.SelectablePill
import com.antigem.promptforge.ui.theme.levelColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PreviewScreen(
    generated: GeneratedPrompt,
    draft: PromptDraft,
    savedPrompt: SavedPrompt?,
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasSystem = generated.system.isNotBlank()
    var view by remember(generated, savedPrompt?.id) { mutableStateOf("combined") }
    val selectedText = when (view) {
        "system" -> generated.system
        "user" -> generated.user
        else -> generated.combined
    }
    val screenTitle = savedPrompt?.title ?: draft.title.ifBlank { "Your prompt" }
    val levelColors = generated.level.levelColors()

    var showSaveDialog by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Save to library", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column {
                    Text(
                        text = "Give this prompt a name you will recognise later.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Prompt name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            cursorColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSaveDialog = false
                        onSave(titleInput)
                    }
                ) { Text("Save prompt", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete this prompt?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "“${savedPrompt?.title.orEmpty()}” will be removed from your library. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            PreviewBottomBar(
                saved = savedPrompt != null,
                onCopy = { onCopy(selectedText) },
                onSaveClick = {
                    titleInput = defaultSavedTitle(draft)
                    showSaveDialog = true
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OverlayTopBar(
                title = screenTitle,
                subtitle = if (savedPrompt != null) "Saved prompt" else "Generated just now",
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
                actions = {
                    IconButton(onClick = { onShare(selectedText) }) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share prompt",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (savedPrompt != null) {
                        FavoriteButton(
                            isFavorite = savedPrompt.isFavorite,
                            onClick = onToggleFavorite,
                        )
                        DeleteButton(onClick = { showDeleteDialog = true })
                    }
                },
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "quality") {
                    BorderedSurface {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                QualityRing(
                                    score = generated.score,
                                    level = generated.level,
                                    size = 92.dp,
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    LevelBadge(level = generated.level)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = generated.qualityLabel(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = if (savedPrompt != null) {
                                            "Quality snapshot from when this prompt was created."
                                        } else {
                                            "Based on how many key prompt ingredients you filled in."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            if (generated.tips.isNotEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = levelColors.container.copy(alpha = 0.7f),
                                ) {
                                    Column(modifier = Modifier.padding(13.dp)) {
                                        Text(
                                            text = "MAKE IT EVEN STRONGER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = levelColors.accent,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        generated.tips.forEachIndexed { index, tip ->
                                            Row(
                                                modifier = Modifier.padding(bottom = if (index == generated.tips.lastIndex) 0.dp else 8.dp),
                                                verticalAlignment = Alignment.Top,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 3.dp)
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(levelColors.accent.copy(alpha = 0.16f)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = (index + 1).toString(),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = levelColors.accent,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = tip,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = levelColors.onContainer,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "prompt") {
                    BorderedSurface {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "YOUR PROMPT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    PromptMetaRow(
                                        wordCount = selectedText.trim().split(Regex("\\s+")).count { it.isNotBlank() },
                                        tokenEstimate = (selectedText.length / 4).coerceAtLeast(1),
                                    )
                                }
                                Surface(
                                    onClick = { onCopy(selectedText) },
                                    shape = RoundedCornerShape(50),
                                    color = levelColors.accent,
                                    contentColor = Color.White,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CopyGlyph(
                                            modifier = Modifier.size(15.dp),
                                            color = Color.White,
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Copy",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            if (hasSystem) {
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    SelectablePill(
                                        text = "Combined",
                                        selected = view == "combined",
                                        accent = levelColors.accent,
                                        onClick = { view = "combined" },
                                    )
                                    SelectablePill(
                                        text = "System",
                                        selected = view == "system",
                                        accent = levelColors.accent,
                                        onClick = { view = "system" },
                                    )
                                    SelectablePill(
                                        text = "User",
                                        selected = view == "user",
                                        accent = levelColors.accent,
                                        onClick = { view = "user" },
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                SelectionContainer {
                                    Text(
                                        text = selectedText,
                                        modifier = Modifier.padding(16.dp),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp,
                                        lineHeight = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            if (hasSystem) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (view == "system") {
                                        "System prompt: reusable operating rules, workflow and quality bar."
                                    } else if (view == "user") {
                                        "User prompt: the specific brief you send with the system prompt."
                                    } else {
                                        "Tip: paste the system part into the system/instructions field and the user part into the chat."
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                val anatomy = if (savedPrompt == null) anatomyItems(draft, generated) else emptyList()
                if (anatomy.isNotEmpty()) {
                    item(key = "anatomy") {
                        Column {
                            Text(
                                text = "What's inside",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                anatomy.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(levelColors.accent)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun anatomyItems(draft: PromptDraft, generated: GeneratedPrompt): List<String> {
    val items = mutableListOf<String>()
    if (draft.role.isNotBlank()) items += "Role"
    if (draft.context.isNotBlank()) items += "Context"
    if (draft.audience.isNotBlank()) items += "Audience"
    items += "Tone"
    items += "Format"
    if (draft.constraints.isNotBlank()) items += "Guardrails"
    if (generated.level.atLeast(com.antigem.promptforge.model.PromptLevel.ADVANCED)) {
        if (draft.examples.isNotBlank()) items += "Examples"
        if (draft.reasoning.isNotBlank()) items += "Reasoning"
        if (draft.quality.isNotBlank()) items += "Quality bar"
    }
    if (generated.level == com.antigem.promptforge.model.PromptLevel.COMPLEX) {
        if (draft.variables.isNotBlank()) items += "Variables"
        if (draft.workflow.isNotBlank()) items += "Workflow"
        if (draft.edgeCases.isNotBlank()) items += "Edge cases"
        if (draft.outputContract.isNotBlank()) items += "Output contract"
        if (generated.system.isNotBlank()) items += "System prompt"
    }
    return items
}

@Composable
private fun PreviewBottomBar(
    saved: Boolean,
    onCopy: () -> Unit,
    onSaveClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (saved) {
                GradientButton(
                    text = "Copy prompt",
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    leading = {
                        CopyGlyph(modifier = Modifier.size(16.dp), color = Color.White)
                    },
                )
            } else {
                OutlinedButton(
                    onClick = onCopy,
                    modifier = Modifier
                        .weight(0.42f)
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    CopyGlyph(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Copy",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                GradientButton(
                    text = "Save to library",
                    onClick = onSaveClick,
                    modifier = Modifier
                        .weight(0.58f)
                        .height(54.dp),
                )
            }
        }
    }
}
