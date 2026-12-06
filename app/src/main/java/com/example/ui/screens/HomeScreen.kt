package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppTab
import com.example.model.IpcAuditCase
import com.example.model.NegotiationSimScenario
import com.example.model.QuickDrill
import com.example.model.RedPenPhrase
import com.example.model.RoleplayScenario
import com.example.model.SitePhrase
import com.example.ui.AppDataState
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectableBlock
import com.example.ui.components.StartHereWelcomeCard
import com.example.ui.components.StatMetricCard
import com.example.ui.components.ToneBadge
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.SafetyAmberBright

@Composable
fun HomeScreen(
    appData: AppDataState,
    todayDrill: QuickDrill,
    allSitePhrases: List<SitePhrase>,
    redPenPhrases: List<RedPenPhrase>,
    negotiationScenarios: List<NegotiationSimScenario>,
    roleplayScenarios: List<RoleplayScenario>,
    ipcAuditCases: List<IpcAuditCase>,
    totalScenarios: Int,
    totalCourseVocab: Int,
    totalCourseSentences: Int,
    totalWeeklyMoms: Int,
    selectedDrillOptionId: String?,
    onSelectDrillOption: (String, String) -> Unit,
    onNextDrill: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onStartBeginnerScenario: () -> Unit,
    onOpenFieldQuick: () -> Unit,
    onOpenHowItWorks: () -> Unit,
    onDismissWelcomeGuide: () -> Unit,
    onReplayNegotiation: (NegotiationSimScenario) -> Unit,
    onReplayRoleplay: (RoleplayScenario) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenCourseTab: (Int) -> Unit,
    onOpenPhrasebook: () -> Unit,
    onOpenDocsSubTab: (Int) -> Unit,
    onOpenWeeklyMoms: () -> Unit,
    onOpenCheatSheet: () -> Unit,
    onOpenNegotiationSim: () -> Unit,
    onOpenLiveTutor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityBookmarks = remember(appData.bookmarkedPhraseIds, allSitePhrases, redPenPhrases) {
        val fieldQuickById = FieldQuickCatalog.items.associateBy { it.id }
        val siteById = allSitePhrases.associateBy { it.id }
        val redPenById = redPenPhrases.associateBy { it.id }
        appData.bookmarkedPhraseIds.mapNotNull { id ->
            fieldQuickById[id]?.let { fq ->
                PriorityBookmarkPreview(
                    id = fq.id,
                    badge = "Field Quick",
                    title = fq.situation,
                    script = fq.englishScript
                )
            } ?: siteById[id]?.let { phrase ->
                PriorityBookmarkPreview(
                    id = phrase.id,
                    badge = "Phrasebook",
                    title = phrase.term,
                    script = phrase.firmPhrasing
                )
            } ?: redPenById[id]?.let { rp ->
                PriorityBookmarkPreview(
                    id = rp.id,
                    badge = "IPC Red-Pen",
                    title = rp.title,
                    script = rp.englishComment
                )
            }
        }.take(4)
    }

    val recentPracticed = remember(
        appData.completedScenarios,
        negotiationScenarios,
        roleplayScenarios,
        ipcAuditCases
    ) {
        val negById = negotiationScenarios.associateBy { it.id }
        val rpById = roleplayScenarios.associateBy { it.id }
        val ipcById = ipcAuditCases.associateBy { it.id }
        appData.completedScenarios.values
            .sortedByDescending { it.completedAt }
            .mapNotNull { record ->
                negById[record.scenarioId]?.let { neg ->
                    RecentPracticePreview(
                        id = record.scenarioId,
                        typeLabel = "Negotiation",
                        title = neg.title,
                        scoreBadge = "${record.bestScore}/${record.totalTurns}",
                        action = { onReplayNegotiation(neg) }
                    )
                } ?: rpById[record.scenarioId]?.let { rp ->
                    RecentPracticePreview(
                        id = record.scenarioId,
                        typeLabel = "Site Drill",
                        title = rp.title,
                        scoreBadge = "${record.bestScore}/${record.totalTurns}",
                        action = { onReplayRoleplay(rp) }
                    )
                } ?: ipcById[record.scenarioId]?.let { ipc ->
                    RecentPracticePreview(
                        id = record.scenarioId,
                        typeLabel = "IPC Audit",
                        title = "${ipc.ipcRef} — ${ipc.title}",
                        scoreBadge = if (record.bestScore > 0) "Audited" else "Reviewed",
                        action = { onOpenDocsSubTab(0) }
                    )
                }
            }
            .take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Welcoming Hero Banner Card with generated architectural art
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BlueprintNavy,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_site_hero_1796492409482),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        BlueprintNavy.copy(alpha = 0.95f),
                                        BlueprintNavy.copy(alpha = 0.78f),
                                        BlueprintNavy.copy(alpha = 0.30f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = SafetyAmberBright.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, SafetyAmberBright.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "100% OFFLINE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SafetyAmberBright,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = SafetyAmberBright,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${appData.preferences.studyStreakDays}d streak",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenHowItWorks)
                                    .testTag("hero_how_it_works_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                        contentDescription = stringResource(R.string.cd_open_guide),
                                        tint = SafetyAmberBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "How It Works",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = "Site Supervision English",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Negotiate with contractors, audit IPCs & draft formal site letters — even with zero internet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onStartBeginnerScenario,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SafetyAmberBright,
                                    contentColor = BlueprintNavy
                                ),
                                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_start_roleplay_btn")
                            ) {
                                Text(
                                    text = "Beginner Scenario",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenFieldQuick,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_field_quick_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = SafetyAmberBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Field Quick",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1a. Friendly First-Time "Start Here" Welcome & 3-Step Guide (Dismissible & Always Reopenable)
        if (!appData.preferences.hasDismissedWelcomeGuide) {
            item {
                StartHereWelcomeCard(
                    onStartBeginnerScenario = onStartBeginnerScenario,
                    onOpenFieldQuick = onOpenFieldQuick,
                    onOpenLearn = { onOpenCourseTab(0) },
                    onOpenFullGuide = onOpenHowItWorks,
                    onDismiss = onDismissWelcomeGuide
                )
            }
        }

        // 1b. Prominent Field Quick / Pocket Mode Launch Card
        item {
            FieldQuickLaunchCard(
                totalScripts = FieldQuickCatalog.items.size,
                onClick = onOpenFieldQuick
            )
        }

        // 2. Local Progress Dashboard (persisted on-device)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    icon = Icons.Rounded.RecordVoiceOver,
                    value = "${appData.completedScenarios.size}/$totalScenarios",
                    label = "Scenarios",
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Rounded.Description,
                    value = "${appData.savedDocuments.size}",
                    label = "Saved Docs",
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Rounded.Bookmark,
                    value = "${appData.bookmarkedPhraseIds.size}",
                    label = "Bookmarked",
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Priority / Bookmarked & Recently Practiced Review (local Room persistence)
        item {
            PriorityReviewSection(
                priorityBookmarks = priorityBookmarks,
                recentPracticed = recentPracticed,
                savedDocsCount = appData.savedDocuments.size,
                onSpeakText = onSpeakText,
                onCopyText = onCopyText,
                onOpenCheatSheet = onOpenCheatSheet,
                onOpenFieldQuick = onOpenFieldQuick,
                onOpenPhrasebook = onOpenPhrasebook
            )
        }

        // 4. Interactive Quick Offline Site Challenge
        item {
            SectionHeader(
                title = "Quick Offline Site Drill",
                subtitle = "2-minute supervision decision practice — works with zero internet",
                actionLabel = "Next Drill",
                onActionClick = onNextDrill
            )
            Spacer(modifier = Modifier.height(10.dp))
            QuickDrillCard(
                drill = todayDrill,
                selectedOptionId = selectedDrillOptionId,
                showPersianNotes = appData.preferences.showPersianNotes,
                isAlreadyCompleted = appData.completedDrillIds.contains(todayDrill.id),
                onSelectOption = { optId -> onSelectDrillOption(todayDrill.id, optId) },
                onNextDrill = onNextDrill,
                onSpeakText = onSpeakText
            )
        }

        // 4. Supervision Toolkit Shortcuts
        item {
            SectionHeader(
                title = "1-Year Course & Field Toolkit",
                subtitle = "Master 336 terms & 240 key site sentences offline, plus IPC & letter builders"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitShortcutCard(
                        icon = Icons.Rounded.School,
                        title = "1-Year Vocab",
                        subtitle = "${appData.masteredVocabIds.size}/$totalCourseVocab mastered",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenCourseTab(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_course_vocab")
                    )
                    ToolkitShortcutCard(
                        icon = Icons.Rounded.Style,
                        title = "Key Sentences",
                        subtitle = "${appData.masteredSentenceIds.size}/$totalCourseSentences memorized",
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onOpenCourseTab(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_course_sentences")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitShortcutCard(
                        icon = Icons.Rounded.Gavel,
                        title = "Negotiation Sim",
                        subtitle = "8 high-stakes battles",
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenNegotiationSim,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_negotiation_sim")
                    )
                    ToolkitShortcutCard(
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        title = "IPC Audit Lab",
                        subtitle = "4 BOQ cases + 24 red-pen",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenDocsSubTab(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_checklists")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitShortcutCard(
                        icon = Icons.Rounded.Description,
                        title = "Smart Letters",
                        subtitle = "6 templates + Tone dial",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onOpenDocsSubTab(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_builders")
                    )
                    ToolkitShortcutCard(
                        icon = Icons.AutoMirrored.Rounded.EventNote,
                        title = "54 Weekly MoMs",
                        subtitle = "$totalWeeklyMoms real site minutes",
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenWeeklyMoms,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_weekly_moms")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitShortcutCard(
                        icon = Icons.Rounded.Bookmark,
                        title = "Site Cheat-Sheet",
                        subtitle = "${appData.savedDocuments.size} letters · ${appData.bookmarkedPhraseIds.size} saved",
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = onOpenCheatSheet,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_cheatsheet")
                    )
                    ToolkitShortcutCard(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = "Site Phrasebook",
                        subtitle = "7 civil categories",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = onOpenPhrasebook,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_phrasebook")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitShortcutCard(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Live AI Tutor",
                        subtitle = if (appData.isOnlineAiActive) "Online & Ready" else "Offline right now",
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = onOpenLiveTutor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_live_tutor")
                    )
                    ToolkitShortcutCard(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "How It Works",
                        subtitle = "Bilingual quick-start guide",
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = onOpenHowItWorks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_how_it_works")
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDrillCard(
    drill: QuickDrill,
    selectedOptionId: String?,
    showPersianNotes: Boolean,
    isAlreadyCompleted: Boolean,
    onSelectOption: (String) -> Unit,
    onNextDrill: () -> Unit,
    onSpeakText: (String) -> Unit
) {
    val selectedOption = drill.choices.find { it.id == selectedOptionId }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = drill.focusArea,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (isAlreadyCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Practiced",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            SelectableBlock {
                Text(
                    text = drill.prompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Contractor quote callout
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SelectableBlock(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(
                                text = "CONTRACTOR SAYS:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = drill.contractorQuote,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    IconButton(
                        onClick = { onSpeakText(drill.contractorQuote) },
                        modifier = Modifier.testTag("drill_speak_contractor_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_phrase),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(
                text = "How do you respond as Resident Engineer?",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            drill.choices.forEach { option ->
                val isSelected = selectedOptionId == option.id
                val borderColor = when {
                    isSelected && option.isOptimal -> MaterialTheme.colorScheme.tertiary
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bgColor = when {
                    isSelected && option.isOptimal -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    isSelected -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectOption(option.id) }
                        .testTag("quick_drill_option_${option.id}")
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
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (selectedOptionId != null) {
                                ToneBadge(toneTag = option.toneTag)
                            }
                        }
                        Text(
                            text = "\"${option.replyText}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            AnimatedVisibility(visible = selectedOption != null) {
                selectedOption?.let { chosen ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = if (chosen.isOptimal) {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SelectableBlock {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (chosen.isOptimal) "Strong Supervision Call" else "Coaching Feedback",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = chosen.coachingFeedback,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Takeaway: ${drill.takeaway}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (showPersianNotes) {
                            SelectableBlock {
                                PersianNoteCard(text = drill.persianTip)
                            }
                        }

                        OutlinedButton(
                            onClick = onNextDrill,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("next_quick_drill_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Try Another Offline Drill")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolkitShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class PriorityBookmarkPreview(
    val id: String,
    val badge: String,
    val title: String,
    val script: String
)

private data class RecentPracticePreview(
    val id: String,
    val typeLabel: String,
    val title: String,
    val scoreBadge: String,
    val action: () -> Unit
)

@Composable
private fun FieldQuickLaunchCard(
    totalScripts: Int,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("home_field_quick_launch_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Field Quick · Pocket Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$totalScripts instant offline replies · 1-tap Speak, Copy & Pin",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Field Quick",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FieldQuickCategory.entries.forEach { cat ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = cat.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriorityReviewSection(
    priorityBookmarks: List<PriorityBookmarkPreview>,
    recentPracticed: List<RecentPracticePreview>,
    savedDocsCount: Int,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenCheatSheet: () -> Unit,
    onOpenFieldQuick: () -> Unit,
    onOpenPhrasebook: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.testTag("home_priority_review_section")
    ) {
        SectionHeader(
            title = "Priority & Recent Review",
            subtitle = "Your bookmarked phrases & recently practiced cases saved offline",
            actionLabel = if (priorityBookmarks.isNotEmpty() || savedDocsCount > 0) "Cheat-Sheet" else "Field Quick",
            onActionClick = if (priorityBookmarks.isNotEmpty() || savedDocsCount > 0) onOpenCheatSheet else onOpenFieldQuick
        )

        if (priorityBookmarks.isEmpty() && recentPracticed.isEmpty()) {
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
                        text = "Pin high-priority Field Quick scripts or complete a Negotiation / IPC case to keep them surfaced right here for rapid offline review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onOpenFieldQuick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("priority_empty_field_quick_btn")
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Field Quick", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenPhrasebook,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("priority_empty_phrasebook_btn")
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Pin Phrases", maxLines = 1)
                        }
                    }
                }
            }
            return
        }

        if (priorityBookmarks.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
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
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "BOOKMARKED PRIORITY PHRASES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    priorityBookmarks.forEachIndexed { idx, item ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SelectableBlock(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${item.badge} · ${item.title}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "\"${item.script}\"",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onSpeakText(item.script) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_speak_phrase),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onCopyText(item.title, item.script) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.cd_copy_text),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (recentPracticed.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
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
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "RECENTLY PRACTICED CASES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    recentPracticed.forEachIndexed { idx, rec ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = rec.action)
                                .padding(vertical = 4.dp)
                                .testTag("recent_practice_${rec.id}")
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rec.typeLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = rec.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = rec.scoreBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
