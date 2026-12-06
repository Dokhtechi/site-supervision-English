package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CompletedScenarioEntity
import com.example.model.BoqLineItem
import com.example.model.IpcAuditCase
import com.example.model.RedPenCategory
import com.example.model.RedPenPhrase
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SelectableBlock
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IpcAuditLabSection(
    cases: List<IpcAuditCase>,
    redPenPhrases: List<RedPenPhrase>,
    completedCases: Map<String, CompletedScenarioEntity>,
    bookmarkedIds: Set<String>,
    showPersianNotes: Boolean,
    onCompleteCase: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onSaveToCheatSheet: (String, String, String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var labMode by remember { mutableStateOf(0) } // 0 = Mini-IPC Cases, 1 = Red-Pen Phrases
    var activeCase by remember { mutableStateOf<IpcAuditCase?>(null) }

    if (activeCase != null) {
        BackHandler { activeCase = null }
        ActiveIpcAuditCaseView(
            auditCase = activeCase!!,
            showPersianNotes = showPersianNotes,
            onBack = { activeCase = null },
            onComplete = { passed -> onCompleteCase(activeCase!!.id, passed) },
            onSaveComment = { title, text -> onSaveToCheatSheet(title, "IPC Audit Remark", text) },
            onCopyText = onCopyText,
            onShareText = onShareText,
            onSpeakText = onSpeakText,
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = labMode == 0,
                onClick = { labMode = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = { Icon(Icons.Rounded.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("ipc_lab_cases_tab")
            ) {
                Text("BOQ Audit Cases (${cases.size})", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
            SegmentedButton(
                selected = labMode == 1,
                onClick = { labMode = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = { Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("ipc_lab_redpen_tab")
            ) {
                Text("Red-Pen Phrases (${redPenPhrases.size})", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }

        if (labMode == 0) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "INTERACTIVE IPC & BOQ AUDIT LAB · OFFLINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Inspect realistic Mini-BOQ schedules, flag non-payable items (unapproved VOs, failed cubes, overclaims, missing backup), and select the exact contractual review remark.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                items(cases, key = { it.id }) { auditCase ->
                    val record = completedCases[auditCase.id]
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (record != null && record.bestScore > 0) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { activeCase = auditCase }
                            .testTag("ipc_case_card_${auditCase.id}")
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
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = auditCase.ipcRef,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (record != null && record.bestScore > 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Audited",
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Audited",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Case ${auditCase.caseNumber}: ${auditCase.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = auditCase.summaryContext,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${auditCase.boqItems.size} BOQ items · Tap to open audit sheet",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        } else {
            RedPenPhrasesLibraryView(
                phrases = redPenPhrases,
                bookmarkedIds = bookmarkedIds,
                showPersianNotes = showPersianNotes,
                onToggleBookmark = onToggleBookmark,
                onCopyText = onCopyText,
                onShareText = onShareText,
                onSpeakText = onSpeakText
            )
        }
    }
}

@Composable
private fun ActiveIpcAuditCaseView(
    auditCase: IpcAuditCase,
    showPersianNotes: Boolean,
    onBack: () -> Unit,
    onComplete: (Boolean) -> Unit,
    onSaveComment: (String, String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var flaggedItems by remember(auditCase.id) { mutableStateOf(emptySet<String>()) }
    var selectedOptionId by remember(auditCase.id) { mutableStateOf<String?>(null) }

    val expectedFlagged = remember(auditCase) {
        auditCase.boqItems.filter { it.hasDiscrepancy }.map { it.itemNo }.toSet()
    }
    val isRevealed = selectedOptionId != null

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("ipc_case_back")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_navigate_back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${auditCase.ipcRef} · ${auditCase.contractorName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = auditCase.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SelectableBlock {
                    Text(
                        text = auditCase.summaryContext,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Step 1: Mini-BOQ Interactive Audit Table
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "STEP 1: AUDIT THE BOQ TABLE (Tap row to flag discrepancy)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Swipe table horizontally to inspect Contract Qty, Previous Qty, Claimed Qty & Unit Rates.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    MiniBoqTable(
                        items = auditCase.boqItems,
                        flaggedItems = flaggedItems,
                        isRevealed = isRevealed,
                        onToggleFlag = { itemNo ->
                            if (!isRevealed) {
                                flaggedItems = if (flaggedItems.contains(itemNo)) flaggedItems - itemNo
                                else flaggedItems + itemNo
                            }
                        }
                    )
                }
            }

            // Detailed Site Status / QA-QC Notes for each BOQ Row
            item {
                Text(
                    text = "SITE STATUS & QA/QC BACKUP NOTES:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }

            items(auditCase.boqItems, key = { it.itemNo }) { row ->
                val userFlagged = flaggedItems.contains(row.itemNo)
                val borderColor = when {
                    isRevealed && row.hasDiscrepancy -> MaterialTheme.colorScheme.error
                    isRevealed && !row.hasDiscrepancy -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                    userFlagged -> MaterialTheme.colorScheme.secondary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Surface(
                    color = if (isRevealed && row.hasDiscrepancy) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    } else if (userFlagged) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(if (userFlagged || (isRevealed && row.hasDiscrepancy)) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Item ${row.itemNo} — ${row.description}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = userFlagged,
                                onClick = {
                                    if (!isRevealed) {
                                        flaggedItems = if (userFlagged) flaggedItems - row.itemNo
                                        else flaggedItems + row.itemNo
                                    }
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(14.dp))
                                },
                                label = { Text(if (userFlagged) "Flagged" else "Flag", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("boq_flag_${row.itemNo}")
                            )
                        }
                        SelectableBlock {
                            Text(
                                text = "Site/QA Note: ${row.siteStatusNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AnimatedVisibility(visible = isRevealed) {
                            SelectableBlock {
                                Text(
                                    text = row.discrepancyExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (row.hasDiscrepancy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }

            // Step 2: Choose Exact English Audit Comment
            item {
                HorizontalDivider()
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "STEP 2: SELECT THE EXACT IPC AUDIT COMMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                SelectableBlock {
                    Text(
                        text = auditCase.discrepancyQuestion,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            items(auditCase.auditCommentOptions, key = { it.id }) { opt ->
                val isSelected = selectedOptionId == opt.id
                val borderColor = when {
                    isRevealed && opt.isCorrect -> MaterialTheme.colorScheme.tertiary
                    isSelected && !opt.isCorrect -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bg = when {
                    isRevealed && opt.isCorrect -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    isSelected && !opt.isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    else -> MaterialTheme.colorScheme.surface
                }
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (isSelected || (isRevealed && opt.isCorrect)) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isRevealed) {
                            selectedOptionId = opt.id
                            onComplete(opt.isCorrect)
                        }
                        .testTag("ipc_opt_${opt.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isRevealed) {
                            Text(
                                text = opt.qualityTag.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (opt.isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            )
                        }
                        SelectableBlock {
                            Text(
                                text = "\"${opt.commentText}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        AnimatedVisibility(visible = isRevealed && (isSelected || opt.isCorrect)) {
                            SelectableBlock {
                                Text(
                                    text = opt.feedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Audit Result Summary + Contractual & Risk Takeaway + Clean Exportable Audit Note
            if (isRevealed) {
                item {
                    val flaggedCorrectly = flaggedItems == expectedFlagged
                    val discrepancyRows = remember(auditCase) {
                        auditCase.boqItems.filter { it.hasDiscrepancy }
                    }
                    val exposedAmountUsd = remember(discrepancyRows) {
                        discrepancyRows.sumOf { it.claimedCurrentQty * it.unitRateUsd }
                    }
                    val chosenOpt = auditCase.auditCommentOptions.find { it.id == selectedOptionId }
                    val avoidedPitfallFeedback = auditCase.auditCommentOptions
                        .filter { !it.isCorrect }
                        .map { it.feedback }
                    val formattedAuditNote = remember(auditCase, discrepancyRows, exposedAmountUsd) {
                        formatExportableIpcAuditNote(
                            auditCase = auditCase,
                            discrepancyRows = discrepancyRows,
                            exposedAmountUsd = exposedAmountUsd
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // 1. Contractual & Risk Takeaway Card
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.42f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ipc_risk_takeaway_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "CONTRACTUAL & RISK TAKEAWAY",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                SelectableBlock {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = if (exposedAmountUsd > 0.0) {
                                                "Disputed / Protected Exposure: $${formatUsd(exposedAmountUsd)} across ${discrepancyRows.size} flagged BOQ item(s) (${expectedFlagged.joinToString(", ")})."
                                            } else {
                                                "Flagged Non-Payable Items: ${expectedFlagged.joinToString(", ")}."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "What Risk Is Avoided:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        discrepancyRows.forEach { dRow ->
                                            Text(
                                                text = "• Item ${dRow.itemNo}: ${dRow.discrepancyExplanation}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        val topPitfall = avoidedPitfallFeedback.firstOrNull()
                                        if (!topPitfall.isNullOrBlank()) {
                                            Text(
                                                text = "• Certification Risk Avoided: $topPitfall",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (chosenOpt != null && !chosenOpt.isCorrect) {
                                            Text(
                                                text = "Tip: Use the recommended red-pen remark below to preserve the Employer's right of set-off and keep certification audit-defensible.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Clean Exportable Audit Note & One-Tap Actions (Listen / Copy / Share / Save)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (flaggedCorrectly) {
                                        "BOQ FLAG CHECK: EXACT MATCH (${expectedFlagged.joinToString(", ")})"
                                    } else {
                                        "DISCREPANCY ITEMS TO FLAG: ${expectedFlagged.joinToString(", ")}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "EXPORTABLE IPC AUDIT NOTE (METADATA + RED-PEN REMARK):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    SelectableBlock {
                                        Text(
                                            text = formattedAuditNote,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                if (showPersianNotes) {
                                    SelectableBlock {
                                        PersianNoteCard(text = auditCase.persianAuditNote)
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = { onSpeakText(auditCase.recommendedRedPenComment) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ipc_audit_listen_btn")
                                    ) {
                                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Listen", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onCopyText("${auditCase.ipcRef} Audit Note", formattedAuditNote) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ipc_audit_copy_btn")
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = { onShareText("${auditCase.ipcRef} — ${auditCase.title}", formattedAuditNote) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ipc_audit_share_btn")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Share", maxLines = 1)
                                    }
                                }
                                Button(
                                    onClick = {
                                        onSaveComment(
                                            "${auditCase.ipcRef} — ${auditCase.title}",
                                            formattedAuditNote
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("ipc_audit_save_btn")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Audit Note to Local Notes", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniBoqTable(
    items: List<BoqLineItem>,
    flaggedItems: Set<String>,
    isRevealed: Boolean,
    onToggleFlag: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            // Header Row
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Item", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(56.dp))
                Text("BOQ Description", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(175.dp))
                Text("Contract", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(72.dp))
                Text("Prev", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(66.dp))
                Text("Claimed", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(72.dp))
                Text("Rate ($)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(68.dp))
                Text("Amount ($)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(86.dp))
            }

            items.forEach { row ->
                val flagged = flaggedItems.contains(row.itemNo)
                val rowBg = when {
                    isRevealed && row.hasDiscrepancy -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    flagged -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val claimedAmt = row.claimedCurrentQty * row.unitRateUsd
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .background(rowBg)
                        .clickable(enabled = !isRevealed) { onToggleFlag(row.itemNo) }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (flagged) "⚑ ${row.itemNo}" else row.itemNo,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (flagged || (isRevealed && row.hasDiscrepancy)) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(56.dp)
                    )
                    Text(
                        text = "${row.description} (${row.unit})",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        modifier = Modifier.width(175.dp)
                    )
                    Text(formatQty(row.contractQty), style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily, modifier = Modifier.width(72.dp))
                    Text(formatQty(row.previousQty), style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily, modifier = Modifier.width(66.dp))
                    Text(
                        text = formatQty(row.claimedCurrentQty),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(72.dp)
                    )
                    Text(formatUsd(row.unitRateUsd), style = MaterialTheme.typography.bodySmall, fontFamily = MonoFontFamily, modifier = Modifier.width(68.dp))
                    Text(
                        text = formatUsd(claimedAmt),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(86.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RedPenPhrasesLibraryView(
    phrases: List<RedPenPhrase>,
    bookmarkedIds: Set<String>,
    showPersianNotes: Boolean,
    onToggleBookmark: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSpeakText: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<RedPenCategory?>(null) }
    val filtered = remember(phrases, selectedCategory) {
        if (selectedCategory == null) phrases else phrases.filter { it.category == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All (${phrases.size})") }
                )
            }
            items(RedPenCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat.shortLabel) },
                    modifier = Modifier.testTag("redpen_cat_${cat.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { phrase ->
                val isSaved = bookmarkedIds.contains(phrase.id)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isSaved) MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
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
                                    text = phrase.category.shortLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = phrase.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row {
                                IconButton(onClick = { onSpeakText(phrase.englishComment) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = stringResource(R.string.cd_speak_phrase), tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(phrase.id) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("redpen_bookmark_${phrase.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Save to Site Cheat-Sheet",
                                        tint = if (isSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(onClick = { onCopyText(phrase.title, phrase.englishComment) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = stringResource(R.string.cd_copy_text), modifier = Modifier.size(17.dp))
                                }
                                IconButton(onClick = { onShareText(phrase.title, phrase.englishComment) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share_text), modifier = Modifier.size(17.dp))
                                }
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SelectableBlock {
                                Text(
                                    text = "\"${phrase.englishComment}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Text(
                            text = "Use when: ${phrase.whenToUse}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (showPersianNotes) {
                            SelectableBlock {
                                Text(
                                    text = phrase.persianWeightNote,
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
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
}

private fun formatQty(value: Double): String {
    return if (value % 1.0 == 0.0) String.format(Locale.US, "%,.0f", value)
    else String.format(Locale.US, "%,.1f", value)
}

private fun formatUsd(value: Double): String {
    return String.format(Locale.US, "%,.0f", value)
}

private fun formatExportableIpcAuditNote(
    auditCase: IpcAuditCase,
    discrepancyRows: List<BoqLineItem>,
    exposedAmountUsd: Double
): String {
    val auditDate = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
    return buildString {
        appendLine("==================================================")
        appendLine("IPC AUDIT & QUANTITY VERIFICATION NOTE")
        appendLine("==================================================")
        appendLine("IPC REF       : ${auditCase.ipcRef}")
        appendLine("AUDIT CASE    : Case ${auditCase.caseNumber} — ${auditCase.title}")
        appendLine("CONTRACTOR    : ${auditCase.contractorName}")
        appendLine("AUDIT DATE    : $auditDate")
        appendLine("FLAGGED ITEMS : ${discrepancyRows.joinToString(", ") { "Item ${it.itemNo}" }.ifBlank { "None" }}")
        if (exposedAmountUsd > 0.0) {
            appendLine("EXPOSURE (USD): $${formatUsd(exposedAmountUsd)} subject to holdback/deduction")
        }
        appendLine("--------------------------------------------------")
        appendLine()
        appendLine("OFFICIAL CONSULTANT RED-PEN REMARK:")
        appendLine(auditCase.recommendedRedPenComment)
        appendLine()
        if (discrepancyRows.isNotEmpty()) {
            appendLine("DISCREPANCY FINDINGS:")
            discrepancyRows.forEach { row ->
                val amt = row.claimedCurrentQty * row.unitRateUsd
                appendLine("- Item ${row.itemNo} (${row.description}): Claimed ${formatQty(row.claimedCurrentQty)} ${row.unit} ($${formatUsd(amt)})")
                appendLine("  Finding: ${row.discrepancyExplanation}")
            }
            appendLine()
        }
        appendLine("Prepared by: Resident Engineer / Quantity Audit Review")
    }.trim()
}
