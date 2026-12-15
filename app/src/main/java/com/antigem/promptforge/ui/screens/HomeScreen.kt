package com.antigem.promptforge.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptTemplate
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.model.Tab
import com.antigem.promptforge.model.formatSavedDate
import com.antigem.promptforge.ui.components.BrandMark
import com.antigem.promptforge.ui.components.BorderedSurface
import com.antigem.promptforge.ui.components.LevelBadge
import com.antigem.promptforge.ui.components.LevelCard
import com.antigem.promptforge.ui.components.SectionHeader
import com.antigem.promptforge.ui.components.Sparkle
import com.antigem.promptforge.ui.components.TemplateCard
import com.antigem.promptforge.ui.theme.LocalAppDark
import com.antigem.promptforge.ui.theme.levelColors

@Composable
fun HomeScreen(
    savedPrompts: List<SavedPrompt>,
    templates: List<PromptTemplate>,
    totalTemplates: Int,
    defaultLevel: PromptLevel,
    onLevelClick: (PromptLevel) -> Unit,
    onTemplateClick: (PromptTemplate) -> Unit,
    onSavedClick: (SavedPrompt) -> Unit,
    onSeeAllTemplates: () -> Unit,
    onSettings: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recent = savedPrompts.take(3)
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandMark(size = 40.dp)
                Spacer(Modifier.width(11.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PromptForge",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "AI PROMPT MAKER",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            HeroCard(
                templateCount = totalTemplates,
                defaultLevel = defaultLevel,
                onStart = onStart,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatCell(value = "4", label = "depth levels", modifier = Modifier.weight(1f))
                StatCell(value = totalTemplates.toString(), label = "starters", modifier = Modifier.weight(1f))
                StatCell(value = "Offline", label = "stays on device", modifier = Modifier.weight(1f))
            }
        }

        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(title = "Choose your depth")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Start simple or go deep. Switch levels anytime — your words stay put.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LevelCard(
                        level = PromptLevel.SIMPLE,
                        onClick = { onLevelClick(PromptLevel.SIMPLE) },
                        modifier = Modifier.weight(1f),
                    )
                    LevelCard(
                        level = PromptLevel.INTERMEDIATE,
                        onClick = { onLevelClick(PromptLevel.INTERMEDIATE) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LevelCard(
                        level = PromptLevel.ADVANCED,
                        onClick = { onLevelClick(PromptLevel.ADVANCED) },
                        modifier = Modifier.weight(1f),
                    )
                    LevelCard(
                        level = PromptLevel.COMPLEX,
                        onClick = { onLevelClick(PromptLevel.COMPLEX) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            Column {
                SectionHeader(
                    title = "Starter templates",
                    actionText = "See all",
                    onAction = onSeeAllTemplates,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(templates, key = { it.id }) { template ->
                        TemplateCard(
                            template = template,
                            onClick = { onTemplateClick(template) },
                        )
                    }
                }
            }
        }

        if (recent.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader(title = "Recent prompts")
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        recent.forEach { saved ->
                            RecentPromptRow(saved = saved, onClick = { onSavedClick(saved) })
                        }
                    }
                }
            }
        } else {
            item {
                TipCard(
                    symbol = "✦",
                    title = "Prompt tip",
                    body = "Specific beats clever. Name the audience, the outcome and what “great” looks like — the prompt does the rest.",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        item {
            TipCard(
                symbol = "→",
                title = "How it works",
                body = "Pick a depth, fill in the brief, then generate a structured prompt. Copy it into any AI chat or save it to your library.",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun HeroCard(
    templateCount: Int,
    defaultLevel: PromptLevel,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = LocalAppDark.current
    val gradient = if (dark) {
        listOf(Color(0xFF2B1B7A), Color(0xFF5B3FC4), Color(0xFFB23A62))
    } else {
        listOf(Color(0xFF4F3BD6), Color(0xFF7C4FE0), Color(0xFFE85D75))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(286.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(gradient)),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.width * 0.46f,
                center = Offset(size.width * 1.02f, -size.height * 0.05f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.86f, size.height * 0.95f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.width * 0.07f,
                center = Offset(size.width * 0.12f, size.height * 0.24f),
            )
        }
        Sparkle(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 30.dp, end = 34.dp)
                .size(54.dp),
            color = Color.White.copy(alpha = 0.9f),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.16f),
                contentColor = Color.White,
            ) {
                Text(
                    text = "AI PROMPT MAKER",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Better prompts.\nBetter answers.",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                lineHeight = 36.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Turn a rough idea into a structured prompt in four levels of depth.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.86f),
                modifier = Modifier.fillMaxWidth(0.86f),
            )
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onStart,
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    contentColor = Color(0xFF2B1A78),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Start crafting",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "$templateCount starters · ${defaultLevel.label} default",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.82f),
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun StatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RecentPromptRow(
    saved: SavedPrompt,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val colors = saved.level.levelColors()
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.container),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = saved.level.symbol,
                    color = colors.accent,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = saved.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LevelBadge(level = saved.level)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = formatSavedDate(saved.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = "Open prompt",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun TipCard(
    symbol: String,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    BorderedSurface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        borderColor = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(17.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = symbol,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.86f),
                )
            }
        }
    }
}
