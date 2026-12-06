package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PhraseCategory
import com.example.model.SitePhrase
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SelectableBlock

@Composable
fun PhrasebookScreen(
    allPhrases: List<SitePhrase>,
    searchQuery: String,
    selectedCategory: PhraseCategory?,
    onlyBookmarks: Boolean,
    onlyLetters: Boolean,
    bookmarkedIds: Set<String>,
    showPersianNotes: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (PhraseCategory?) -> Unit,
    onToggleOnlyBookmarks: () -> Unit,
    onToggleOnlyLetters: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredPhrases = remember(
        allPhrases,
        searchQuery,
        selectedCategory,
        onlyBookmarks,
        onlyLetters,
        bookmarkedIds
    ) {
        allPhrases.filter { phrase ->
            val matchesBookmark = !onlyBookmarks || bookmarkedIds.contains(phrase.id)
            val matchesLetter = !onlyLetters || phrase.isLetterFormula
            val matchesCategory = selectedCategory == null || phrase.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                phrase.term.contains(q, ignoreCase = true) ||
                phrase.exampleSentence.contains(q, ignoreCase = true) ||
                phrase.persianNote.contains(q, ignoreCase = true) ||
                phrase.diplomaticPhrasing.contains(q, ignoreCase = true) ||
                phrase.firmPhrasing.contains(q, ignoreCase = true)
            matchesBookmark && matchesLetter && matchesCategory && matchesQuery
        }
    }

    var expandedIds by remember { mutableStateOf(setOf(allPhrases.firstOrNull()?.id.orEmpty())) }

    Column(modifier = modifier.fillMaxSize()) {
        // Search Bar (outside SelectableBlock so it never competes with card selection)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search BOQ, NCR, curing, compaction, Persian...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("phrasebook_search_input")
        )

        // Category & Special Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null && !onlyBookmarks && !onlyLetters,
                    onClick = {
                        onSelectCategory(null)
                        if (onlyBookmarks) onToggleOnlyBookmarks()
                        if (onlyLetters) onToggleOnlyLetters()
                    },
                    label = { Text("All (${allPhrases.size})") },
                    modifier = Modifier.testTag("filter_all_phrases")
                )
            }
            item {
                FilterChip(
                    selected = onlyBookmarks,
                    onClick = onToggleOnlyBookmarks,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Saved (${bookmarkedIds.size})") },
                    modifier = Modifier.testTag("filter_bookmarks")
                )
            }
            item {
                FilterChip(
                    selected = onlyLetters,
                    onClick = onToggleOnlyLetters,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.MarkEmailRead,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text("Letter Formulas") },
                    modifier = Modifier.testTag("filter_letters")
                )
            }
            items(PhraseCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        onSelectCategory(if (selectedCategory == category) null else category)
                    },
                    label = { Text(category.shortLabel) },
                    modifier = Modifier.testTag("filter_cat_${category.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Showing ${filteredPhrases.size} offline entries — long-press any word to Copy / Share / Translate offline",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        if (filteredPhrases.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "No matching site terms found",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Clear your search filter or switch categories to browse the full offline phrasebook.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredPhrases, key = { it.id }) { phrase ->
                    val isExpanded = expandedIds.contains(phrase.id)
                    PhraseItemCard(
                        phrase = phrase,
                        isBookmarked = bookmarkedIds.contains(phrase.id),
                        isExpanded = isExpanded,
                        showPersianNotes = showPersianNotes,
                        onToggleExpand = {
                            expandedIds = if (isExpanded) expandedIds - phrase.id else expandedIds + phrase.id
                        },
                        onToggleBookmark = { onToggleBookmark(phrase.id) },
                        onSpeakText = onSpeakText,
                        onCopyText = onCopyText,
                        onShareText = onShareText,
                        onTranslateText = onTranslateText
                    )
                }
            }
        }
    }
}

@Composable
private fun PhraseItemCard(
    phrase: SitePhrase,
    isBookmarked: Boolean,
    isExpanded: Boolean,
    showPersianNotes: Boolean,
    onToggleExpand: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phrase_card_${phrase.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = phrase.category.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (phrase.isLetterFormula) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(5.dp)
                            ) {
                                Text(
                                    text = "LETTER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    SelectableBlock {
                        Column {
                            Text(
                                text = phrase.term,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = phrase.pronunciationGuide,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onSpeakText("${phrase.term}. ${phrase.exampleSentence}") },
                    modifier = Modifier.testTag("phrase_speak_${phrase.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_phrase),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("phrase_bookmark_${phrase.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("phrase_expand_${phrase.id}")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse card" else "Expand card",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            SelectableBlock {
                Text(
                    text = "\"${phrase.exampleSentence}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Dedicated non-intrusive expand bar when collapsed so body text stays 100% selectable
            if (!isExpanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleExpand)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Show Persian, Diplomatic & Firm phrasing",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (showPersianNotes) {
                        SelectableBlock {
                            PersianNoteCard(text = phrase.persianNote)
                        }
                    }

                    // Diplomatic vs Firm Comparison
                    PhrasingBox(
                        title = "DIPLOMATIC (COLLABORATIVE)",
                        text = phrase.diplomaticPhrasing,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        onSpeak = { onSpeakText(phrase.diplomaticPhrasing) },
                        onTranslate = { onTranslateText(phrase.diplomaticPhrasing) },
                        onCopy = { onCopyText(phrase.term, phrase.diplomaticPhrasing) },
                        onShare = { onShareText(phrase.term, phrase.diplomaticPhrasing) }
                    )

                    PhrasingBox(
                        title = "FIRM (CONTRACTUAL ENFORCEMENT)",
                        text = phrase.firmPhrasing,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onSpeak = { onSpeakText(phrase.firmPhrasing) },
                        onTranslate = { onTranslateText(phrase.firmPhrasing) },
                        onCopy = { onCopyText(phrase.term, phrase.firmPhrasing) },
                        onShare = { onShareText(phrase.term, phrase.firmPhrasing) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhrasingBox(
    title: String,
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    accentColor: androidx.compose.ui.graphics.Color,
    onSpeak: () -> Unit,
    onTranslate: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    modifier = Modifier.weight(1f)
                )
                Row {
                    IconButton(onClick = onSpeak, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_phrase),
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onTranslate, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "Translate to Persian",
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_text),
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_share_text),
                            tint = accentColor,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
            SelectableBlock {
                Text(
                    text = "\"$text\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
