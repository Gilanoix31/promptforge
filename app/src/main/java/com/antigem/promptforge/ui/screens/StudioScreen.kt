package com.antigem.promptforge.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.AiTarget
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptMode
import com.antigem.promptforge.model.PromptTemplate
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.model.formatSavedDate
import com.antigem.promptforge.ui.components.BackdropGrid
import com.antigem.promptforge.ui.components.BrandMark
import com.antigem.promptforge.ui.components.Chip
import com.antigem.promptforge.ui.components.ChipFlow
import com.antigem.promptforge.ui.components.DepthGrid
import com.antigem.promptforge.ui.components.GhostButton
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.components.IconAction
import com.antigem.promptforge.ui.components.ModelBadge
import com.antigem.promptforge.ui.components.MonoLabel
import com.antigem.promptforge.ui.components.PFButton
import com.antigem.promptforge.ui.components.ScoreRing
import com.antigem.promptforge.ui.components.SectionHeading
import com.antigem.promptforge.ui.components.TemplateRow
import com.antigem.promptforge.ui.components.VoiceMicButton
import com.antigem.promptforge.ui.theme.levelColors

@Composable
fun StudioScreen(
    savedPrompts: List<SavedPrompt>,
    templates: List<PromptTemplate>,
    totalTemplates: Int,
    composerGoal: String,
    composerMode: PromptMode,
    composerTarget: AiTarget,
    composerLevel: PromptLevel,
    onGoalChange: (String) -> Unit,
    onModeChange: (PromptMode) -> Unit,
    onTargetChange: (AiTarget) -> Unit,
    onLevelChange: (PromptLevel) -> Unit,
    onCompose: () -> Unit,
    onTemplateClick: (PromptTemplate) -> Unit,
    onSavedClick: (SavedPrompt) -> Unit,
    onSeeAllTemplates: () -> Unit,
    onSettings: () -> Unit,
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val keyboard = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandMark(size = 30.dp)
                Spacer(Modifier.weight(1f))
                MonoLabel("v2.1", color = MaterialTheme.colorScheme.onSurfaceVariant, size = 9)
                Spacer(Modifier.width(4.dp))
                IconAction(
                    icon = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    onClick = onSettings,
                )
            }
            Hairline()
        }

        item {
            AnimatedVisibility(
                visible = shown,
                enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 14 },
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        BackdropGrid(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 22.dp),
                        ) {
                            MonoLabel("Prompt studio · offline")
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "Say the job.",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                "Get the prompt.",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "One rough sentence becomes a structured brief for ChatGPT, Claude, Gemini, Midjourney or any model. Paste it in and get a better answer.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.fillMaxWidth(0.94f),
                            )
                        }
                    }
                }
            }
        }

        item {
            ComposerCard(
                goal = composerGoal,
                mode = composerMode,
                target = composerTarget,
                level = composerLevel,
                onGoalChange = onGoalChange,
                onModeChange = onModeChange,
                onTargetChange = onTargetChange,
                onCompose = {
                    keyboard?.hide()
                    onCompose()
                },
                onLevelChange = onLevelChange,
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Stat("${com.antigem.promptforge.model.AiTarget.entries.size}", "models")
                StatDivider()
                Stat("4", "depths")
                StatDivider()
                Stat("$totalTemplates", "starters")
                StatDivider()
                Stat("0", "network")
            }
        }

        item {
            SectionHeading(
                index = "01",
                title = "Choose the depth",
                modifier = Modifier.padding(horizontal = 20.dp),
                trailing = composerLevel.number,
            )
            Spacer(Modifier.height(12.dp))
            DepthGrid(
                selected = composerLevel,
                onSelect = onLevelChange,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = composerLevel.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Spacer(Modifier.height(30.dp))
            SectionHeading(
                index = "02",
                title = "Start from a template",
                modifier = Modifier.padding(horizontal = 20.dp),
                trailing = "$totalTemplates",
            )
            Spacer(Modifier.height(12.dp))
        }

        items(templates) { template ->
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

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAllTemplates)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MonoLabel("Browse all templates", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(6.dp))
                    Text("→", color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
            }
        }

        if (savedPrompts.isNotEmpty()) {
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeading(
                    index = "03",
                    title = "Pick up where you left off",
                    modifier = Modifier.padding(horizontal = 20.dp),
                    trailing = "${savedPrompts.size}",
                )
                Spacer(Modifier.height(12.dp))
            }
            items(savedPrompts.take(2)) { saved ->
                RecentRow(
                    saved = saved,
                    onClick = { onSavedClick(saved) },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
            }
        }

        item {
            Spacer(Modifier.height(28.dp))
            Hairline(Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("✦", color = MaterialTheme.colorScheme.tertiary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "No network permission. Your words stay on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ComposerCard(
    goal: String,
    mode: PromptMode,
    target: AiTarget,
    level: PromptLevel,
    onGoalChange: (String) -> Unit,
    onModeChange: (PromptMode) -> Unit,
    onTargetChange: (AiTarget) -> Unit,
    onCompose: () -> Unit,
    onLevelChange: (PromptLevel) -> Unit,
) {
    val levelColors = level.levelColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(levelColors.accent),
            )
            Spacer(Modifier.width(8.dp))
            MonoLabel("New prompt", color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.weight(1f))
            MonoLabel("${level.label} · ${mode.label}", color = levelColors.accent, size = 9)
        }
        Hairline()
        Column(Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = goal,
                onValueChange = onGoalChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge,
                placeholder = {
                    Text(
                        mode.placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                    cursorColor = MaterialTheme.colorScheme.primary,
                ),
            )

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.End) {
                VoiceMicButton(
                    onResult = { spoken ->
                        onGoalChange(
                            if (goal.isBlank()) spoken else goal.trimEnd() + " " + spoken,
                        )
                    },
                )
            }

            Spacer(Modifier.height(14.dp))
            MonoLabel("Task type")
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                PromptMode.entries.forEach { m ->
                    Chip(
                        text = m.label,
                        selected = m == mode,
                        onClick = { onModeChange(m) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                MonoLabel("Target model")
                Spacer(Modifier.weight(1f))
                MonoLabel(target.hint, size = 8)
            }
            Spacer(Modifier.height(8.dp))
            ChipFlow {
                AiTarget.entries.filter { it.family == mode.family }.forEach { t ->
                    Chip(
                        text = t.label,
                        selected = t == target,
                        onClick = { onTargetChange(t) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            PFButton(
                text = "Build my prompt",
                leading = "→",
                onClick = onCompose,
                enabled = goal.isNotBlank(),
            )
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "One field is enough. Add context and rules later.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            color = MaterialTheme.colorScheme.onBackground,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
        MonoLabel(label, size = 8)
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .padding(horizontal = 14.dp)
            .width(1.dp)
            .height(22.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

@Composable
private fun RecentRow(
    saved: SavedPrompt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val levelColors = saved.level.levelColors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScoreRing(score = saved.score, size = 44.dp, stroke = 3.dp, showLabel = false)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                saved.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            MonoLabel(
                "${saved.target.short} · ${saved.mode.label} · ${saved.level.label} · ${formatSavedDate(saved.createdAt)}",
                color = levelColors.accent,
                size = 8,
            )
        }
        Spacer(Modifier.width(8.dp))
        ModelBadge(saved.target)
    }
}
