package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AiTutorEvaluation
import com.example.ui.LiveTutorUiState
import com.example.ui.components.PersianNoteCard
import com.example.ui.components.SelectableBlock
import com.example.ui.components.ToneBadge

private val TUTOR_TOPICS = listOf(
    "Contractor Pushback & QA/QC",
    "IPC & Variation Dispute",
    "Weekly Progress Meeting",
    "Daily Report Discrepancy",
    "Formal NCR / Site Instruction",
    "HSE Stop-Work Intervention"
)

@Composable
fun LiveTutorSection(
    isOnlineAiActive: Boolean,
    isForcedOffline: Boolean,
    showPersianNotes: Boolean,
    focusTopic: String,
    situation: String,
    draft: String,
    uiState: LiveTutorUiState,
    onFocusChange: (String) -> Unit,
    onSituationChange: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onEvaluate: () -> Unit,
    onApplyFollowUp: (String) -> Unit,
    onVoiceInput: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onSwitchToOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Online vs Offline Banner
        item {
            Surface(
                color = if (isOnlineAiActive) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isOnlineAiActive) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isOnlineAiActive) Icons.Rounded.AutoAwesome else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (isOnlineAiActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isOnlineAiActive) "Online AI Tutor Active" else "Offline Mode Active",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = when {
                                isOnlineAiActive -> "Type or speak any real site situation to get Grammar/Clarity fixes, Natural On-Site English, and a 1–10 Contractual Firmness score."
                                isForcedOffline -> "You locked Offline Mode in the top bar. Tap the status pill to re-enable Live AI, or practice Offline Scenarios."
                                else -> "No internet detected right now. Switch to Offline Scenarios to keep training seamlessly with zero connection."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Topic Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Supervision Context",
                    style = MaterialTheme.typography.titleSmall
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TUTOR_TOPICS) { topic ->
                        FilterChip(
                            selected = focusTopic == topic,
                            onClick = { onFocusChange(topic) },
                            label = { Text(topic) }
                        )
                    }
                }
            }
        }

        // Situation Input
        item {
            OutlinedTextField(
                value = situation,
                onValueChange = onSituationChange,
                label = { Text("Custom Site Situation / Contractor Claim") },
                placeholder = { Text("Describe what happened on site or paste a contractor email...") },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_tutor_situation_input")
            )
        }

        // Engineer Draft Input + Voice Mic Button
        item {
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChange,
                label = { Text("Your Spoken or Written Response (Intermediate Draft)") },
                placeholder = { Text("Type or tap the mic icon to speak how you would respond...") },
                trailingIcon = {
                    IconButton(
                        onClick = onVoiceInput,
                        modifier = Modifier.testTag("live_tutor_voice_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_input),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_tutor_draft_input")
            )
        }

        // Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onEvaluate,
                    enabled = uiState !is LiveTutorUiState.Loading,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("live_tutor_evaluate_btn")
                ) {
                    if (uiState is LiveTutorUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Evaluating...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Get AI Coaching")
                    }
                }
                if (!isOnlineAiActive) {
                    OutlinedButton(onClick = onSwitchToOffline) {
                        Text("Offline Drills")
                    }
                }
            }
        }

        // Error State
        if (uiState is LiveTutorUiState.Error) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = uiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Structured Evaluation Cards
        if (uiState is LiveTutorUiState.Success) {
            item {
                EvaluationResultCards(
                    eval = uiState.evaluation,
                    showPersianNotes = showPersianNotes,
                    onSpeakText = onSpeakText,
                    onCopyText = onCopyText,
                    onApplyFollowUp = onApplyFollowUp
                )
            }
        }
    }
}

@Composable
private fun EvaluationResultCards(
    eval: AiTutorEvaluation,
    showPersianNotes: Boolean,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onApplyFollowUp: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Contractual / Firmness Score Card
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gavel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Contractual & Firmness Rating",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    ToneBadge(toneTag = eval.firmnessLabel)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${eval.contractualFirmnessScore}/10",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = { eval.contractualFirmnessScore / 10f },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }

                SelectableBlock {
                    Text(
                        text = eval.coachingNotes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Grammar & Clarity Fix
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spellcheck,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Grammar & Clarity Fix",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    IconButton(
                        onClick = { onCopyText("Grammar Fix", eval.grammarClarityFix) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_text),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                SelectableBlock {
                    Text(
                        text = eval.grammarClarityFix,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // 3. More Natural On-Site English
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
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
                        text = "MORE NATURAL ON-SITE ENGLISH",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row {
                        IconButton(
                            onClick = { onSpeakText(eval.naturalOnSiteEnglish) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_phrase),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onCopyText("Natural Site English", eval.naturalOnSiteEnglish) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_text),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                SelectableBlock {
                    Text(
                        text = "\"${eval.naturalOnSiteEnglish}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (showPersianNotes && eval.persianHint.isNotBlank()) {
            SelectableBlock {
                PersianNoteCard(text = eval.persianHint)
            }
        }

        // 4. Contractor Follow-up Loop
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "CONTRACTOR FOLLOW-UP PUSHBACK",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                SelectableBlock {
                    Text(
                        text = "\"${eval.contractorFollowUp}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                OutlinedButton(
                    onClick = { onApplyFollowUp(eval.contractorFollowUp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_tutor_continue_followup_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Practice Replying to This Pushback")
                }
            }
        }
    }
}
