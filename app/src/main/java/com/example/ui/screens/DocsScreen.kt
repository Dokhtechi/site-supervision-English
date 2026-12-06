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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CompletedScenarioEntity
import com.example.data.local.SavedDocumentEntity
import com.example.model.ChecklistGroup
import com.example.model.ChecklistItemSpec
import com.example.model.DocumentTemplate
import com.example.model.IpcAuditCase
import com.example.model.NegotiationScript
import com.example.model.RedPenPhrase
import com.example.model.SitePhrase
import com.example.model.SmartLetterTemplate
import com.example.model.WeeklyMom
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SelectableBlock
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocsScreen(
    subTab: Int,
    onSelectSubTab: (Int) -> Unit,
    ipcAuditCases: List<IpcAuditCase>,
    redPenPhrases: List<RedPenPhrase>,
    smartLetterTemplates: List<SmartLetterTemplate>,
    completedCases: Map<String, CompletedScenarioEntity>,
    allSitePhrases: List<SitePhrase>,
    bookmarkedIds: Set<String>,
    checklists: List<ChecklistItemSpec>,
    checklistStates: Map<String, Boolean>,
    templates: List<DocumentTemplate>,
    negotiationScripts: List<NegotiationScript>,
    savedDocuments: List<SavedDocumentEntity>,
    weeklyMoms: List<WeeklyMom>,
    momSearchQuery: String,
    selectedMomPhase: String?,
    activeMom: WeeklyMom?,
    showPersianNotes: Boolean,
    onCompleteIpcCase: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleChecklist: (String, Boolean) -> Unit,
    onResetChecklist: (ChecklistGroup) -> Unit,
    onSaveDocument: (String, String, String) -> Unit,
    onDeleteDocument: (Long) -> Unit,
    onMomSearchChange: (String) -> Unit,
    onSelectMomPhase: (String?) -> Unit,
    onOpenMom: (WeeklyMom) -> Unit,
    onCloseMom: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit,
    onTranslateText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTemplate by remember { mutableStateOf<DocumentTemplate?>(null) }
    var showNewNoteDialog by remember { mutableStateOf(false) }

    val bookmarkedFieldQuickItems = remember(bookmarkedIds) {
        FieldQuickCatalog.items.filter { bookmarkedIds.contains(it.id) }
    }
    val bookmarkedSitePhrases = remember(allSitePhrases, bookmarkedIds) {
        allSitePhrases.filter { bookmarkedIds.contains(it.id) }
    }
    val bookmarkedRedPenPhrases = remember(redPenPhrases, bookmarkedIds) {
        redPenPhrases.filter { bookmarkedIds.contains(it.id) }
    }
    val cheatSheetCount = savedDocuments.size + bookmarkedFieldQuickItems.size + bookmarkedSitePhrases.size + bookmarkedRedPenPhrases.size

    if (activeTemplate != null) {
        BackHandler { activeTemplate = null }
        DocumentTemplateBuilderView(
            template = activeTemplate!!,
            onBack = { activeTemplate = null },
            onCopyText = onCopyText,
            onShareText = onShareText,
            onSaveDraft = { title, content ->
                onSaveDocument(title, activeTemplate!!.badge, content)
            },
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        val tabTitles = listOf(
            "IPC Lab",
            "Letters",
            "54 MoMs",
            "Cheat-Sheet ($cheatSheetCount)",
            "Checklists",
            "Quick Forms",
            "Pushback"
        )
        PrimaryScrollableTabRow(
            selectedTabIndex = subTab.coerceIn(0, tabTitles.lastIndex),
            edgePadding = 12.dp
        ) {
            tabTitles.forEachIndexed { idx, title ->
                Tab(
                    selected = subTab == idx,
                    onClick = { onSelectSubTab(idx) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("docs_subtab_$idx")
                )
            }
        }

        when (subTab) {
            0 -> IpcAuditLabSection(
                cases = ipcAuditCases,
                redPenPhrases = redPenPhrases,
                completedCases = completedCases,
                bookmarkedIds = bookmarkedIds,
                showPersianNotes = showPersianNotes,
                onCompleteCase = onCompleteIpcCase,
                onToggleBookmark = onToggleBookmark,
                onSaveToCheatSheet = onSaveDocument,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onSpeakText = onSpeakText
            )
            1 -> SmartLetterBuilderCatalog(
                templates = smartLetterTemplates,
                showPersianNotes = showPersianNotes,
                onSaveLetter = onSaveDocument,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onSpeakText = onSpeakText
            )
            2 -> WeeklyMomsScreen(
                allMoms = weeklyMoms,
                searchQuery = momSearchQuery,
                selectedPhase = selectedMomPhase,
                activeMom = activeMom,
                onSearchChange = onMomSearchChange,
                onSelectPhase = onSelectMomPhase,
                onOpenMom = onOpenMom,
                onCloseMom = onCloseMom,
                onSpeakText = onSpeakText,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onTranslateText = onTranslateText
            )
            3 -> SiteCheatSheetSection(
                savedDocuments = savedDocuments,
                bookmarkedFieldQuickItems = bookmarkedFieldQuickItems,
                bookmarkedSitePhrases = bookmarkedSitePhrases,
                bookmarkedRedPenPhrases = bookmarkedRedPenPhrases,
                showPersianNotes = showPersianNotes,
                onNewNote = { showNewNoteDialog = true },
                onRemoveBookmark = onToggleBookmark,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onSpeakText = onSpeakText,
                onDeleteDocument = onDeleteDocument
            )
            4 -> ChecklistsSubView(
                checklists = checklists,
                checklistStates = checklistStates,
                onToggleChecklist = onToggleChecklist,
                onResetChecklist = onResetChecklist
            )
            5 -> TemplateCatalogSubView(
                templates = templates,
                onOpenTemplate = { activeTemplate = it }
            )
            else -> NegotiationScriptsSubView(
                scripts = negotiationScripts,
                showPersianNotes = showPersianNotes,
                onSpeakText = onSpeakText,
                onCopyText = onCopyText
            )
        }
    }

    if (showNewNoteDialog) {
        NewCustomNoteDialog(
            onDismiss = { showNewNoteDialog = false },
            onSave = { title, content ->
                onSaveDocument(title, "Site Note", content)
                showNewNoteDialog = false
            }
        )
    }
}

@Composable
private fun ChecklistsSubView(
    checklists: List<ChecklistItemSpec>,
    checklistStates: Map<String, Boolean>,
    onToggleChecklist: (String, Boolean) -> Unit,
    onResetChecklist: (ChecklistGroup) -> Unit
) {
    var selectedGroup by remember { mutableStateOf(ChecklistGroup.IPC_REVIEW) }
    val groupItems = remember(checklists, selectedGroup) {
        checklists.filter { it.group == selectedGroup }
    }
    val checkedCount = groupItems.count { checklistStates[it.key] == true }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChecklistGroup.entries.forEach { group ->
                    FilterChip(
                        selected = selectedGroup == group,
                        onClick = { selectedGroup = group },
                        label = {
                            Text(if (group == ChecklistGroup.IPC_REVIEW) "IPC Review" else "Daily / Monthly Reports")
                        },
                        modifier = Modifier.testTag("checklist_group_${group.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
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
                                text = selectedGroup.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "$checkedCount of ${groupItems.size} verification points completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onResetChecklist(selectedGroup) }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (groupItems.isEmpty()) 0f else checkedCount.toFloat() / groupItems.size
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        items(groupItems, key = { it.key }) { item ->
            val checked = checklistStates[item.key] == true
            Surface(
                color = if (checked) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (checked) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checklist_item_${item.key}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggleChecklist(item.key, it) }
                    )
                    SelectableBlock(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 6.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Red flag: ${item.redFlag}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TemplateCatalogSubView(
    templates: List<DocumentTemplate>,
    onOpenTemplate: (DocumentTemplate) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Interactive Offline Letter, IPC & MoM Builders",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Tap a template to customize fields, copy, share/export, or save locally on your device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(templates, key = { it.id }) { tpl ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenTemplate(tpl) }
                    .testTag("template_card_${tpl.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = tpl.badge.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = tpl.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = tpl.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun DocumentTemplateBuilderView(
    template: DocumentTemplate,
    onBack: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSaveDraft: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val fieldValues = remember(template.id) {
        mutableStateMapOf<String, String>().apply {
            template.fields.forEach { put(it.key, it.defaultValue) }
        }
    }
    val rendered = template.renderDocument(fieldValues)

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("builder_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = template.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Fill fields below — live formal preview updates automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(template.fields, key = { it.key }) { field ->
                OutlinedTextField(
                    value = fieldValues[field.key].orEmpty(),
                    onValueChange = { fieldValues[field.key] = it },
                    label = { Text(field.label) },
                    placeholder = { Text(field.placeholder) },
                    minLines = if (field.multiline) 3 else 1,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = "Formatted Site Document Preview",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectableBlock {
                        Text(
                            text = rendered,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = MonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onCopyText(template.title, rendered) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("builder_copy_btn")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy")
                    }
                    OutlinedButton(
                        onClick = { onShareText(template.title, rendered) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("builder_share_btn")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        val refTag = fieldValues.values.firstOrNull()?.take(24).orEmpty()
                        val title = if (refTag.isNotBlank()) "${template.title} ($refTag)" else template.title
                        onSaveDraft(title, rendered)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("builder_save_draft_btn")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Draft Locally on Device")
                }
            }
        }
    }
}

@Composable
private fun NegotiationScriptsSubView(
    scripts: List<NegotiationScript>,
    showPersianNotes: Boolean,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Contractor Negotiation & Pushback Playbook",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Firm yet non-confrontational replies anchored to FIDIC supervision clauses.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(scripts, key = { it.id }) { script ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = script.topic,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SelectableBlock {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "CONTRACTOR PUSHBACK",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = script.contractorPushback,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "FIRM & DIPLOMATIC REPLY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Row {
                                    IconButton(
                                        onClick = { onSpeakText(script.firmDiplomaticReply) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = stringResource(R.string.cd_speak_phrase),
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCopyText(script.topic, script.firmDiplomaticReply) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_text),
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            SelectableBlock {
                                Column {
                                    Text(
                                        text = script.firmDiplomaticReply,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Contractual Anchor: ${script.contractualAnchor}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SelectableBlock {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "AVOID SAYING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = script.avoidSaying,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    if (showPersianNotes) {
                        SelectableBlock {
                            PersianNoteCard(text = script.persianTip)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedDocsSubView(
    savedDocuments: List<SavedDocumentEntity>,
    onNewNote: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onDeleteDocument: (Long) -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.US) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Locally Saved Letters & Notes",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Stored offline on your device for quick field reuse.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onNewNote,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("new_site_note_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Note")
                }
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
                        Text(
                            text = "No saved drafts yet",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Generate an NCR, Site Instruction, IPC Letter, or MoM in the Builders tab and tap Save Draft—or create a quick site note above.",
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
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = doc.docType.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = dateFormatter.format(Date(doc.updatedAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SelectableBlock {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = doc.title,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = doc.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 5,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(onClick = { onCopyText(doc.title, doc.content) }) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_text)
                                )
                            }
                            IconButton(onClick = { onShareText(doc.title, doc.content) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.cd_share_text)
                                )
                            }
                            IconButton(onClick = { onDeleteDocument(doc.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_draft),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewCustomNoteDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Site Note / Letter Draft") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (e.g., Pier P4 Inspection Note)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Site Note or English Phrase Draft") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeTitle = title.trim().ifBlank { "Site Supervision Note" }
                    val safeBody = content.trim()
                    if (safeBody.isNotBlank()) onSave(safeTitle, safeBody)
                }
            ) {
                Text("Save Offline")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
