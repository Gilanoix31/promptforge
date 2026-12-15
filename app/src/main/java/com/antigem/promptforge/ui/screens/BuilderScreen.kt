package com.antigem.promptforge.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.logic.PromptEngine
import com.antigem.promptforge.model.AiTarget
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptMode
import com.antigem.promptforge.model.ROLE_SUGGESTIONS
import com.antigem.promptforge.model.Technique
import com.antigem.promptforge.model.defaultFormatFor
import com.antigem.promptforge.model.defaultLengthFor
import com.antigem.promptforge.model.defaultToneFor
import com.antigem.promptforge.model.formatLabelFor
import com.antigem.promptforge.model.formatOptionsFor
import com.antigem.promptforge.model.lengthLabelFor
import com.antigem.promptforge.model.lengthOptionsFor
import com.antigem.promptforge.model.toneLabelFor
import com.antigem.promptforge.model.toneOptionsFor
import com.antigem.promptforge.ui.components.Chip
import com.antigem.promptforge.ui.components.ChipFlow
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.components.IconAction
import com.antigem.promptforge.ui.components.MonoLabel
import com.antigem.promptforge.ui.components.OverlayBar
import com.antigem.promptforge.ui.components.PFButton
import com.antigem.promptforge.ui.components.PFTextField
import com.antigem.promptforge.ui.components.ScoreRing
import com.antigem.promptforge.ui.components.SectionHeading
import com.antigem.promptforge.ui.components.VoiceMicButton
import com.antigem.promptforge.ui.components.SegmentedRow
import com.antigem.promptforge.ui.theme.levelColors

@Composable
fun BuilderScreen(
    draft: PromptDraft,
    onDraftChange: ((PromptDraft) -> PromptDraft) -> Unit,
    onLevelChange: (PromptLevel) -> Unit,
    onModeChange: (PromptMode) -> Unit,
    onTargetChange: (AiTarget) -> Unit,
    onToggleTechnique: (Technique) -> Unit,
    onBack: () -> Unit,
    onReset: () -> Unit,
    onGenerate: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val score = remember(draft) {
        if (draft.goal.isBlank()) 0 else PromptEngine.generate(draft).score
    }
    val levelColors = draft.level.levelColors()
    val advanced = draft.level.atLeast(PromptLevel.ADVANCED)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        OverlayBar(
            title = "Prompt builder",
            subtitle = "${draft.target.label} · ${draft.mode.label} · ${draft.level.label}",
            onBack = onBack,
            actions = {
                IconAction(
                    icon = Icons.Outlined.Refresh,
                    contentDescription = "Clear the builder",
                    onClick = onReset,
                )
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
        ) {
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeading(index = "01", title = "The job")
                    Spacer(Modifier.height(12.dp))
                    PFTextField(
                        label = "What should the model do?",
                        value = draft.goal,
                        onValueChange = { value -> onDraftChange { it.copy(goal = value) } },
                        placeholder = draft.mode.placeholder,
                        minLines = 4,
                        maxLines = 8,
                        helper = "Name the outcome. \"A 120-word launch email that gets one demo booked\" beats \"write an email\".",
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        VoiceMicButton(
                            onResult = { spoken ->
                                onDraftChange { it.copy(goal = if (it.goal.isBlank()) spoken else it.goal.trimEnd() + " " + spoken) }
                            },
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    PFTextField(
                        label = "Context it cannot guess",
                        value = draft.context,
                        onValueChange = { value -> onDraftChange { it.copy(context = value) } },
                        placeholder = "Product, audience, constraints, what you already tried…",
                        minLines = 2,
                        maxLines = 6,
                    )
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                    SectionHeading(index = "02", title = "Depth", trailing = draft.level.number)
                    Spacer(Modifier.height(12.dp))
                    SegmentedRow(
                        options = PromptLevel.entries.map { it.label },
                        selected = draft.level.label,
                        onSelect = { label ->
                            PromptLevel.entries.firstOrNull { it.label == label }?.let(onLevelChange)
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        draft.level.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeading(index = "03", title = "Model and mode")
                    Spacer(Modifier.height(12.dp))
                    MonoLabel("Task type")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        PromptMode.entries.forEach { mode ->
                            Chip(
                                text = mode.label,
                                selected = draft.mode == mode,
                                onClick = { onModeChange(mode) },
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    MonoLabel("Target model")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        AiTarget.entries.filter { it.family == draft.mode.family }.forEach { target ->
                            Chip(
                                text = target.label,
                                selected = draft.target == target,
                                onClick = { onTargetChange(target) },
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        draft.target.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (draft.level.atLeast(PromptLevel.INTERMEDIATE)) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                        SectionHeading(index = "04", title = "Role and audience")
                        Spacer(Modifier.height(12.dp))
                        PFTextField(
                            label = "Who should the model be?",
                            value = draft.role,
                            onValueChange = { value -> onDraftChange { it.copy(role = value) } },
                            placeholder = "A senior editor at a design magazine",
                            singleLine = true,
                        )
                        Spacer(Modifier.height(10.dp))
                        ChipFlow {
                            ROLE_SUGGESTIONS.forEach { role ->
                                Chip(
                                    text = role,
                                    selected = draft.role == role,
                                    onClick = { onDraftChange { it.copy(role = role) } },
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        PFTextField(
                            label = "Who is it for?",
                            value = draft.audience,
                            onValueChange = { value -> onDraftChange { it.copy(audience = value) } },
                            placeholder = "A CTO who has 90 seconds to decide",
                            singleLine = true,
                        )
                    }
                }
            }

            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeading(index = if (advanced) "05" else "04", title = "Voice and shape")
                    Spacer(Modifier.height(12.dp))
                    MonoLabel(toneLabelFor(draft.mode))
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        toneOptionsFor(draft.mode).forEach { tone ->
                            Chip(
                                text = tone,
                                selected = draft.tone == tone,
                                onClick = { onDraftChange { it.copy(tone = tone) } },
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    MonoLabel(formatLabelFor(draft.mode))
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        formatOptionsFor(draft.mode).forEach { format ->
                            Chip(
                                text = format,
                                selected = draft.format == format,
                                onClick = { onDraftChange { it.copy(format = format) } },
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    MonoLabel(lengthLabelFor(draft.mode))
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        lengthOptionsFor(draft.mode).forEach { length ->
                            Chip(
                                text = length,
                                selected = draft.length == length,
                                onClick = { onDraftChange { it.copy(length = length) } },
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    MonoLabel("Language")
                    Spacer(Modifier.height(8.dp))
                    ChipFlow {
                        com.antigem.promptforge.model.LANGUAGE_OPTIONS.forEach { language ->
                            Chip(
                                text = language,
                                selected = draft.language == language,
                                onClick = { onDraftChange { it.copy(language = language) } },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MonoLabel(
                            "Defaults: ${defaultToneFor(draft.mode)} · ${defaultFormatFor(draft.mode)} · ${defaultLengthFor(draft.mode)}",
                            size = 8,
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            "Reset",
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    onDraftChange {
                                        it.copy(
                                            tone = defaultToneFor(it.mode),
                                            format = defaultFormatFor(it.mode),
                                            length = defaultLengthFor(it.mode),
                                            language = "English",
                                        )
                                    }
                                }
                                .padding(4.dp),
                        )
                    }
                }
            }

            if (advanced) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                        SectionHeading(index = "06", title = "Rules and examples")
                        Spacer(Modifier.height(12.dp))
                        PFTextField(
                            label = "Guardrails",
                            value = draft.constraints,
                            onValueChange = { value -> onDraftChange { it.copy(constraints = value) } },
                            placeholder = "No invented statistics. Under 200 words. Avoid the word 'seamless'.",
                            minLines = 2,
                            maxLines = 5,
                        )
                        Spacer(Modifier.height(14.dp))
                        PFTextField(
                            label = "One example of good work",
                            value = draft.examples,
                            onValueChange = { value -> onDraftChange { it.copy(examples = value) } },
                            placeholder = "Paste a paragraph, a schema or a before/after that shows the standard.",
                            minLines = 2,
                            maxLines = 6,
                        )
                    }
                }
            }

            if (draft.level == PromptLevel.COMPLEX) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeading(index = "07", title = "System architecture")
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { onDraftChange { it.copy(includeSystem = !it.includeSystem) } }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "System prompt",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    "Behaviour, workflow and quality bar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = draft.includeSystem,
                                onCheckedChange = { value -> onDraftChange { it.copy(includeSystem = value) } },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        PFTextField(
                            label = "Workflow",
                            value = draft.workflow,
                            onValueChange = { value -> onDraftChange { it.copy(workflow = value) } },
                            placeholder = "1. Restate the objective\n2. Identify assumptions\n3. Build the plan…",
                            minLines = 3,
                            maxLines = 8,
                            helper = "Leave empty to use the default plan-first workflow.",
                        )
                        Spacer(Modifier.height(14.dp))
                        PFTextField(
                            label = "Variables",
                            value = draft.variables,
                            onValueChange = { value -> onDraftChange { it.copy(variables = value) } },
                            placeholder = "{{product}} = what you sell\n{{audience}} = who buys it",
                            minLines = 2,
                            maxLines = 6,
                        )
                        Spacer(Modifier.height(14.dp))
                        PFTextField(
                            label = "Edge cases",
                            value = draft.edgeCases,
                            onValueChange = { value -> onDraftChange { it.copy(edgeCases = value) } },
                            placeholder = "Missing data. Conflicting requirements. A low budget.",
                            minLines = 2,
                            maxLines = 5,
                        )
                        Spacer(Modifier.height(14.dp))
                        PFTextField(
                            label = "Output contract",
                            value = draft.outputContract,
                            onValueChange = { value -> onDraftChange { it.copy(outputContract = value) } },
                            placeholder = "Return: summary, 3 recommendations, a table of risks, next actions.",
                            minLines = 2,
                            maxLines = 6,
                        )
                    }
                }
            }

            if (advanced) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                        SectionHeading(
                            index = if (draft.level == PromptLevel.COMPLEX) "08" else "07",
                            title = "Techniques",
                            trailing = if (draft.techniques.isEmpty()) null else "${draft.techniques.size}",
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Optional instructions that reliably change how a model works. Add one or two, not all of them.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        ChipFlow {
                            Technique.entries.forEach { technique ->
                                Chip(
                                    text = technique.label,
                                    selected = draft.techniques.contains(technique),
                                    onClick = { onToggleTechnique(technique) },
                                )
                            }
                        }
                        if (draft.techniques.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                draft.techniques.forEach { technique ->
                                    Row {
                                        Text(
                                            "＋",
                                            color = levelColors.accent,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                        )
                                        Spacer(Modifier.width(7.dp))
                                        Text(
                                            "${technique.label}: ${technique.detail}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Hairline(Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(14.dp))
                Text(
                    "Nothing leaves this device. The prompt is assembled locally from these fields.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        Hairline()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ScoreRing(score = score, size = 50.dp, stroke = 4.dp, showLabel = false)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                MonoLabel("Live quality")
                Text(
                    when {
                        draft.goal.isBlank() -> "Add the job to start"
                        score >= 70 -> "Ready to generate"
                        else -> "Add context or rules"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PFButton(
                text = "Preview",
                leading = "→",
                onClick = {
                    keyboard?.hide()
                    onGenerate()
                },
                enabled = draft.goal.isNotBlank(),
                fill = false,
            )
        }
    }
}
