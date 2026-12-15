package com.antigem.promptforge.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.antigem.promptforge.data.TemplateLibrary
import com.antigem.promptforge.model.Tab
import com.antigem.promptforge.model.defaultSavedTitle
import com.antigem.promptforge.model.sharePrompt
import com.antigem.promptforge.ui.components.Hairline
import com.antigem.promptforge.ui.screens.BuilderScreen
import com.antigem.promptforge.ui.screens.LibraryScreen
import com.antigem.promptforge.ui.screens.PreviewScreen
import com.antigem.promptforge.ui.screens.SettingsScreen
import com.antigem.promptforge.ui.screens.StudioScreen
import com.antigem.promptforge.ui.screens.TemplatesScreen
import com.antigem.promptforge.ui.theme.PromptForgeTheme

@Composable
fun PromptForgeApp(viewModel: PromptViewModel = viewModel()) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val message = viewModel.message

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    PromptForgeTheme(themeMode = viewModel.themeMode) {
        BackHandler(enabled = viewModel.overlay != null || viewModel.currentTab != Tab.STUDIO) {
            when {
                viewModel.overlay is Overlay.Preview -> viewModel.backFromPreview()
                viewModel.overlay is Overlay.Builder -> viewModel.backFromBuilder()
                viewModel.currentTab != Tab.STUDIO -> viewModel.selectTab(Tab.STUDIO)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            when (val overlay = viewModel.overlay) {
                null -> MainTabs(viewModel)
                Overlay.Builder -> BuilderScreen(
                    draft = viewModel.draft,
                    onDraftChange = viewModel::updateDraft,
                    onLevelChange = viewModel::setDraftLevel,
                    onModeChange = viewModel::setDraftMode,
                    onTargetChange = viewModel::setDraftTarget,
                    onToggleTechnique = viewModel::toggleTechnique,
                    onBack = viewModel::backFromBuilder,
                    onReset = { viewModel.resetDraft() },
                    onGenerate = viewModel::generate,
                )

                is Overlay.Preview -> {
                    val generated = viewModel.generated
                    if (generated != null) {
                        val saved = overlay.savedId?.let { id ->
                            viewModel.savedPrompts.firstOrNull { it.id == id }
                        }
                        PreviewScreen(
                            generated = generated,
                            suggestedTitle = saved?.title ?: defaultSavedTitle(viewModel.draft),
                            savedPrompt = saved,
                            fromBuilder = overlay.fromBuilder,
                            onBack = viewModel::backFromPreview,
                            onSave = { title -> viewModel.saveCurrent(title) },
                            onCopy = { text -> copyPrompt(context, text, viewModel) },
                            onShare = { text ->
                                sharePrompt(
                                    context,
                                    saved?.title ?: viewModel.draft.title.ifBlank { "PromptForge prompt" },
                                    text,
                                )
                            },
                            onToggleFavorite = { saved?.let { viewModel.toggleFavorite(it.id) } },
                            onDelete = { saved?.let { viewModel.deleteSaved(it.id) } },
                            onRefine = viewModel::refineFromPreview,
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 84.dp),
            )
        }
    }
}

@Composable
private fun MainTabs(viewModel: PromptViewModel) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AppBottomBar(
                selected = viewModel.currentTab,
                onSelect = viewModel::selectTab,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .statusBarsPadding()
                .imePadding(),
        ) {
            when (viewModel.currentTab) {
                Tab.STUDIO -> StudioScreen(
                    savedPrompts = viewModel.savedPrompts,
                    templates = TemplateLibrary.featured().take(3),
                    totalTemplates = TemplateLibrary.all.size,
                    composerGoal = viewModel.composerGoal,
                    composerMode = viewModel.composerMode,
                    composerTarget = viewModel.composerTarget,
                    composerLevel = viewModel.composerLevel,
                    onGoalChange = viewModel::updateComposerGoal,
                    onModeChange = viewModel::updateComposerMode,
                    onTargetChange = viewModel::updateComposerTarget,
                    onLevelChange = viewModel::updateComposerLevel,
                    onCompose = viewModel::compose,
                    onTemplateClick = viewModel::openTemplate,
                    onSavedClick = viewModel::openSaved,
                    onSeeAllTemplates = { viewModel.selectTab(Tab.TEMPLATES) },
                    onSettings = { viewModel.selectTab(Tab.SETTINGS) },
                )

                Tab.TEMPLATES -> TemplatesScreen(
                    templates = TemplateLibrary.all,
                    onTemplateClick = viewModel::openTemplate,
                    onStartBlank = { viewModel.startNew() },
                )

                Tab.LIBRARY -> LibraryScreen(
                    savedPrompts = viewModel.savedPrompts,
                    onOpen = viewModel::openSaved,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onDuplicate = viewModel::duplicateSaved,
                    onDelete = viewModel::deleteSaved,
                    onCreate = { viewModel.startNew() },
                )

                Tab.SETTINGS -> SettingsScreen(
                    themeMode = viewModel.themeMode,
                    defaultLevel = viewModel.defaultLevel,
                    defaultTarget = viewModel.defaultTarget,
                    savedCount = viewModel.savedPrompts.size,
                    onThemeChange = viewModel::setTheme,
                    onDefaultLevel = viewModel::chooseDefaultLevel,
                    onDefaultTarget = viewModel::chooseDefaultTarget,
                    onClearLibrary = viewModel::clearLibrary,
                )
            }
        }
    }
}

@Composable
private fun AppBottomBar(
    selected: Tab,
    onSelect: (Tab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Hairline()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Tab.entries.forEach { tab ->
                val active = selected == tab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .height(2.dp)
                            .fillMaxWidth(if (active) 0.28f else 0f)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Spacer(Modifier.height(7.dp))
                    Icon(
                        imageVector = bottomIcon(tab),
                        contentDescription = tab.label,
                        tint = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.height(21.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        color = if (active) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp,
                        letterSpacing = 0.4.sp,
                    )
                }
            }
        }
    }
}

private fun bottomIcon(tab: Tab): ImageVector = when (tab) {
    Tab.STUDIO -> Icons.Outlined.Create
    Tab.TEMPLATES -> Icons.AutoMirrored.Outlined.List
    Tab.LIBRARY -> Icons.Outlined.FavoriteBorder
    Tab.SETTINGS -> Icons.Outlined.Settings
}

private fun copyPrompt(context: Context, text: String, viewModel: PromptViewModel) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("PromptForge prompt", text))
    viewModel.notify("Prompt copied")
}
