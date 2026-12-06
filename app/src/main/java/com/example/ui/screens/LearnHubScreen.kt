package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CourseSentenceItem
import com.example.model.CourseVocabItem
import com.example.model.PhraseCategory
import com.example.model.SitePhrase

/**
 * Unified "Learn" destination combining the 1-Year Offline Vocabulary Course,
 * Key Site Sentences + Flashcards, and the 7-Category Site Phrasebook in a single
 * clean segmented switcher so the bottom navigation bar stays spacious and uncluttered.
 */
@Composable
fun LearnHubScreen(
    subMode: Int,
    onSelectSubMode: (Int) -> Unit,
    // 1-Year Course Vocab & Sentences
    allVocab: List<CourseVocabItem>,
    allSentences: List<CourseSentenceItem>,
    masteredVocabIds: Set<String>,
    masteredSentenceIds: Set<String>,
    selectedMonth: Int?,
    selectedLesson: Int?,
    courseSearchQuery: String,
    hideMastered: Boolean,
    onSelectMonth: (Int?) -> Unit,
    onSelectLesson: (Int?) -> Unit,
    onCourseSearchChange: (String) -> Unit,
    onToggleHideMastered: () -> Unit,
    onToggleVocabMastered: (String) -> Unit,
    onToggleSentenceMastered: (String) -> Unit,
    // Site Phrasebook
    allPhrases: List<SitePhrase>,
    phraseSearchQuery: String,
    selectedPhraseCategory: PhraseCategory?,
    onlyBookmarks: Boolean,
    onlyLetters: Boolean,
    bookmarkedIds: Set<String>,
    showPersianNotes: Boolean,
    onPhraseSearchChange: (String) -> Unit,
    onSelectPhraseCategory: (PhraseCategory?) -> Unit,
    onToggleOnlyBookmarks: () -> Unit,
    onToggleOnlyLetters: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    // Shared actions
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMode = subMode.coerceIn(0, 2)

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                SegmentedButton(
                    selected = activeMode == 0,
                    onClick = { onSelectSubMode(0) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    modifier = Modifier.testTag("learn_mode_vocab_btn")
                ) {
                    Text(
                        text = "Vocab (${allVocab.size})",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
                SegmentedButton(
                    selected = activeMode == 1,
                    onClick = { onSelectSubMode(1) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    modifier = Modifier.testTag("learn_mode_sentences_btn")
                ) {
                    Text(
                        text = "Sentences",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
                SegmentedButton(
                    selected = activeMode == 2,
                    onClick = { onSelectSubMode(2) },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    modifier = Modifier.testTag("learn_mode_phrases_btn")
                ) {
                    Text(
                        text = "Phrases",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }

        if (activeMode == 2) {
            PhrasebookScreen(
                allPhrases = allPhrases,
                searchQuery = phraseSearchQuery,
                selectedCategory = selectedPhraseCategory,
                onlyBookmarks = onlyBookmarks,
                onlyLetters = onlyLetters,
                bookmarkedIds = bookmarkedIds,
                showPersianNotes = showPersianNotes,
                onSearchChange = onPhraseSearchChange,
                onSelectCategory = onSelectPhraseCategory,
                onToggleOnlyBookmarks = onToggleOnlyBookmarks,
                onToggleOnlyLetters = onToggleOnlyLetters,
                onToggleBookmark = onToggleBookmark,
                onSpeakText = onSpeakText,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onTranslateText = onTranslateText,
                modifier = Modifier.weight(1f)
            )
        } else {
            CourseVocabScreen(
                subMode = activeMode,
                onSelectSubMode = onSelectSubMode,
                allVocab = allVocab,
                allSentences = allSentences,
                masteredVocabIds = masteredVocabIds,
                masteredSentenceIds = masteredSentenceIds,
                selectedMonth = selectedMonth,
                selectedLesson = selectedLesson,
                searchQuery = courseSearchQuery,
                hideMastered = hideMastered,
                onSelectMonth = onSelectMonth,
                onSelectLesson = onSelectLesson,
                onSearchChange = onCourseSearchChange,
                onToggleHideMastered = onToggleHideMastered,
                onToggleVocabMastered = onToggleVocabMastered,
                onToggleSentenceMastered = onToggleSentenceMastered,
                onSpeakText = onSpeakText,
                onCopyText = onCopyText,
                onShareText = onShareText,
                showInternalModeSwitcher = false,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
