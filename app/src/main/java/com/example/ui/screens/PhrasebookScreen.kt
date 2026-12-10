package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DictionaryEntry
import com.example.data.local.TranslationHistoryEntity

private enum class PhrasebookTab {
    SAVED,
    HISTORY
}

@Composable
fun PhrasebookScreen(
    savedTranslations: List<TranslationHistoryEntity>,
    favoriteDictionaryEntries: List<DictionaryEntry>,
    historyItems: List<TranslationHistoryEntity>,
    onToggleHistorySaved: (TranslationHistoryEntity) -> Unit,
    onDeleteHistoryItem: (TranslationHistoryEntity) -> Unit,
    onClearUnsavedHistory: () -> Unit,
    onToggleDictionaryFavorite: (DictionaryEntry) -> Unit,
    onSpeakText: (String, Boolean) -> Unit,
    onOpenHistoryInTranslator: (TranslationHistoryEntity) -> Unit,
    onOpenEntryInTranslator: (DictionaryEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(PhrasebookTab.SAVED) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.phrasebook_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val savedCount = savedTranslations.size + favoriteDictionaryEntries.size
                            FilterChip(
                                selected = activeTab == PhrasebookTab.SAVED,
                                onClick = { activeTab = PhrasebookTab.SAVED },
                                label = { Text("Saved ($savedCount)") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("phrasebook_saved_tab")
                            )
                            FilterChip(
                                selected = activeTab == PhrasebookTab.HISTORY,
                                onClick = { activeTab = PhrasebookTab.HISTORY },
                                label = { Text("History (${historyItems.size})") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.testTag("phrasebook_history_tab")
                            )
                        }

                        if (activeTab == PhrasebookTab.HISTORY && historyItems.any { !it.isSaved }) {
                            TextButton(
                                onClick = onClearUnsavedHistory,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text("Clear")
                            }
                        }
                    }
                }
            }

            if (activeTab == PhrasebookTab.SAVED) {
                if (savedTranslations.isEmpty() && favoriteDictionaryEntries.isEmpty()) {
                    item {
                        EmptyPhrasebookCard(
                            title = stringResource(R.string.empty_saved_title),
                            subtitle = stringResource(R.string.empty_saved_subtitle)
                        )
                    }
                } else {
                    if (favoriteDictionaryEntries.isNotEmpty()) {
                        item {
                            Text(
                                text = "Dictionary Bookmarks",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(favoriteDictionaryEntries, key = { "dict_${it.id}" }) { entry ->
                            SavedDictionaryItemCard(
                                entry = entry,
                                onToggleFavorite = { onToggleDictionaryFavorite(entry) },
                                onSpeakShona = { onSpeakText(entry.shona, false) },
                                onOpen = { onOpenEntryInTranslator(entry) }
                            )
                        }
                    }

                    if (savedTranslations.isNotEmpty()) {
                        item {
                            Text(
                                text = "Saved Translations",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(savedTranslations, key = { "saved_${it.id}" }) { item ->
                            HistoryTranslationCard(
                                item = item,
                                onToggleSaved = { onToggleHistorySaved(item) },
                                onDelete = { onDeleteHistoryItem(item) },
                                onSpeak = {
                                    onSpeakText(
                                        item.translatedText,
                                        item.targetLanguage == "English"
                                    )
                                },
                                onOpen = { onOpenHistoryInTranslator(item) }
                            )
                        }
                    }
                }
            } else {
                if (historyItems.isEmpty()) {
                    item {
                        EmptyPhrasebookCard(
                            title = "No translation history yet",
                            subtitle = "Your recent Shona and English translations will appear here automatically."
                        )
                    }
                } else {
                    items(historyItems, key = { "hist_${it.id}" }) { item ->
                        HistoryTranslationCard(
                            item = item,
                            onToggleSaved = { onToggleHistorySaved(item) },
                            onDelete = { onDeleteHistoryItem(item) },
                            onSpeak = {
                                onSpeakText(
                                    item.translatedText,
                                    item.targetLanguage == "English"
                                )
                            },
                            onOpen = { onOpenHistoryInTranslator(item) }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun EmptyPhrasebookCard(
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Bookmarks,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SavedDictionaryItemCard(
    entry: DictionaryEntry,
    onToggleFavorite: () -> Unit,
    onSpeakShona: () -> Unit,
    onOpen: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.shona,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = entry.english,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (entry.pronunciation.isNotBlank()) {
                    Text(
                        text = "/${entry.pronunciation}/",
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row {
                IconButton(
                    onClick = onSpeakShona,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Pronounce ${entry.shona}"
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = "Remove bookmark",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryTranslationCard(
    item: TranslationHistoryEntity,
    onToggleSaved: () -> Unit,
    onDelete: () -> Unit,
    onSpeak: () -> Unit,
    onOpen: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${item.sourceLanguage} → ${item.targetLanguage} • ${item.translationSource}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Pronounce translation"
                        )
                    }
                    IconButton(
                        onClick = onToggleSaved,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (item.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save phrase",
                            tint = if (item.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete history item",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text(
                text = item.sourceText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.translatedText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
