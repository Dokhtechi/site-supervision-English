package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.offline.CourseAssetLoader
import com.example.model.CourseSentenceItem
import com.example.model.CourseVocabItem
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectableBlock
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.SafetyAmberBright
import kotlinx.coroutines.launch

@Composable
fun CourseVocabScreen(
    subMode: Int,
    onSelectSubMode: (Int) -> Unit,
    allVocab: List<CourseVocabItem>,
    allSentences: List<CourseSentenceItem>,
    masteredVocabIds: Set<String>,
    masteredSentenceIds: Set<String>,
    selectedMonth: Int?,
    selectedLesson: Int?,
    searchQuery: String,
    hideMastered: Boolean,
    onSelectMonth: (Int?) -> Unit,
    onSelectLesson: (Int?) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleHideMastered: () -> Unit,
    onToggleVocabMastered: (String) -> Unit,
    onToggleSentenceMastered: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    showInternalModeSwitcher: Boolean = true,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val filteredVocab = remember(allVocab, selectedMonth, selectedLesson, searchQuery, hideMastered, masteredVocabIds) {
        val q = searchQuery.trim()
        allVocab.filter { item ->
            val matchMonth = selectedMonth == null || item.month == selectedMonth
            val matchLesson = selectedLesson == null || item.lesson == selectedLesson
            val matchMastery = !hideMastered || !masteredVocabIds.contains(item.id)
            val matchSearch = q.isBlank() ||
                item.term.contains(q, ignoreCase = true) ||
                item.persian.contains(q, ignoreCase = true) ||
                item.topic.contains(q, ignoreCase = true) ||
                item.example.contains(q, ignoreCase = true) ||
                item.collocations.any { it.contains(q, ignoreCase = true) }
            matchMonth && matchLesson && matchMastery && matchSearch
        }
    }

    val filteredSentences = remember(allSentences, selectedMonth, selectedLesson, searchQuery, hideMastered, masteredSentenceIds) {
        val q = searchQuery.trim()
        allSentences.filter { item ->
            val matchMonth = selectedMonth == null || item.month == selectedMonth
            val matchLesson = selectedLesson == null || item.lesson == selectedLesson
            val matchMastery = !hideMastered || !masteredSentenceIds.contains(item.id)
            val matchSearch = q.isBlank() ||
                item.english.contains(q, ignoreCase = true) ||
                item.persian.contains(q, ignoreCase = true) ||
                item.context.contains(q, ignoreCase = true) ||
                item.topic.contains(q, ignoreCase = true)
            matchMonth && matchLesson && matchMastery && matchSearch
        }
    }

    val lessonsInSelectedMonth = remember(selectedMonth) {
        if (selectedMonth == null) emptyList()
        else {
            val startLesson = (selectedMonth - 1) * 4 + 1
            (startLesson..startLesson + 3).toList()
        }
    }

    val activeItemCount = if (subMode == 0) filteredVocab.size else filteredSentences.size
    val totalOverall = if (subMode == 0) allVocab.size else allSentences.size
    val masteredOverall = if (subMode == 0) masteredVocabIds.size else masteredSentenceIds.size
    val progressFraction = if (totalOverall > 0) (masteredOverall.toFloat() / totalOverall).coerceIn(0f, 1f) else 0f

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 1. 1-Year Course Progress Hero Card
        item {
            Surface(
                color = BlueprintNavy,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "1-YEAR OFFLINE COURSE",
                                style = MaterialTheme.typography.labelSmall,
                                color = SafetyAmberBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "12 Months · 48 Lessons · 144 Sessions",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Surface(
                            color = SafetyAmberBright.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SafetyAmberBright.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    scope.launch {
                                        val lastIndex = listState.layoutInfo.totalItemsCount - 1
                                        if (lastIndex >= 0) {
                                            listState.animateScrollToItem(lastIndex)
                                        }
                                    }
                                }
                                .testTag("jump_to_flashcards_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    tint = SafetyAmberBright,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Flashcards",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SafetyAmberBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = null,
                                    tint = SafetyAmberBright,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = SafetyAmberBright,
                        trackColor = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (subMode == 0) {
                                "Mastered Vocab: $masteredOverall / $totalOverall"
                            } else {
                                "Memorized Sentences: $masteredOverall / $totalOverall"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "${(progressFraction * 100).toInt()}% Complete",
                            style = MaterialTheme.typography.labelMedium,
                            color = SafetyAmberBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Mode Switcher: Course Vocab vs Key Site Sentences
        if (showInternalModeSwitcher) {
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = subMode == 0,
                        onClick = { onSelectSubMode(0) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("course_mode_vocab_btn")
                    ) {
                        Text("Vocab (${allVocab.size})", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = subMode == 1,
                        onClick = { onSelectSubMode(1) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("course_mode_sentences_btn")
                    ) {
                        Text("Key Sentences (${allSentences.size})", maxLines = 1)
                    }
                }
            }
        }

        // 3. Search Field
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(
                        if (subMode == 0) "Search English, Persian, or collocations..."
                        else "Search site sentences, context, or Persian..."
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_search_input")
            )
        }

        // 4. Month 1..12 Sequential Filter Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedMonth == null,
                            onClick = { onSelectMonth(null) },
                            label = { Text("All 12 Months") },
                            modifier = Modifier.testTag("course_month_all")
                        )
                    }
                    items((1..12).toList()) { month ->
                        FilterChip(
                            selected = selectedMonth == month,
                            onClick = { onSelectMonth(month) },
                            label = { Text("Month $month") },
                            modifier = Modifier.testTag("course_month_$month")
                        )
                    }
                }

                // Active Month Title Banner (EN + FA)
                if (selectedMonth != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Month $selectedMonth · ${CourseAssetLoader.monthTitles[selectedMonth].orEmpty()}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ماه $selectedMonth: ${CourseAssetLoader.monthTitlesPersian[selectedMonth].orEmpty()}",
                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Lesson Filter Row + Hide Mastered toggle
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (lessonsInSelectedMonth.isNotEmpty()) {
                        item {
                            FilterChip(
                                selected = selectedLesson == null,
                                onClick = { onSelectLesson(null) },
                                label = { Text("All 4 Lessons") },
                                modifier = Modifier.testTag("course_lesson_all")
                            )
                        }
                        items(lessonsInSelectedMonth) { lessonNum ->
                            FilterChip(
                                selected = selectedLesson == lessonNum,
                                onClick = { onSelectLesson(lessonNum) },
                                label = { Text("Lesson $lessonNum") },
                                modifier = Modifier.testTag("course_lesson_$lessonNum")
                            )
                        }
                    }
                    item {
                        FilterChip(
                            selected = hideMastered,
                            onClick = onToggleHideMastered,
                            label = { Text(if (subMode == 0) "Unmastered Only" else "Not Memorized") },
                            modifier = Modifier.testTag("course_hide_mastered_chip")
                        )
                    }
                }
            }
        }

        // 5. Result Count Header
        item {
            Text(
                text = if (subMode == 0) {
                    "Showing $activeItemCount vocabulary terms in Lesson/Session order (Flashcards below)"
                } else {
                    "Showing $activeItemCount key site sentences in Lesson/Session order (Flashcards below)"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 6. Sequential Vocab or Key Sentences Cards
        if (subMode == 0) {
            items(filteredVocab, key = { it.id }) { item ->
                CourseVocabCard(
                    item = item,
                    isMastered = masteredVocabIds.contains(item.id),
                    onToggleMastered = { onToggleVocabMastered(item.id) },
                    onSpeakText = onSpeakText
                )
            }
        } else {
            items(filteredSentences, key = { it.id }) { item ->
                CourseSentenceCard(
                    item = item,
                    isMastered = masteredSentenceIds.contains(item.id),
                    onToggleMastered = { onToggleSentenceMastered(item.id) },
                    onSpeakText = onSpeakText,
                    onCopyText = onCopyText,
                    onShareText = onShareText
                )
            }
        }

        // 7. Interactive Flashcards Section directly underneath the list
        item(key = "course_flashcard_section") {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(
                title = if (subMode == 0) "Vocabulary Flashcards" else "Key Sentence Flashcards",
                subtitle = if (subMode == 0) {
                    "فلش‌کارت لغات همین بخش — روی کارت بزنید تا معنی فارسی و عبارات ترکیبی نمایش داده شود"
                } else {
                    "فلش‌کارت جملات کلیدی همین بخش — اول جمله انگلیسی را بگویید، سپس با تلفظ و صدا مقایسه کنید"
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (subMode == 0) {
                VocabFlashcardDeck(
                    items = filteredVocab,
                    masteredIds = masteredVocabIds,
                    onToggleMastered = onToggleVocabMastered,
                    onSpeakText = onSpeakText
                )
            } else {
                SentenceFlashcardDeck(
                    items = filteredSentences,
                    masteredIds = masteredSentenceIds,
                    onToggleMastered = onToggleSentenceMastered,
                    onSpeakText = onSpeakText
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CourseVocabCard(
    item: CourseVocabItem,
    isMastered: Boolean,
    onToggleMastered: () -> Unit,
    onSpeakText: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isMastered) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vocab_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sequential Lesson & Session Badge + Topic + Mastery Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Lesson ${item.lesson} · Session ${item.session}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = item.topic,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = { onSpeakText(item.term) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_phrase),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleMastered,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("vocab_master_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = stringResource(R.string.cd_mark_mastered),
                        tint = if (isMastered) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Term & Pronunciation (Selectable)
            SelectableBlock {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.term,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.pronunciation,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Persian Meaning (Selectable)
            SelectableBlock {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.persian,
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            // Collocations / Compound Phrases with Persian Meaning underneath each one
            if (item.collocations.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "عبارات ترکیبی (Collocations) به همراه معنی فارسی:",
                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                    item.collocations.forEachIndexed { idx, phrase ->
                        val persianMeaning = item.collocationPersian.getOrNull(idx).orEmpty()
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                SelectableBlock(modifier = Modifier.weight(1f)) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = phrase,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (persianMeaning.isNotBlank()) {
                                            Text(
                                                text = persianMeaning,
                                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onSpeakText(phrase) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_speak_phrase),
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // On-Site Example Sentence (Selectable)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectableBlock(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Example: ${item.example}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onSpeakText(item.example) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_phrase),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseSentenceCard(
    item: CourseSentenceItem,
    isMastered: Boolean,
    onToggleMastered: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isMastered) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sentence_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sequential Lesson & Session + Context Badge + Mastery Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Lesson ${item.lesson} · Session ${item.session}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.context,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onToggleMastered,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("sentence_master_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = stringResource(R.string.cd_mark_mastered),
                        tint = if (isMastered) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Full Practical Site English Sentence + Pronunciation + Persian Translation (Selectable)
            SelectableBlock {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = item.english,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.pronunciation,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = item.persian,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Audio (Listen), Copy & Share Controls (Slow 0.7x removed per user request)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { onSpeakText(item.english) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Listen", maxLines = 1)
                }
                IconButton(
                    onClick = { onCopyText("site sentence", "${item.english}\n${item.persian}") },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("sentence_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = {
                        onShareText(
                            "SiteEng Key Sentence (Lesson ${item.lesson})",
                            "${item.english}\n\n${item.persian}"
                        )
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("sentence_share_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_text),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
