package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.BotScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.PhrasebookScreen
import com.example.ui.screens.TranslateScreen
import kotlinx.coroutines.launch

const val ROUTE_TRANSLATE = "translate"
const val ROUTE_BOT = "bot"
const val ROUTE_DICTIONARY = "dictionary"
const val ROUTE_PHRASEBOOK = "phrasebook"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_ITEMS = listOf(
    NavDestinationItem(
        route = ROUTE_TRANSLATE,
        labelRes = R.string.nav_translate,
        selectedIcon = Icons.Filled.Translate,
        unselectedIcon = Icons.Outlined.Translate,
        testTag = "nav_translate"
    ),
    NavDestinationItem(
        route = ROUTE_BOT,
        labelRes = R.string.nav_bot,
        selectedIcon = Icons.Filled.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq,
        testTag = "nav_bot"
    ),
    NavDestinationItem(
        route = ROUTE_DICTIONARY,
        labelRes = R.string.nav_dictionary,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_dictionary"
    ),
    NavDestinationItem(
        route = ROUTE_PHRASEBOOK,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_phrasebook"
    )
)

@Composable
fun ShonaBridgeApp(
    viewModel: TranslatorViewModel = viewModel(),
    botViewModel: BotViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val direction by viewModel.direction.collectAsStateWithLifecycle()
    val translationMode by viewModel.translationMode.collectAsStateWithLifecycle()
    val useAiVoiceCapture by viewModel.useAiVoiceCapture.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val inputText by viewModel.inputText.collectAsStateWithLifecycle()
    val translationState by viewModel.translationState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()

    val dictionaryQuery by viewModel.dictionaryQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val dictionaryEntries by viewModel.dictionaryEntries.collectAsStateWithLifecycle()

    val favoriteEntries by viewModel.favoriteEntries.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val savedTranslations by viewModel.savedTranslations.collectAsStateWithLifecycle()

    val botMessages by botViewModel.messages.collectAsStateWithLifecycle()
    val botGenerating by botViewModel.isGenerating.collectAsStateWithLifecycle()
    val botStreamingText by botViewModel.streamingText.collectAsStateWithLifecycle()
    val botPendingAttachment by botViewModel.pendingAttachment.collectAsStateWithLifecycle()
    val botRecording by botViewModel.isRecordingAudio.collectAsStateWithLifecycle()
    val botRecordingRms by botViewModel.recordingRms.collectAsStateWithLifecycle()
    val botError by botViewModel.errorMessage.collectAsStateWithLifecycle()

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        NAV_ITEMS.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_TRANSLATE,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_TRANSLATE) {
                        TranslateScreen(
                            direction = direction,
                            translationMode = translationMode,
                            useAiVoiceCapture = useAiVoiceCapture,
                            isOnline = isOnline,
                            inputText = inputText,
                            translationState = translationState,
                            voiceState = voiceState,
                            onInputTextChanged = viewModel::onInputTextChanged,
                            onClearInput = viewModel::clearInput,
                            onSwapDirection = viewModel::swapDirection,
                            onModeChange = viewModel::setTranslationMode,
                            onToggleAiVoice = viewModel::toggleAiVoiceMode,
                            onTranslate = viewModel::translateNow,
                            onApplyQuickPhrase = viewModel::applyQuickPhrase,
                            onStartListening = viewModel::startSpeechToText,
                            onStopListening = viewModel::stopSpeechToText,
                            onDismissVoiceError = viewModel::dismissVoiceError,
                            onSpeakText = viewModel::speakText,
                            onToggleSaveCurrent = viewModel::toggleCurrentTranslationSaved,
                            onShowSnackbar = { msg ->
                                coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    composable(ROUTE_BOT) {
                        BotScreen(
                            messages = botMessages,
                            isGenerating = botGenerating,
                            streamingText = botStreamingText,
                            pendingAttachment = botPendingAttachment,
                            isRecordingAudio = botRecording,
                            recordingRms = botRecordingRms,
                            errorMessage = botError,
                            onAttachAudioUri = botViewModel::attachAudioFromUri,
                            onStartRecording = botViewModel::startRecordingClip,
                            onStopRecording = botViewModel::stopRecordingClipAndAttach,
                            onToggleAttachmentMode = botViewModel::toggleAttachmentMusicMode,
                            onClearAttachment = botViewModel::clearPendingAttachment,
                            onSendMessage = botViewModel::sendMessage,
                            onClearChat = botViewModel::clearConversation,
                            onDismissError = botViewModel::dismissError,
                            onSpeakText = botViewModel::speakText,
                            onShowSnackbar = { msg ->
                                coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }

                    composable(ROUTE_DICTIONARY) {
                        DictionaryScreen(
                            query = dictionaryQuery,
                            selectedCategory = selectedCategory,
                            categories = categories,
                            entries = dictionaryEntries,
                            onQueryChange = viewModel::onDictionaryQueryChange,
                            onCategorySelected = viewModel::onCategorySelected,
                            onToggleFavorite = viewModel::toggleDictionaryFavorite,
                            onSpeakShona = { shona -> viewModel.speakText(shona, isEnglish = false) },
                            onOpenInTranslator = { entry ->
                                viewModel.translateDictionaryEntry(entry)
                                navigateTo(ROUTE_TRANSLATE)
                            }
                        )
                    }

                    composable(ROUTE_PHRASEBOOK) {
                        PhrasebookScreen(
                            savedTranslations = savedTranslations,
                            favoriteDictionaryEntries = favoriteEntries,
                            historyItems = historyItems,
                            onToggleHistorySaved = viewModel::toggleHistorySaved,
                            onDeleteHistoryItem = viewModel::deleteHistoryItem,
                            onClearUnsavedHistory = viewModel::clearUnsavedHistory,
                            onToggleDictionaryFavorite = viewModel::toggleDictionaryFavorite,
                            onSpeakText = viewModel::speakText,
                            onOpenHistoryInTranslator = { item ->
                                viewModel.loadHistoryIntoTranslator(item)
                                navigateTo(ROUTE_TRANSLATE)
                            },
                            onOpenEntryInTranslator = { entry ->
                                viewModel.translateDictionaryEntry(entry)
                                navigateTo(ROUTE_TRANSLATE)
                            }
                        )
                    }
                }
            }
        }
    }
}
