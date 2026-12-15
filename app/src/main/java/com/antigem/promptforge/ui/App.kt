package com.antigem.promptforge.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.antigem.promptforge.data.TemplateLibrary
import com.antigem.promptforge.model.PromptTemplate
import com.antigem.promptforge.model.SavedPrompt
import com.antigem.promptforge.model.Tab
import com.antigem.promptforge.model.sharePrompt
import com.antigem.promptforge.ui.screens.BuilderScreen
import com.antigem.promptforge.ui.screens.HomeScreen
import com.antigem.promptforge.ui.screens.LibraryScreen
import com.antigem.promptforge.ui.screens.PreviewScreen
import com.antigem.promptforge.ui.screens.SettingsScreen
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
        BackHandler(enabled = viewModel.overlay != null || viewModel.currentTab != Tab.HOME) {
            when {
                viewModel.overlay is Overlay.Preview -> viewModel.backFromPreview()
                viewModel.overlay is Overlay.Builder -> viewModel.backFromBuilder()
                viewModel.currentTab != Tab.HOME -> viewModel.selectTab(Tab.HOME)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(Modifier),
        ) {
            when (val overlay = viewModel.overlay) {
                null -> {
                    MainTabs(viewModel = viewModel)
                }

                Overlay.Builder -> {
                    BuilderScreen(
                        draft = viewModel.draft,
                        onDraftChange = viewModel::updateDraft,
                        onBack = viewModel::backFromBuilder,
                        onReset = { viewModel.resetDraft() },
                        onGenerate = viewModel::generate,
                    )
                }

                is Overlay.Preview -> {
                    val generated = viewModel.generated
                    if (generated != null) {
                        val saved = overlay.savedId?.let { id ->
                            viewModel.savedPrompts.firstOrNull { it.id == id }
                        }
                        PreviewScreen(
                            generated = generated,
                            draft = viewModel.draft,
                            savedPrompt = saved,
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
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = 92.dp),
            )
        }
    }
}

@Composable
private fun MainTabs(
    viewModel: PromptViewModel,
) {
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
        Box(modifier = Modifier.padding(innerPadding)) {
            when (viewModel.currentTab) {
                Tab.HOME -> HomeScreen(
                    savedPrompts = viewModel.savedPrompts,
                    templates = TemplateLibrary.featured(),
                    totalTemplates = TemplateLibrary.all.size,
                    defaultLevel = viewModel.defaultLevel,
                    onLevelClick = { level -> viewModel.startNew(level) },
                    onTemplateClick = { template -> viewModel.openTemplate(template) },
                    onSavedClick = { saved -> viewModel.openSaved(saved) },
                    onSeeAllTemplates = { viewModel.selectTab(Tab.TEMPLATES) },
                    onSettings = { viewModel.selectTab(Tab.SETTINGS) },
                    onStart = { viewModel.startNew() },
                )

                Tab.TEMPLATES -> TemplatesScreen(
                    templates = TemplateLibrary.all,
                    onTemplateClick = { template -> viewModel.openTemplate(template) },
                )

                Tab.LIBRARY -> LibraryScreen(
                    savedPrompts = viewModel.savedPrompts,
                    onOpen = { saved -> viewModel.openSaved(saved) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onDelete = viewModel::deleteSaved,
                    onCreate = { viewModel.startNew() },
                )

                Tab.SETTINGS -> SettingsScreen(
                    themeMode = viewModel.themeMode,
                    defaultLevel = viewModel.defaultLevel,
                    savedCount = viewModel.savedPrompts.size,
                    onThemeChange = viewModel::setTheme,
                    onDefaultLevelChange = viewModel::chooseDefaultLevel,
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
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        tonalElevation = 0.dp,
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            Tab.entries.forEach { tab ->
                val icon = bottomIcon(tab)
                NavigationBarItem(
                    selected = selected == tab,
                    onClick = { onSelect(tab) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

private fun bottomIcon(tab: Tab): ImageVector = when (tab) {
    Tab.HOME -> Icons.Outlined.Home
    Tab.TEMPLATES -> Icons.AutoMirrored.Outlined.List
    Tab.LIBRARY -> Icons.Outlined.FavoriteBorder
    Tab.SETTINGS -> Icons.Outlined.Settings
}

private fun copyPrompt(context: Context, text: String, viewModel: PromptViewModel) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("PromptForge prompt", text))
    viewModel.notify("Prompt copied to clipboard")
}
