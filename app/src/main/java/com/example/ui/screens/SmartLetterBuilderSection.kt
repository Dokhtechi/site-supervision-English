package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedDocumentEntity
import com.example.data.offline.SupervisionLabAssetLoader
import com.example.model.LetterToneLevel
import com.example.model.RedPenPhrase
import com.example.model.SitePhrase
import com.example.model.SmartLetterTemplate
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SelectableBlock
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SmartLetterBuilderCatalog(
    templates: List<SmartLetterTemplate>,
    showPersianNotes: Boolean,
    onSaveLetter: (String, String, String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTemplate by remember { mutableStateOf<SmartLetterTemplate?>(null) }

    if (activeTemplate != null) {
        BackHandler { activeTemplate = null }
        ActiveSmartLetterBuilder(
            template = activeTemplate!!,
            showPersianNotes = showPersianNotes,
            onBack = { activeTemplate = null },
            onSaveLetter = onSaveLetter,
            onCopyText = onCopyText,
            onShareText = onShareText,
            onSpeakText = onSpeakText,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "SMART SITE CORRESPONDENCE BUILDER · 100% OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Assemble formal letters using 5 modular blocks (Opening → Clause → Observation → Action → Closing) and calibrate firmness from Standard Reminder to Final Warning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        items(templates, key = { it.id }) { tpl ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { activeTemplate = tpl }
                    .testTag("smart_letter_card_${tpl.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = tpl.badge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = tpl.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tpl.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "3 Tone Levels · 5 Modular Blocks · Saveable",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveSmartLetterBuilder(
    template: SmartLetterTemplate,
    showPersianNotes: Boolean,
    onBack: () -> Unit,
    onSaveLetter: (String, String, String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTone by remember(template.id) { mutableStateOf(LetterToneLevel.FIRM_CONTRACTUAL) }
    var openingIdx by remember(template.id) { mutableIntStateOf(0) }
    var contractualIdx by remember(template.id) { mutableIntStateOf(0) }
    var observationIdx by remember(template.id) { mutableIntStateOf(0) }
    var actionIdx by remember(template.id) { mutableIntStateOf(0) }
    var closingIdx by remember(template.id) { mutableIntStateOf(0) }

    val fieldValues = remember(template.id) {
        mutableStateMapOf<String, String>().apply {
            template.fields.forEach { put(it.key, it.defaultValue) }
        }
    }

    val generatedDraft = SupervisionLabAssetLoader.renderSmartLetter(
        template = template,
        fieldValues = fieldValues.toMap(),
        tone = selectedTone,
        openingIdx = openingIdx,
        contractualIdx = contractualIdx,
        observationIdx = observationIdx,
        actionIdx = actionIdx,
        closingIdx = closingIdx
    )

    var editableLetterText by remember(template.id) { mutableStateOf(generatedDraft) }
    var userEditedManually by remember(template.id) { mutableStateOf(false) }

    LaunchedEffect(generatedDraft) {
        if (!userEditedManually) {
            editableLetterText = generatedDraft
        }
    }

    val toneVariant = template.toneVariants[selectedTone]

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("smart_letter_back")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "${template.code} · Tone Calibrator & Modular Blocks",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Tone & Firmness Calibrator
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "TONE & FIRMNESS CALIBRATOR (تنظیم قاطعیت لحن نامه)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            LetterToneLevel.entries.forEachIndexed { index, level ->
                                SegmentedButton(
                                    selected = selectedTone == level,
                                    onClick = {
                                        selectedTone = level
                                        userEditedManually = false
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = LetterToneLevel.entries.size
                                    ),
                                    modifier = Modifier.testTag("tone_level_${level.name.lowercase()}")
                                ) {
                                    Text(level.shortLabel, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        if (toneVariant != null) {
                            SelectableBlock {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Active Phrasing: \"${toneVariant.openingVerbPhrase}...\" / \"${toneVariant.actionDirectivePhrase}...\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (showPersianNotes) {
                                        Text(
                                            text = "${selectedTone.labelFa}: ${toneVariant.persianLegalWeightNote}",
                                            style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = selectedTone.legalWeightSummaryFa,
                                            style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Modular Sentence Blocks Selector
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MODULAR SENTENCE BLOCKS (Tap to swap clause options)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        ModularBlockCycleRow(
                            label = "1. Opening",
                            currentIndex = openingIdx,
                            total = template.openingBlocks.size,
                            onCycle = {
                                openingIdx = (openingIdx + 1) % template.openingBlocks.size
                                userEditedManually = false
                            }
                        )
                        ModularBlockCycleRow(
                            label = "2. Contractual Reference",
                            currentIndex = contractualIdx,
                            total = template.contractualRefBlocks.size,
                            onCycle = {
                                contractualIdx = (contractualIdx + 1) % template.contractualRefBlocks.size
                                userEditedManually = false
                            }
                        )
                        ModularBlockCycleRow(
                            label = "3. Factual Observation",
                            currentIndex = observationIdx,
                            total = template.observationBlocks.size,
                            onCycle = {
                                observationIdx = (observationIdx + 1) % template.observationBlocks.size
                                userEditedManually = false
                            }
                        )
                        ModularBlockCycleRow(
                            label = "4. Action & Deadline",
                            currentIndex = actionIdx,
                            total = template.actionDeadlineBlocks.size,
                            onCycle = {
                                actionIdx = (actionIdx + 1) % template.actionDeadlineBlocks.size
                                userEditedManually = false
                            }
                        )
                        ModularBlockCycleRow(
                            label = "5. Contractual Closing",
                            currentIndex = closingIdx,
                            total = template.closingBlocks.size,
                            onCycle = {
                                closingIdx = (closingIdx + 1) % template.closingBlocks.size
                                userEditedManually = false
                            }
                        )
                    }
                }
            }

            // 3. Fillable Site Fields
            item {
                Text(
                    text = "PROJECT & SITE DETAILS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(template.fields, key = { it.key }) { field ->
                OutlinedTextField(
                    value = fieldValues[field.key].orEmpty(),
                    onValueChange = {
                        fieldValues[field.key] = it
                        userEditedManually = false
                    },
                    label = { Text(field.label) },
                    minLines = if (field.multiline) 3 else 1,
                    singleLine = !field.multiline,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 4. Editable Live Preview + Save / Copy / Share / Listen
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LIVE EDITABLE LETTER (Customize freely)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (userEditedManually) {
                        TextButton(
                            onClick = {
                                userEditedManually = false
                                editableLetterText = generatedDraft
                            }
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sync Template")
                        }
                    }
                }

                OutlinedTextField(
                    value = editableLetterText,
                    onValueChange = {
                        editableLetterText = it
                        userEditedManually = true
                    },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                    minLines = 12,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_letter_editor")
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = { onSpeakText(editableLetterText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Listen", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onCopyText(template.title, editableLetterText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onShareText(template.title, editableLetterText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", maxLines = 1)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val ref = fieldValues["doc_ref"].orEmpty().ifBlank { template.code }
                        onSaveLetter(
                            "${template.badge} ($ref · ${selectedTone.shortLabel})",
                            template.badge,
                            editableLetterText
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("smart_letter_save_btn")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save to My Site Cheat-Sheet (Offline)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ModularBlockCycleRow(
    label: String,
    currentIndex: Int,
    total: Int,
    onCycle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
        OutlinedButton(
            onClick = onCycle,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            modifier = Modifier.height(32.dp)
        ) {
            Text(
                text = "Variant ${currentIndex + 1} / $total  ↻",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

/**
 * Unified "My Site Cheat-Sheet": combines Saved Custom Letters/Notes AND Bookmarked Phrases/Red-Pen Comments
 * stored locally offline in Room for instant on-site access.
 */
@Composable
fun SiteCheatSheetSection(
    savedDocuments: List<SavedDocumentEntity>,
    bookmarkedFieldQuickItems: List<FieldQuickItem> = emptyList(),
    bookmarkedSitePhrases: List<SitePhrase>,
    bookmarkedRedPenPhrases: List<RedPenPhrase>,
    showPersianNotes: Boolean,
    onNewNote: () -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit,
    onDeleteDocument: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var sheetMode by remember { mutableIntStateOf(0) } // 0 = Saved Letters & Notes, 1 = Bookmarked Phrases
    val dateFmt = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }
    val totalBookmarks = bookmarkedFieldQuickItems.size + bookmarkedSitePhrases.size + bookmarkedRedPenPhrases.size

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = sheetMode == 0,
                onClick = { sheetMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("cheatsheet_letters_tab")
            ) {
                Text("My Letters (${savedDocuments.size})", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
            SegmentedButton(
                selected = sheetMode == 1,
                onClick = { sheetMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("cheatsheet_bookmarks_tab")
            ) {
                Text("Saved Phrases ($totalBookmarks)", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }

        if (sheetMode == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    OutlinedButton(
                        onClick = onNewNote,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_custom_note_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Quick Site Cheat-Sheet Note")
                    }
                }

                if (savedDocuments.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text("No Saved Letters Yet", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Build a tone-calibrated letter in Letter Builder or save an IPC audit remark to access it offline here on site.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(savedDocuments, key = { it.id }) { doc ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${doc.docType} · ${dateFmt.format(Date(doc.updatedAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = doc.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row {
                                        IconButton(onClick = { onSpeakText(doc.content) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = stringResource(R.string.cd_speak_phrase), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onCopyText(doc.title, doc.content) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(onClick = { onShareText(doc.title, doc.content) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(onClick = { onDeleteDocument(doc.id) }, modifier = Modifier.size(34.dp)) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.cd_delete_draft), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                SelectableBlock {
                                    Text(
                                        text = doc.content,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = MonoFontFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (totalBookmarks == 0) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text("Your Site Phrase Cheat-Sheet Is Empty", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tap the bookmark icon on any Red-Pen Audit Phrase or Phrasebook item to pin it here for instant on-site access.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (bookmarkedFieldQuickItems.isNotEmpty()) {
                    item {
                        Text(
                            text = "PINNED FIELD QUICK SCRIPTS (${bookmarkedFieldQuickItems.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(bookmarkedFieldQuickItems, key = { it.id }) { fq ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${fq.clauseTag} · ${fq.situation}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = { onSpeakText(fq.englishScript) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = stringResource(R.string.cd_speak_phrase), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onCopyText(fq.situation, fq.englishScript) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(onClick = { onRemoveBookmark(fq.id) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove bookmark", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                SelectableBlock {
                                    Text(
                                        text = "\"${fq.englishScript}\"",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                if (showPersianNotes) {
                                    SelectableBlock {
                                        PersianNoteCard(text = fq.persianContext)
                                    }
                                }
                            }
                        }
                    }
                }

                if (bookmarkedRedPenPhrases.isNotEmpty()) {
                    item {
                        Text(
                            text = "BOOKMARKED RED-PEN AUDIT PHRASES (${bookmarkedRedPenPhrases.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(bookmarkedRedPenPhrases, key = { it.id }) { phrase ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = phrase.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = { onSpeakText(phrase.englishComment) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = stringResource(R.string.cd_speak_phrase), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onCopyText(phrase.title, phrase.englishComment) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(onClick = { onRemoveBookmark(phrase.id) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove bookmark", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                SelectableBlock {
                                    Text(
                                        text = "\"${phrase.englishComment}\"",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                if (showPersianNotes) {
                                    SelectableBlock {
                                        PersianNoteCard(text = phrase.persianWeightNote)
                                    }
                                }
                            }
                        }
                    }
                }

                if (bookmarkedSitePhrases.isNotEmpty()) {
                    item {
                        Text(
                            text = "BOOKMARKED PHRASEBOOK ENTRIES (${bookmarkedSitePhrases.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(bookmarkedSitePhrases, key = { it.id }) { phrase ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = phrase.term,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row {
                                        IconButton(onClick = { onSpeakText(phrase.firmPhrasing) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = stringResource(R.string.cd_speak_phrase), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onCopyText(phrase.term, phrase.firmPhrasing) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(onClick = { onRemoveBookmark(phrase.id) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Rounded.BookmarkRemove, contentDescription = "Remove bookmark", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                SelectableBlock {
                                    Text(
                                        text = "Firm: \"${phrase.firmPhrasing}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (showPersianNotes) {
                                    SelectableBlock {
                                        PersianNoteCard(text = phrase.persianNote)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
