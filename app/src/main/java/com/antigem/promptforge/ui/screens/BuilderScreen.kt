package com.antigem.promptforge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.FORMAT_OPTIONS
import com.antigem.promptforge.model.LANGUAGE_OPTIONS
import com.antigem.promptforge.model.LENGTH_OPTIONS
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.TONE_OPTIONS
import com.antigem.promptforge.ui.components.AccentBar
import com.antigem.promptforge.ui.components.BorderedSurface
import com.antigem.promptforge.ui.components.GradientButton
import com.antigem.promptforge.ui.components.OverlayTopBar
import com.antigem.promptforge.ui.components.SelectablePill
import com.antigem.promptforge.ui.theme.levelColors

private val REASONING_OPTIONS = listOf(
    "Think step by step, then give the final answer",
    "Plan first, then write the answer",
    "Consider multiple perspectives before recommending",
    "Draft, critique your draft, then revise",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuilderScreen(
    draft: PromptDraft,
    onDraftChange: ((PromptDraft) -> PromptDraft) -> Unit,
    onBack: () -> Unit,
    onReset: () -> Unit,
    onGenerate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }
    val level = draft.level
    val levelColors = level.levelColors()

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            shape = RoundedCornerShape(26.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Clear this prompt?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "Your current brief will be removed and the builder will reset to ${level.label} defaults.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onReset()
                    }
                ) { Text("Clear builder", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Keep editing") }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            BuilderBottomBar(
                enabled = draft.goal.isNotBlank(),
                level = level,
                onGenerate = onGenerate,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OverlayTopBar(
                title = "Prompt builder",
                subtitle = "${level.label} depth · ${level.controls} controls",
                onBack = onBack,
                modifier = Modifier.statusBarsPadding(),
                actions = {
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reset builder",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "depth") {
                    BorderedSurface {
                        Column(modifier = Modifier.padding(15.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "DEPTH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                    text = "Tap to switch · your text is kept",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                PromptLevel.entries.forEach { item ->
                                    SelectablePill(
                                        text = item.label,
                                        selected = item == level,
                                        accent = item.levelColors().accent,
                                        onClick = { onDraftChange { it.copy(level = item) } },
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.Top) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = levelColors.container,
                                    contentColor = levelColors.accent,
                                ) {
                                    Text(
                                        text = level.symbol,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = level.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                item(key = "brief") {
                    FormCard(
                        title = "The brief",
                        subtitle = "What should the AI actually do?",
                        accent = levelColors.accent,
                    ) {
                        PromptTextField(
                            value = draft.title,
                            onValueChange = { value -> onDraftChange { it.copy(title = value) } },
                            label = "Prompt name",
                            placeholder = "e.g. Launch email for Pulse app",
                            helper = "Optional — used as the title when you save.",
                            singleLine = true,
                        )
                        Spacer(Modifier.height(12.dp))
                        PromptTextField(
                            value = draft.goal,
                            onValueChange = { value -> onDraftChange { it.copy(goal = value) } },
                            label = "What do you want the AI to do?",
                            placeholder = when (level) {
                                PromptLevel.SIMPLE -> "e.g. Write a warm reply to a client who wants to reschedule Friday's demo."
                                PromptLevel.INTERMEDIATE -> "e.g. Write a launch email for our habit-tracking app that gets existing users to try the streaks feature."
                                PromptLevel.ADVANCED -> "e.g. Create a content brief that ranks for “android habit tracker” and convinces busy professionals to try our app."
                                PromptLevel.COMPLEX -> "e.g. Turn our habit-tracker idea into a build-ready v1 app specification the team can estimate and start building."
                            },
                            helper = "Name one clear outcome. The more specific the result, the better the output.",
                            required = true,
                            minLines = 4,
                            maxLines = 9,
                        )

                        if (level.atLeast(PromptLevel.INTERMEDIATE)) {
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.role,
                                onValueChange = { value -> onDraftChange { it.copy(role = value) } },
                                label = "Expert role",
                                placeholder = "e.g. a senior product marketer who writes crisp launch copy",
                                helper = "Who should the AI be? A specific point of view sharpens the answer.",
                                singleLine = true,
                            )
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.context,
                                onValueChange = { value -> onDraftChange { it.copy(context = value) } },
                                label = "Context",
                                placeholder = "Background the AI cannot guess: your product, audience, prior attempts, source material…",
                                helper = "Paste source notes or describe the situation. Facts here beat assumptions later.",
                                minLines = 3,
                                maxLines = 8,
                            )
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.audience,
                                onValueChange = { value -> onDraftChange { it.copy(audience = value) } },
                                label = "Audience",
                                placeholder = "e.g. busy professionals aged 25–40 who already use our app",
                                helper = "Who will read or use the final output?",
                                singleLine = true,
                            )
                        }
                    }
                }

                item(key = "style") {
                    FormCard(
                        title = "Voice & shape",
                        subtitle = "How should the answer sound and look?",
                        accent = levelColors.accent,
                    ) {
                        FieldLabel("Tone")
                        Spacer(Modifier.height(8.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(TONE_OPTIONS) { tone ->
                                SelectablePill(
                                    text = tone,
                                    selected = draft.tone == tone,
                                    accent = levelColors.accent,
                                    onClick = { onDraftChange { it.copy(tone = tone) } },
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        FieldLabel("Output format")
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FORMAT_OPTIONS.forEach { format ->
                                SelectablePill(
                                    text = format,
                                    selected = draft.format == format,
                                    accent = levelColors.accent,
                                    onClick = { onDraftChange { it.copy(format = format) } },
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        FieldLabel("Length")
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LENGTH_OPTIONS.forEach { length ->
                                SelectablePill(
                                    text = length,
                                    selected = draft.length == length,
                                    accent = levelColors.accent,
                                    onClick = { onDraftChange { it.copy(length = length) } },
                                )
                            }
                        }
                        if (level.atLeast(PromptLevel.ADVANCED)) {
                            Spacer(Modifier.height(14.dp))
                            FieldLabel("Language")
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(LANGUAGE_OPTIONS) { language ->
                                    SelectablePill(
                                        text = language,
                                        selected = draft.language == language,
                                        accent = levelColors.accent,
                                        onClick = { onDraftChange { it.copy(language = language) } },
                                    )
                                }
                            }
                        }
                    }
                }

                if (level.atLeast(PromptLevel.INTERMEDIATE)) {
                    item(key = "guardrails") {
                        FormCard(
                            title = "Guardrails",
                            subtitle = "What must be true — and what should be avoided?",
                            accent = levelColors.accent,
                        ) {
                            PromptTextField(
                                value = draft.constraints,
                                onValueChange = { value -> onDraftChange { it.copy(constraints = value) } },
                                label = "Constraints & things to avoid",
                                placeholder = "e.g. Keep it under 150 words. No hype words. Do not invent facts or prices.",
                                helper = "One rule per line works well. Clear boundaries prevent generic output.",
                                minLines = 3,
                                maxLines = 7,
                            )
                            if (level.atLeast(PromptLevel.ADVANCED)) {
                                Spacer(Modifier.height(12.dp))
                                PromptTextField(
                                    value = draft.examples,
                                    onValueChange = { value -> onDraftChange { it.copy(examples = value) } },
                                    label = "Examples or references",
                                    placeholder = "Paste a sample of the style you want, a before/after rewrite, or a reference structure.",
                                    helper = "Optional, but one strong example often teaches more than a paragraph of instructions.",
                                    minLines = 3,
                                    maxLines = 7,
                                )
                            }
                        }
                    }
                }

                if (level.atLeast(PromptLevel.ADVANCED)) {
                    item(key = "reasoning") {
                        FormCard(
                            title = "Reasoning & quality",
                            subtitle = "Guide how the AI thinks, then how it checks itself.",
                            accent = levelColors.accent,
                        ) {
                            FieldLabel("Reasoning approach")
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(REASONING_OPTIONS) { option ->
                                    SelectablePill(
                                        text = option,
                                        selected = draft.reasoning == option,
                                        accent = levelColors.accent,
                                        onClick = { onDraftChange { it.copy(reasoning = option) } },
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            PromptTextField(
                                value = draft.reasoning,
                                onValueChange = { value -> onDraftChange { it.copy(reasoning = value) } },
                                label = "Reasoning instructions",
                                placeholder = "How should the AI approach the problem before answering?",
                                minLines = 2,
                                maxLines = 4,
                            )
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.quality,
                                onValueChange = { value -> onDraftChange { it.copy(quality = value) } },
                                label = "Quality bar",
                                placeholder = "e.g. Specific, accurate, no filler. Every recommendation has a rationale and a concrete next step.",
                                helper = "What does an excellent answer look like? The AI checks its draft against this.",
                                minLines = 2,
                                maxLines = 5,
                            )
                        }
                    }
                }

                if (level == PromptLevel.COMPLEX) {
                    item(key = "system") {
                        FormCard(
                            title = "System architecture",
                            subtitle = "Turn the prompt into a reusable system with a clear contract.",
                            accent = levelColors.accent,
                        ) {
                            PromptTextField(
                                value = draft.variables,
                                onValueChange = { value -> onDraftChange { it.copy(variables = value) } },
                                label = "Inputs & variables",
                                placeholder = "e.g.\n{{product}} = name of the product\n{{audience}} = who it is for\n{{deadline}} = launch date",
                                helper = "Inputs you will swap between runs. Double-brace placeholders like {{topic}} are a common convention.",
                                minLines = 3,
                                maxLines = 7,
                            )
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.workflow,
                                onValueChange = { value -> onDraftChange { it.copy(workflow = value) } },
                                label = "Workflow steps",
                                placeholder = "1. Restate the objective…\n2. Plan the approach…\n3. Produce the deliverable…\n4. Check against the quality bar…",
                                helper = "Leave blank to use the built-in planning workflow.",
                                minLines = 3,
                                maxLines = 9,
                            )
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.edgeCases,
                                onValueChange = { value -> onDraftChange { it.copy(edgeCases = value) } },
                                label = "Edge cases to handle",
                                placeholder = "e.g. Missing data, conflicting requirements, budget cut by 40%, tight deadline…",
                                helper = "One scenario per line. Great complex prompts plan for what could go wrong.",
                                minLines = 3,
                                maxLines = 7,
                            )
                            Spacer(Modifier.height(12.dp))
                            PromptTextField(
                                value = draft.outputContract,
                                onValueChange = { value -> onDraftChange { it.copy(outputContract = value) } },
                                label = "Output contract",
                                placeholder = "e.g. Return Markdown with: Executive summary, Workstream plan table, Timeline, Risks and next 7 days.",
                                helper = "Name the sections, tables or fields the final answer must include.",
                                minLines = 3,
                                maxLines = 8,
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Split system + user prompt",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Separates reusable operating rules from the task brief.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Switch(
                                        checked = draft.includeSystem,
                                        onCheckedChange = { checked ->
                                            onDraftChange { it.copy(includeSystem = checked) }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "assurance") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Nothing leaves your phone. Prompts are generated on-device.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BuilderBottomBar(
    enabled: Boolean,
    level: PromptLevel,
    onGenerate: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        shadowElevation = 14.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            if (!enabled) {
                Text(
                    text = "Add a goal above to generate your prompt.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 7.dp),
                )
            }
            GradientButton(
                text = if (enabled) "Generate ${level.label.lowercase()} prompt" else "Generate prompt",
                onClick = onGenerate,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                leading = {
                    Text(
                        text = level.symbol,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                    )
                },
            )
        }
    }
}

@Composable
private fun FormCard(
    title: String,
    subtitle: String,
    accent: Color,
    content: @Composable () -> Unit,
) {
    BorderedSurface {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccentBar(color = accent)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun PromptTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    helper: String? = null,
    required: Boolean = false,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(if (required) "$label *" else label) },
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
            )
        },
        supportingText = if (helper != null) {
            {
                Text(
                    text = helper,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else null,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines,
        maxLines = if (singleLine) 1 else maxLines,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(
            capitalization = if (singleLine) KeyboardCapitalization.Sentences else KeyboardCapitalization.Sentences,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary,
        ),
    )
}
