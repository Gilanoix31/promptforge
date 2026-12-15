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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.model.formatSavedDate
import com.antigem.promptforge.ui.components.Chip
import com.antigem.promptforge.ui.components.EmptyState
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.components.GlyphAction
import com.antigem.promptforge.ui.components.IconAction
import com.antigem.promptforge.ui.components.ModelBadge
import com.antigem.promptforge.ui.components.MonoLabel
import com.antigem.promptforge.ui.components.PFButton
import com.antigem.promptforge.ui.components.ScoreRing
import com.antigem.promptforge.ui.theme.levelColors

@Composable
fun LibraryScreen(
    savedPrompts: List<SavedPrompt>,
    onOpen: (SavedPrompt) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onCreate: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("All") }
    var pendingDelete by remember { mutableStateOf<SavedPrompt?>(null) }

    val visible = remember(query, filter, savedPrompts) {
        savedPrompts
            .filter { filter != "Favourites" || it.isFavorite }
            .filter {
                query.isBlank() ||
                    it.title.contains(query, ignoreCase = true) ||
                    it.prompt.contains(query, ignoreCase = true)
            }
            .sortedByDescending { it.createdAt }
    }
    val average = remember(savedPrompts) {
        if (savedPrompts.isEmpty()) 0 else savedPrompts.map { it.score }.average().toInt()
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 28.dp),
    ) {
        item {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                MonoLabel("Kept on this device")
                Spacer(Modifier.height(10.dp))
                Text(
                    "Library",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (savedPrompts.isEmpty()) {
                        "Prompts you save land here, ready to copy or refine."
                    } else {
                        "${savedPrompts.size} saved · ${savedPrompts.count { it.isFavorite }} favourites · average score $average"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search your prompts", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Text("⌕", fontFamily = FontFamily.Monospace, fontSize = 16.sp) },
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
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Chip("All", filter == "All", { filter = "All" })
                    Chip("Favourites", filter == "Favourites", { filter = "Favourites" })
                }
                Spacer(Modifier.height(6.dp))
            }
            Hairline(Modifier.padding(horizontal = 20.dp))
        }

        if (savedPrompts.isEmpty()) {
            item {
                EmptyState(
                    glyph = "＋",
                    title = "No saved prompts yet",
                    body = "Build one, copy it into your model, then save it here for the next time.",
                    action = {
                        PFButton(text = "Build a prompt", leading = "→", onClick = onCreate, fill = false)
                    },
                )
            }
        } else if (visible.isEmpty()) {
            item {
                EmptyState(
                    glyph = "⌕",
                    title = "No match",
                    body = "Try a different word, or switch back to all prompts.",
                    action = {
                        PFButton(
                            text = "Clear filters",
                            onClick = {
                                query = ""
                                filter = "All"
                            },
                            fill = false,
                        )
                    },
                )
            }
        } else {
            items(visible) { saved ->
                SavedCard(
                    saved = saved,
                    onOpen = { onOpen(saved) },
                    onToggleFavorite = { onToggleFavorite(saved.id) },
                    onDuplicate = { onDuplicate(saved.id) },
                    onDelete = { pendingDelete = saved },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp),
                )
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("✦", color = MaterialTheme.colorScheme.tertiary, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Saved prompts never leave this app. Clearing them removes them for good.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this prompt?") },
            text = { Text("\"${target.title}\" will be removed from your library. This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        onDelete(target.id)
                    },
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Keep") }
            },
        )
    }
}

@Composable
private fun SavedCard(
    saved: SavedPrompt,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val levelColors = saved.level.levelColors()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(levelColors.accent),
                    )
                    Spacer(Modifier.width(7.dp))
                    MonoLabel(
                        "${saved.target.short} · ${saved.mode.label} · ${saved.level.label} · ${formatSavedDate(saved.createdAt)}",
                        color = levelColors.accent,
                        size = 8,
                    )
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    saved.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            ScoreRing(score = saved.score, size = 42.dp, stroke = 3.dp, showLabel = false)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            saved.prompt
                .replace("SYSTEM\n", "")
                .replace("\n\n---\n\nUSER\n", " ")
                .replace("\n", " ")
                .trim(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ModelBadge(saved.target)
            Spacer(Modifier.weight(1f))
            IconAction(
                icon = if (saved.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (saved.isFavorite) "Remove from favourites" else "Add to favourites",
                onClick = onToggleFavorite,
                tint = if (saved.isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            GlyphAction(
                glyph = "⧉",
                contentDescription = "Duplicate prompt",
                onClick = onDuplicate,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            IconAction(
                icon = Icons.Outlined.Delete,
                contentDescription = "Delete prompt",
                onClick = onDelete,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
