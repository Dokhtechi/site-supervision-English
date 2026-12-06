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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.offline.CourseAssetLoader
import com.example.model.WeeklyMom
import com.example.model.WeeklyMomItem
import com.example.ui.components.SelectableBlock
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.SafetyAmberBright

@Composable
fun WeeklyMomsScreen(
    allMoms: List<WeeklyMom>,
    searchQuery: String,
    selectedPhase: String?,
    activeMom: WeeklyMom?,
    onSearchChange: (String) -> Unit,
    onSelectPhase: (String?) -> Unit,
    onOpenMom: (WeeklyMom) -> Unit,
    onCloseMom: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeMom != null) {
        val currentIdx = allMoms.indexOfFirst { it.id == activeMom.id }
        val prevMom = if (currentIdx > 0) allMoms[currentIdx - 1] else null
        val nextMom = if (currentIdx in 0 until allMoms.lastIndex) allMoms[currentIdx + 1] else null

        WeeklyMomDetailView(
            mom = activeMom,
            prevMom = prevMom,
            nextMom = nextMom,
            onBack = onCloseMom,
            onOpenMom = onOpenMom,
            onSpeakText = onSpeakText,
            onCopyText = onCopyText,
            onShareText = onShareText,
            onTranslateText = onTranslateText,
            modifier = modifier
        )
        return
    }

    val filteredMoms = remember(allMoms, searchQuery, selectedPhase) {
        val q = searchQuery.trim()
        allMoms.filter { mom ->
            val matchPhase = selectedPhase == null || mom.phase == selectedPhase
            val matchSearch = q.isBlank() ||
                mom.title.contains(q, ignoreCase = true) ||
                mom.code.contains(q, ignoreCase = true) ||
                "week ${mom.week}".contains(q, ignoreCase = true) ||
                mom.phase.contains(q, ignoreCase = true) ||
                mom.items.any {
                    it.category.contains(q, ignoreCase = true) ||
                        it.discussion.contains(q, ignoreCase = true)
                }
            matchPhase && matchSearch
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 1. Hero Header Card
        item {
            Surface(
                color = BlueprintNavy,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = SafetyAmberBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "54 WEEKLY SITE MEETING MINUTES (MoM)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SafetyAmberBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Full-English FIDIC Site Progress Meetings (Weeks 1–54)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "نمونه واقعی ۵۴ صورتجلسه هفتگی کارگاه (یک سال کامل) به زبان اصلی برای ایده‌گرفتن در نگارش MoM. روی هر کلمه یا جمله انگشتتان را نگه دارید تا کپی، اشتراک‌گذاری یا ترجمه فارسی کنید.",
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                        color = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 2. Search Input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = { Text("Search week, NCR, IPC, piling, concrete, safety, handover...") },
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
                    .testTag("mom_search_input")
            )
        }

        // 3. Project Phase Filters (6 Phases covering Weeks 1..54)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedPhase == null,
                        onClick = { onSelectPhase(null) },
                        label = { Text("All 54 Weeks") },
                        modifier = Modifier.testTag("mom_phase_all")
                    )
                }
                items(CourseAssetLoader.momPhases) { phase ->
                    val shortLabel = phase.substringBefore(":")
                    FilterChip(
                        selected = selectedPhase == phase,
                        onClick = { onSelectPhase(if (selectedPhase == phase) null else phase) },
                        label = { Text(shortLabel) },
                        modifier = Modifier.testTag("mom_phase_${shortLabel.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        item {
            Text(
                text = "Showing ${filteredMoms.size} of ${allMoms.size} Weekly Site MoMs (100% Offline)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 4. Weekly MoM Cards
        items(filteredMoms, key = { it.id }) { mom ->
            WeeklyMomListCard(
                mom = mom,
                onClick = { onOpenMom(mom) }
            )
        }
    }
}

@Composable
private fun WeeklyMomListCard(
    mom: WeeklyMom,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("mom_card_${mom.id}")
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
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Week ${mom.week}",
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
                            text = mom.code,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = mom.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = mom.phase,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = mom.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${mom.items.size} items",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun WeeklyMomDetailView(
    mom: WeeklyMom,
    prevMom: WeeklyMom?,
    nextMom: WeeklyMom?,
    onBack: () -> Unit,
    onOpenMom: (WeeklyMom) -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val fullPlainText = remember(mom) { formatMomAsPlainText(mom) }

    Column(modifier = modifier.fillMaxSize()) {
        // Detail Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("mom_detail_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${mom.code} · Week ${mom.week}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mom.phase,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = { onCopyText(mom.code, fullPlainText) },
                    modifier = Modifier.testTag("mom_copy_all_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onShareText("Minutes of Meeting ${mom.code} - ${mom.title}", fullPlainText) },
                    modifier = Modifier.testTag("mom_share_all_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_text),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Official MoM Header Block
            item {
                SelectableBlock {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "MINUTES OF WEEKLY SITE PROGRESS MEETING",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = mom.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "Ref: ${mom.code}  |  ${mom.dateLabel}\nVenue: ${mom.venue}\nChair: ${mom.chairperson}\nStatus: ${mom.summary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = "Attendees: ${mom.attendees.joinToString(" • ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Selection hint tip in Persian
            item {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "راهنما: برای انتخاب هر کلمه یا جمله، انگشتتان را روی متن نگه دارید تا منوی «کپی / اشتراک / ترجمه فارسی» باز شود، یا از آیکون‌های زیر هر بند استفاده کنید.",
                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // All Structured Agenda Items
            items(mom.items, key = { it.itemNo }) { clause ->
                MomClauseCard(
                    clause = clause,
                    onSpeakText = onSpeakText,
                    onCopyText = onCopyText,
                    onShareText = onShareText,
                    onTranslateText = onTranslateText
                )
            }

            // Reusable MoM Writing Formulas Box
            if (mom.usefulPhrases.isNotEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "KEY MoM WRITING FORMULAS (عبارات طلایی نگارش صورتجلسه)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            mom.usefulPhrases.forEach { formula ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        SelectableBlock(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "• $formula",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(
                                            onClick = { onTranslateText(formula) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Translate,
                                                contentDescription = "Translate formula",
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onCopyText("MoM phrase", formula) },
                                            modifier = Modifier.size(32.dp)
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
                }
            }

            // Previous / Next Week Navigation
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (prevMom != null) {
                        OutlinedButton(
                            onClick = { onOpenMom(prevMom) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mom_prev_week_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Week ${prevMom.week}", maxLines = 1)
                        }
                    }
                    if (nextMom != null) {
                        OutlinedButton(
                            onClick = { onOpenMom(nextMom) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mom_next_week_btn")
                        ) {
                            Text("Week ${nextMom.week}", maxLines = 1)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun MomClauseCard(
    clause: WeeklyMomItem,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit
) {
    val (statusBg, statusFg) = when {
        clause.status.contains("Overdue", ignoreCase = true) ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        clause.status.contains("Action", ignoreCase = true) ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        clause.status.contains("Closed", ignoreCase = true) ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else ->
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    }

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
                Text(
                    text = "${clause.itemNo}  ${clause.category}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = statusBg,
                    contentColor = statusFg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = clause.status,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Full English MoM Discussion Paragraph (fully selectable!)
            SelectableBlock {
                Text(
                    text = clause.discussion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Action By / Due Date Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Action: ${clause.actionBy}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Due: ${clause.dueDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Per-Clause Quick Tools: Listen, Translate to Persian, Copy, Share
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { onSpeakText(clause.discussion) },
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
                    onClick = { onTranslateText(clause.discussion) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = "Translate clause to Persian",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = { onCopyText("MoM item ${clause.itemNo}", clause.discussion) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = {
                        onShareText(
                            "MoM Item ${clause.itemNo} - ${clause.category}",
                            "${clause.itemNo} ${clause.category}\n${clause.discussion}\nAction By: ${clause.actionBy} | Due: ${clause.dueDate}"
                        )
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_text),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun formatMomAsPlainText(mom: WeeklyMom): String = buildString {
    appendLine("MINUTES OF WEEKLY SITE PROGRESS MEETING")
    appendLine("Reference: ${mom.code} | ${mom.dateLabel}")
    appendLine("Subject: ${mom.title}")
    appendLine("Phase: ${mom.phase}")
    appendLine("Venue: ${mom.venue} | Chair: ${mom.chairperson}")
    appendLine("Progress Summary: ${mom.summary}")
    appendLine("Attendees: ${mom.attendees.joinToString(", ")}")
    appendLine("--------------------------------------------------")
    mom.items.forEach { it ->
        appendLine("${it.itemNo} [${it.category}] (${it.status})")
        appendLine(it.discussion)
        appendLine("Action By: ${it.actionBy} | Due: ${it.dueDate}")
        appendLine()
    }
}
