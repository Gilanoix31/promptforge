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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.antigem.promptforge.model.GeneratedPrompt
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.ui.components.GhostButton
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.components.IconAction
import com.antigem.promptforge.ui.components.ModelBadge
import com.antigem.promptforge.ui.components.MonoLabel
import com.antigem.promptforge.ui.components.OverlayBar
import com.antigem.promptforge.ui.components.PFButton
import com.antigem.promptforge.ui.components.PFTextField
import com.antigem.promptforge.ui.components.ScoreBar
import com.antigem.promptforge.ui.components.ScoreRing
import com.antigem.promptforge.ui.components.SectionHeading

@Composable
fun PreviewScreen(
    generated: GeneratedPrompt,
    suggestedTitle: String,
    savedPrompt: SavedPrompt?,
    fromBuilder: Boolean,
    onBack: () -> Unit,
    onSave: (String) -> Unit,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onRefine: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf("Combined") }
    var title by rememberSaveable(savedPrompt?.id ?: "new") {
        mutableStateOf(savedPrompt?.title ?: suggestedTitle)
    }
    var confirmDelete by remember { mutableStateOf(false) }

    val tabs = buildList {
        add("Combined")
        if (generated.system.isNotBlank()) add("System")
        add("User")
    }
    val shownText = when (tab) {
        "System" -> generated.system
        "User" -> generated.user
        else -> generated.combined
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        OverlayBar(
            title = if (savedPrompt != null) savedPrompt.title else "Your prompt",
            subtitle = "${generated.target.label} · ${generated.level.label} · ${generated.wordCount} words",
            onBack = onBack,
            actions = {
                IconAction(
                    icon = Icons.Outlined.Share,
                    contentDescription = "Share prompt",
                    onClick = { onShare(generated.combined) },
                )
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ScoreRing(score = generated.score, size = 72.dp, stroke = 5.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        MonoLabel("Quality · ${generated.qualityLabel()}")
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when {
                                generated.score >= 88 -> "Specific, shaped and ready."
                                generated.score >= 70 -> "Strong. One more detail would sharpen it."
                                generated.score >= 52 -> "Usable. The tips below will lift it."
                                else -> "Thin. Add the missing pieces first."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ModelBadge(generated.target)
                            Spacer(Modifier.width(6.dp))
                            MonoLabel(
                                "${generated.mode.label} · ~${generated.tokenEstimate} tokens",
                                size = 8,
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            generated.target.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.weight(1f))
                        MonoLabel("${generated.charCount} chars", size = 8)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "COPY",
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                                .clickableNoRipple { onCopy(shownText) },
                        )
                    }
                    Hairline()
                    if (tabs.size > 1) {
                        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            tabs.forEach { name ->
                                val active = (if (tab == name) name else null) != null
                                Text(
                                    name,
                                    color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.6.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(
                                            if (active) MaterialTheme.colorScheme.surfaceVariant else androidx.compose.ui.graphics.Color.Transparent,
                                        )
                                        .clickableNoRipple { tab = name }
                                        .padding(horizontal = 9.dp, vertical = 5.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                    }
                    SelectionContainer {
                        Text(
                            text = shownText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                        )
                    }
                    Hairline()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${generated.wordCount} words · ~${generated.tokenEstimate} tokens · ${generated.level.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PFButton(
                        text = "Copy prompt",
                        onClick = { onCopy(shownText) },
                        modifier = Modifier.weight(1f),
                    )
                    Box(Modifier.weight(1f)) {
                        GhostButton(
                            text = "Share",
                            onClick = { onShare(generated.combined) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item {
                Spacer(Modifier.height(26.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeading(index = "01", title = "Score breakdown")
                    Spacer(Modifier.height(12.dp))
                    if (generated.dimensions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            generated.dimensions.forEach { dimension ->
                                Column {
                                    ScoreBar(dimension.name, dimension.score)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        dimension.hint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "This prompt is saved. Open the builder to create a new version and get a full breakdown.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (generated.tips.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(22.dp))
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeading(
                            index = "02",
                            title = "What to fix next",
                            trailing = "${generated.tips.size}",
                        )
                        Spacer(Modifier.height(10.dp))
                        generated.tips.forEachIndexed { index, tip ->
                            Row(
                                modifier = Modifier.padding(vertical = 7.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        "%02d".format(index + 1),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 8.sp,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    tip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(24.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeading(index = "03", title = if (savedPrompt != null) "Saved prompt" else "Keep it")
                    Spacer(Modifier.height(12.dp))
                    PFTextField(
                        label = "Name",
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        placeholder = "A name you will recognise later",
                    )
                    Spacer(Modifier.height(10.dp))
                    PFButton(
                        text = if (savedPrompt != null) "Update saved prompt" else "Save to library",
                        leading = if (savedPrompt != null) "✓" else "＋",
                        onClick = { onSave(title) },
                        enabled = title.isNotBlank(),
                    )
                    if (savedPrompt != null) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "In your library",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            IconAction(
                                icon = if (savedPrompt.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (savedPrompt.isFavorite) "Remove from favourites" else "Add to favourites",
                                onClick = onToggleFavorite,
                                tint = if (savedPrompt.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            IconAction(
                                icon = Icons.Outlined.Delete,
                                contentDescription = "Delete prompt",
                                onClick = { confirmDelete = true },
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                Column(Modifier.padding(horizontal = 20.dp)) {
                    if (fromBuilder) {
                        GhostButton(
                            text = "← Back to the builder",
                            onClick = onRefine,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Text(
                        "Generated on this device. No prompt is uploaded or analysed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this prompt?") },
            text = { Text("It will be removed from your library. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Keep") }
            },
        )
    }
}

private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.clickable(
            interactionSource = androidx.compose.foundation.interaction.MutableInteractionSource(),
            indication = null,
            onClick = onClick,
        ),
    )
