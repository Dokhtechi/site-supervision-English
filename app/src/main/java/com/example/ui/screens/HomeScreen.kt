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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.model.QuickDrill
import com.example.ui.AppDataState
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectableBlock
import com.example.ui.components.StatMetricCard
import com.example.ui.components.ToneBadge
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.SafetyAmberBright

@Composable
fun HomeScreen(
    appData: AppDataState,
    todayDrill: QuickDrill,
    totalScenarios: Int,
    totalCourseVocab: Int,
    totalCourseSentences: Int,
    selectedDrillOptionId: String?,
    onSelectDrillOption: (String, String) -> Unit,
    onNextDrill: () -> Unit,
    onSpeakText: (String) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenCourseTab: (Int) -> Unit,
    onOpenDocsSubTab: (Int) -> Unit,
    onOpenNegotiationSim: () -> Unit,
    onOpenLiveTutor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedChecklistCount = appData.checklistStates.values.count { it }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Hero Banner Card with generated architectural art
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = BlueprintNavy,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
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
                                        BlueprintNavy.copy(alpha = 0.94f),
                                        BlueprintNavy.copy(alpha = 0.72f),
                                        BlueprintNavy.copy(alpha = 0.25f)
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = SafetyAmberBright.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, SafetyAmberBright.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "TODAY'S FOCUS",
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

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = todayDrill.focusArea,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Offline-ready field English for Resident & Site Supervision Engineers.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigateTab(AppTab.ROLEPLAY) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SafetyAmberBright,
                                    contentColor = BlueprintNavy
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("hero_start_roleplay_btn")
                            ) {
                                Text(
                                    text = "Start Roleplay",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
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

        // 3. Interactive Quick Offline Site Challenge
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
                        icon = Icons.Rounded.FactCheck,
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
                        icon = Icons.Rounded.Bookmark,
                        title = "Site Cheat-Sheet",
                        subtitle = "${appData.savedDocuments.size} letters · ${appData.bookmarkedPhraseIds.size} saved",
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = { onOpenDocsSubTab(2) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_cheatsheet")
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
                        icon = Icons.Rounded.MenuBook,
                        title = "Site Phrasebook",
                        subtitle = "7 civil categories",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateTab(AppTab.PHRASEBOOK) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_phrasebook")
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
                            imageVector = Icons.Rounded.VolumeUp,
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
