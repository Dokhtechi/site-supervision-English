package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CompletedScenarioEntity
import com.example.model.NegotiationSimScenario
import com.example.model.RoleplayScenario
import com.example.ui.ActiveNegotiationSession
import com.example.ui.ActiveRoleplaySession
import com.example.ui.LiveTutorUiState
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SelectableBlock
import com.example.ui.components.ToneBadge
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.SafetyAmberBright

@Composable
fun RoleplayScreen(
    subMode: Int,
    onSelectSubMode: (Int) -> Unit,
    negotiationScenarios: List<NegotiationSimScenario>,
    activeNegotiationSession: ActiveNegotiationSession?,
    scenarios: List<RoleplayScenario>,
    completedScenarios: Map<String, CompletedScenarioEntity>,
    activeSession: ActiveRoleplaySession?,
    showPersianNotes: Boolean,
    isOnlineAiActive: Boolean,
    isForcedOffline: Boolean,
    tutorFocusTopic: String,
    tutorSituation: String,
    tutorDraft: String,
    liveTutorState: LiveTutorUiState,
    onStartNegotiation: (NegotiationSimScenario) -> Unit,
    onCloseNegotiation: () -> Unit,
    onSelectNegotiationChoice: (String) -> Unit,
    onUpdateNegotiationDraft: (String) -> Unit,
    onToggleNegotiationRubric: (Int) -> Unit,
    onRevealNegotiationModel: () -> Unit,
    onEvaluateNegotiationDraftAi: () -> Unit,
    onNextNegotiationTurn: () -> Unit,
    onStartScenario: (RoleplayScenario) -> Unit,
    onCloseScenario: () -> Unit,
    onSelectRoleplayOption: (String) -> Unit,
    onUpdateRoleplayDraft: (String) -> Unit,
    onRevealModelReply: () -> Unit,
    onNextRoleplayTurn: () -> Unit,
    onUpdateTutorFocus: (String) -> Unit,
    onUpdateTutorSituation: (String) -> Unit,
    onUpdateTutorDraft: (String) -> Unit,
    onEvaluateLiveAi: () -> Unit,
    onApplyFollowUp: (String) -> Unit,
    onRequestVoiceInput: (String, (String) -> Unit) -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeNegotiationSession != null) {
        ActiveNegotiationRunner(
            session = activeNegotiationSession,
            showPersianNotes = showPersianNotes,
            isOnlineAiActive = isOnlineAiActive,
            onBack = onCloseNegotiation,
            onSelectChoice = onSelectNegotiationChoice,
            onUpdateDraft = onUpdateNegotiationDraft,
            onToggleRubric = onToggleNegotiationRubric,
            onRevealModel = onRevealNegotiationModel,
            onEvaluateDraftAi = onEvaluateNegotiationDraftAi,
            onVoiceDraft = {
                onRequestVoiceInput("Speak your firm Resident Engineer reply") { spoken ->
                    onUpdateNegotiationDraft(spoken)
                }
            },
            onNextTurn = onNextNegotiationTurn,
            onRestart = { onStartNegotiation(activeNegotiationSession.scenario) },
            onSpeakText = onSpeakText,
            onCopyText = onCopyText,
            modifier = modifier
        )
        return
    }

    if (activeSession != null) {
        BackHandler(onBack = onCloseScenario)
        ActiveScenarioRunner(
            session = activeSession,
            showPersianNotes = showPersianNotes,
            onBack = onCloseScenario,
            onSelectOption = onSelectRoleplayOption,
            onUpdateDraft = onUpdateRoleplayDraft,
            onRevealModel = onRevealModelReply,
            onNextTurn = onNextRoleplayTurn,
            onRestart = { onStartScenario(activeSession.scenario) },
            onVoiceDraft = {
                onRequestVoiceInput("Speak your Resident Engineer response") { spoken ->
                    onUpdateRoleplayDraft(spoken)
                }
            },
            onSpeakText = onSpeakText,
            onCopyText = onCopyText,
            modifier = modifier
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        // 3-Mode Switcher: Negotiation Simulator (8 Cases) | Offline Site Drills | Live AI Tutor
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            SegmentedButton(
                selected = subMode == 0,
                onClick = { onSelectSubMode(0) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                modifier = Modifier.testTag("tab_negotiation_sim")
            ) {
                Text("Negotiation", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
            SegmentedButton(
                selected = subMode == 1,
                onClick = { onSelectSubMode(1) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                modifier = Modifier.testTag("tab_offline_scenarios")
            ) {
                Text("Site Drills", maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
            SegmentedButton(
                selected = subMode == 2,
                onClick = { onSelectSubMode(2) },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                modifier = Modifier.testTag("tab_live_ai_tutor")
            ) {
                Text(
                    text = if (isOnlineAiActive) "AI Tutor" else "AI (Offline)",
                    maxLines = 1,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        when (subMode) {
            0 -> NegotiationSimulatorCatalog(
                scenarios = negotiationScenarios,
                completedScenarios = completedScenarios,
                onStartScenario = onStartNegotiation
            )
            1 -> OfflineScenariosList(
                scenarios = scenarios,
                completedScenarios = completedScenarios,
                onStartScenario = onStartScenario
            )
            else -> LiveTutorSection(
                isOnlineAiActive = isOnlineAiActive,
                isForcedOffline = isForcedOffline,
                showPersianNotes = showPersianNotes,
                focusTopic = tutorFocusTopic,
                situation = tutorSituation,
                draft = tutorDraft,
                uiState = liveTutorState,
                onFocusChange = onUpdateTutorFocus,
                onSituationChange = onUpdateTutorSituation,
                onDraftChange = onUpdateTutorDraft,
                onEvaluate = onEvaluateLiveAi,
                onApplyFollowUp = onApplyFollowUp,
                onVoiceInput = {
                    onRequestVoiceInput("Speak your on-site reply in English") { spoken ->
                        onUpdateTutorDraft(spoken)
                    }
                },
                onSpeakText = onSpeakText,
                onCopyText = onCopyText,
                onSwitchToOffline = { onSelectSubMode(0) }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfflineScenariosList(
    scenarios: List<RoleplayScenario>,
    completedScenarios: Map<String, CompletedScenarioEntity>,
    onStartScenario: (RoleplayScenario) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BlueprintNavy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_roleplay_banner_1796492412370),
                        contentDescription = stringResource(R.string.cd_roleplay_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        BlueprintNavy.copy(alpha = 0.92f),
                                        BlueprintNavy.copy(alpha = 0.65f),
                                        BlueprintNavy.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = SafetyAmberBright.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "100% OFFLINE MULTI-TURN DRILLS",
                                style = MaterialTheme.typography.labelSmall,
                                color = SafetyAmberBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Site Supervision Simulations",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Practice concrete pours, IPC disputes, schedule slips & HSE stops anywhere.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        items(scenarios, key = { it.id }) { scenario ->
            val completion = completedScenarios[scenario.id]
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onStartScenario(scenario) }
                    .testTag("scenario_card_${scenario.id}")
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = scenario.category.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${scenario.turns.size} turns · ${scenario.estimatedMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (completion != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${completion.bestScore}/${completion.totalTurns}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = scenario.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = scenario.contextSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scenario.keyVocab.forEach { vocab ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = vocab,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onStartScenario(scenario) },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (completion != null) "Replay Scenario" else "Start Drill")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveScenarioRunner(
    session: ActiveRoleplaySession,
    showPersianNotes: Boolean,
    onBack: () -> Unit,
    onSelectOption: (String) -> Unit,
    onUpdateDraft: (String) -> Unit,
    onRevealModel: () -> Unit,
    onNextTurn: () -> Unit,
    onRestart: () -> Unit,
    onVoiceDraft: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scenario = session.scenario
    val currentTurn = scenario.turns.getOrNull(session.currentTurnIndex)

    Column(modifier = modifier.fillMaxSize()) {
        // Sub-header with back button and turn progress
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("roleplay_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = scenario.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1
                        )
                        Text(
                            text = if (session.isFinished) "Scenario Completed"
                            else "Turn ${session.currentTurnIndex + 1} of ${scenario.turns.size} · ${scenario.contractorRole}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                val progress = if (session.isFinished) 1f else {
                    (session.currentTurnIndex + 1).toFloat() / scenario.turns.size.coerceAtLeast(1)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        if (session.isFinished || currentTurn == null) {
            // Completion Scorecard
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Scenario Complete!",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "Optimal Professional Decisions: ${session.optimalCount} / ${scenario.turns.size}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = "Your progress has been saved locally on this device. Review key supervision vocabulary below:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                scenario.keyVocab.forEach { vocab ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surface,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = vocab,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = onRestart) {
                                    Text("Practice Again")
                                }
                                Button(onClick = onBack) {
                                    Text("All Scenarios")
                                }
                            }
                        }
                    }
                }
            }
            return
        }

        // Active Turn Content
        val selectedOption = currentTurn.options.find { it.id == session.selectedOptionId }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Contractor Speech Bubble
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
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
                            Text(
                                text = scenario.contractorRole.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            IconButton(
                                onClick = { onSpeakText(currentTurn.contractorLine) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_speak_phrase),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        SelectableBlock {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "\"${currentTurn.contractorLine}\"",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Situation Cue: ${currentTurn.situationCue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Optional own-words draft + voice input before revealing
            item {
                OutlinedTextField(
                    value = session.userDraftNote,
                    onValueChange = onUpdateDraft,
                    label = { Text("Draft or speak your own reply first (optional)") },
                    placeholder = { Text("Try phrasing your response before checking the model...") },
                    trailingIcon = {
                        IconButton(
                            onClick = onVoiceDraft,
                            modifier = Modifier.testTag("roleplay_voice_draft_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = stringResource(R.string.cd_voice_input),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Choice Cards
            item {
                Text(
                    text = "Choose your supervision strategy:",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(currentTurn.options, key = { it.id }) { option ->
                val isSelected = session.selectedOptionId == option.id
                val borderColor = when {
                    isSelected && option.isOptimal -> MaterialTheme.colorScheme.tertiary
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bgColor = when {
                    isSelected && option.isOptimal -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    isSelected -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                    else -> MaterialTheme.colorScheme.surface
                }
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = session.selectedOptionId == null) {
                            onSelectOption(option.id)
                        }
                        .testTag("roleplay_option_${option.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (session.selectedOptionId != null) {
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

            if (!session.showModelReply) {
                item {
                    OutlinedButton(
                        onClick = onRevealModel,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reveal Model Professional Reply")
                    }
                }
            }

            // Instant Coaching Breakdown + Model Reply + Speaking Prompt
            item {
                AnimatedVisibility(visible = session.showModelReply) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        selectedOption?.let { chosen ->
                            Surface(
                                color = if (chosen.isOptimal) {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                SelectableBlock {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (chosen.isOptimal) "Strong Resident Engineer Response" else "Watch Your Contractual Tone",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = chosen.coachingFeedback,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        // Model Professional Reply Card
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "MODEL PROFESSIONAL REPLY",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row {
                                        IconButton(
                                            onClick = { onSpeakText(currentTurn.modelProfessionalReply) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = stringResource(R.string.cd_speak_phrase),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                onCopyText("Model Reply", currentTurn.modelProfessionalReply)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy_text),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                SelectableBlock {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "\"${currentTurn.modelProfessionalReply}\"",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Speaking Practice: ${currentTurn.speakingPrompt}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (showPersianNotes) {
                            SelectableBlock {
                                PersianNoteCard(text = currentTurn.persianCoachingNote)
                            }
                        }

                        Button(
                            onClick = onNextTurn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("roleplay_next_turn_btn")
                        ) {
                            Text(
                                if (session.currentTurnIndex + 1 >= scenario.turns.size) "Finish & Save Score"
                                else "Continue to Turn ${session.currentTurnIndex + 2}"
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
