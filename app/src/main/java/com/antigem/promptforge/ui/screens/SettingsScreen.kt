package com.antigem.promptforge.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.AiTarget
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.ThemeMode
import com.antigem.promptforge.ui.components.Chip
import com.antigem.promptforge.ui.components.ChipFlow
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.components.MonoLabel
import com.antigem.promptforge.ui.components.PFButton
import com.antigem.promptforge.ui.components.SectionHeading
import com.antigem.promptforge.ui.components.SegmentedRow
import com.antigem.promptforge.ui.theme.levelColors

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    defaultLevel: PromptLevel,
    defaultTarget: AiTarget,
    savedCount: Int,
    onThemeChange: (ThemeMode) -> Unit,
    onDefaultLevel: (PromptLevel) -> Unit,
    onDefaultTarget: (AiTarget) -> Unit,
    onClearLibrary: () -> Unit,
) {
    val context = LocalContext.current
    var confirmClear by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 32.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                MonoLabel("Preferences")
                Spacer(Modifier.height(10.dp))
                Text(
                    "Settings",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Defaults for new prompts, the theme you read in, and the data you keep here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Hairline(Modifier.padding(horizontal = 20.dp))
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                SectionHeading(index = "01", title = "Appearance")
                Spacer(Modifier.height(12.dp))
                SegmentedRow(
                    options = ThemeMode.entries.map { it.label },
                    selected = themeMode.label,
                    onSelect = { label ->
                        ThemeMode.entries.firstOrNull { it.label == label }?.let(onThemeChange)
                    },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    when (themeMode) {
                        ThemeMode.SYSTEM -> "Follows the phone's light or dark setting."
                        ThemeMode.LIGHT -> "Warm paper, cobalt accents."
                        ThemeMode.DARK -> "Ink ground, quiet contrast."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeading(index = "02", title = "Defaults")
                Spacer(Modifier.height(12.dp))
                MonoLabel("Depth for a new prompt")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PromptLevel.entries.forEach { level ->
                        Chip(
                            text = level.label,
                            selected = defaultLevel == level,
                            onClick = { onDefaultLevel(level) },
                            accent = level.levelColors().accent,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    defaultLevel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(18.dp))
                MonoLabel("Model for chat prompts")
                Spacer(Modifier.height(8.dp))
                ChipFlow {
                    AiTarget.entries
                        .filter { it.family == com.antigem.promptforge.model.AiFamily.CHAT }
                        .forEach { target ->
                            Chip(
                                text = target.label,
                                selected = defaultTarget == target,
                                onClick = { onDefaultTarget(target) },
                            )
                        }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Visual and code modes switch to the right family automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                SectionHeading(index = "03", title = "Your data")
                Spacer(Modifier.height(12.dp))
                SettingsRow(
                    glyph = "▣",
                    title = "Saved prompts",
                    body = if (savedCount == 0) "Nothing saved yet" else "$savedCount stored on this device",
                )
                Spacer(Modifier.height(8.dp))
                SettingsRow(
                    glyph = "✦",
                    title = "No network permission",
                    body = "The app cannot send anything anywhere",
                )
                Spacer(Modifier.height(8.dp))
                SettingsRow(
                    glyph = "⌫",
                    title = "Backups are off",
                    body = "Saved prompts are excluded from cloud backup",
                )
                if (savedCount > 0) {
                    Spacer(Modifier.height(14.dp))
                    PFButton(
                        text = "Clear library",
                        leading = "×",
                        onClick = { confirmClear = true },
                        accent = MaterialTheme.colorScheme.errorContainer,
                        onAccent = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionHeading(index = "04", title = "About")
                Spacer(Modifier.height(12.dp))
                SettingsRow(glyph = "i", title = "PromptForge", body = "Version 2.1.0 · build 3")
                Spacer(Modifier.height(8.dp))
                SettingsRow(glyph = "◇", title = "How it works", body = "Your words are assembled into a structured brief on this device. No model runs inside the app; you paste the result into the AI you already use.")
                Spacer(Modifier.height(8.dp))
                LinkRow(
                    glyph = "§",
                    title = "Privacy policy",
                    body = "Read the full policy on GitHub",
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/Gilanoix31/promptforge/blob/main/PRIVACY.md"),
                                ),
                            )
                        } catch (_: Exception) {
                            // No browser installed; nothing to open.
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                LinkRow(
                    glyph = "↗",
                    title = "Source code",
                    body = "github.com/Gilanoix31/promptforge",
                    onClick = {
                        try {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://github.com/Gilanoix31/promptforge"),
                                ),
                            )
                        } catch (_: Exception) {
                            // No browser installed.
                        }
                    },
                )
            }
        }

        item {
            Spacer(Modifier.height(26.dp))
            Hairline(Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("✦", color = MaterialTheme.colorScheme.tertiary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Kotlin · Compose · no analytics, no ads, no account.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear the library?") },
            text = { Text("All $savedCount saved prompts will be deleted from this device. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        onClearLibrary()
                    },
                ) { Text("Delete all") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Keep them") }
            },
        )
    }
}

@Composable
private fun SettingsRow(glyph: String, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(13.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LinkRow(glyph: String, title: String, body: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(glyph, color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("→", color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
    }
}
