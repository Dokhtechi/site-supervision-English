package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.ui.theme.VibrantEmerald
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.VibrantPink
import com.example.ui.theme.VibrantSky
import com.example.ui.theme.VibrantViolet

private data class ServicePillar(
    val icon: ImageVector,
    val titleEn: String,
    val subtitleEn: String,
    val subtitleFa: String,
    val accent: Color
)

private val SITEENG_PILLARS = listOf(
    ServicePillar(
        icon = Icons.Rounded.RecordVoiceOver,
        titleEn = "Contractor Negotiations & Speaking",
        subtitleEn = "Practice multi-turn pushback & firm site English.",
        subtitleFa = "تمرین مکالمه واقعی کارگاه و مذاکره قاطع با پیمانکار",
        accent = VibrantViolet
    ),
    ServicePillar(
        icon = Icons.AutoMirrored.Rounded.FactCheck,
        titleEn = "IPC Auditing & Site Reports",
        subtitleEn = "Audit BOQ claims, deductions & daily/monthly reports.",
        subtitleFa = "بررسی صورت‌وضعیت (IPC)، کسورات و گزارش‌های روزانه و ماهانه",
        accent = VibrantSky
    ),
    ServicePillar(
        icon = Icons.Rounded.Description,
        titleEn = "54 MoMs, Formal Letters & NCRs",
        subtitleEn = "Draft NCRs, Site Instructions, Delay Notices & 54 weekly MoMs.",
        subtitleFa = "نگارش نامه‌های رسمی، دستور کار، NCR و ۵۴ صورتجلسه هفتگی",
        accent = VibrantOrange
    ),
    ServicePillar(
        icon = Icons.Rounded.School,
        titleEn = "1-Year Offline Vocab & Flashcards",
        subtitleEn = "336 civil terms, 240 key sentences & 7-category phrasebook.",
        subtitleFa = "دوره ۱ ساله لغات، جملات کلیدی، عبارات کارگاهی و فلش‌کارت آفلاین",
        accent = VibrantEmerald
    )
)

/**
 * Friendly, vibrant, dismissible "Start Here" onboarding card shown near the top of HomeScreen.
 * Every English and Persian word inside is selectable for instant offline translation, copy, and share.
 */
@Composable
fun StartHereWelcomeCard(
    onStartBeginnerScenario: () -> Unit,
    onOpenFieldQuick: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenFullGuide: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.8.dp, VibrantViolet.copy(alpha = 0.45f)),
        tonalElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_start_here_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            // Vibrant gradient top banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(VibrantIndigo, VibrantViolet, VibrantPink)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectableBlock(modifier = Modifier.weight(1f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "START HERE · راهنمای شروع سریع",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Welcome to SiteEng",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Your 100% offline English coach for site supervision — negotiate firmly, audit IPCs, draft NCRs/MoMs & master civil vocabulary.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Text(
                                text = "همراه ۱۰۰٪ آفلاین مهندس ناظر برای مکالمه کارگاهی، بررسی صورت‌وضعیت (IPC)، نگارش نامه و صورتجلسه و یادگیری لغات تخصصی.",
                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                color = Color(0xFFFFF3C4),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("dismiss_welcome_card_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hide welcome guide",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Visual Step 1 -> Step 2 -> Step 3 path (every word selectable)
                SelectableBlock {
                    Text(
                        text = "How to Start in 3 Simple Steps · شروع در ۳ گام ساده",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StepRowCard(
                        stepNumber = "1",
                        title = "Step 1 · Open Field Quick on site",
                        detail = "Instant 1-tap audio & copy replies for Hold Points, IPC deductions & pushback.",
                        detailFa = "گام ۱: پاسخ‌های فوری کارگاهی با تلفظ و کپی تک‌لمسی",
                        accentColor = VibrantOrange,
                        onClick = onOpenFieldQuick,
                        testTag = "start_here_step_1"
                    )
                    StepRowCard(
                        stepNumber = "2",
                        title = "Step 2 · Try a 2-min Beginner Scenario",
                        detail = "Practice replying to real contractor pushback with instant coaching.",
                        detailFa = "گام ۲: تمرین یک سناریوی واقعی مکالمه با بازخورد فوری",
                        accentColor = VibrantViolet,
                        onClick = onStartBeginnerScenario,
                        testTag = "start_here_step_2"
                    )
                    StepRowCard(
                        stepNumber = "3",
                        title = "Step 3 · Build a Daily Offline Habit",
                        detail = "Review 2 vocab terms + 1 key sentence in Learn & explore Docs/MoMs.",
                        detailFa = "گام ۳: مرور روزانه لغات، فلش‌کارت و صورتجلسات در Learn و Docs",
                        accentColor = VibrantEmerald,
                        onClick = onOpenLearn,
                        testTag = "start_here_step_3"
                    )
                }

                // Friendly primary actions + full guide link
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onStartBeginnerScenario,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VibrantViolet,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("start_here_beginner_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Start Guided Scenario", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenFullGuide,
                        border = BorderStroke(1.2.dp, VibrantSky),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("start_here_full_guide_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            tint = VibrantSky,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Full Guide", color = VibrantSky, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepRowCard(
    stepNumber: String,
    title: String,
    detail: String,
    detailFa: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = accentColor.copy(alpha = 0.09f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            SelectableBlock(modifier = Modifier.weight(1f)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = detailFa,
                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Reopenable "How It Works & Service Guide" bottom sheet with full word selection +
 * instant offline Persian translation built directly into the modal window!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowItWorksGuideSheet(
    isWelcomeCardHidden: Boolean,
    onDismiss: () -> Unit,
    onRestoreWelcomeCard: () -> Unit,
    onStartBeginnerScenario: () -> Unit,
    onOpenFieldQuick: () -> Unit,
    onOpenDocs: () -> Unit,
    onOpenLearn: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("how_it_works_sheet")
    ) {
        SelectionAwareSheetContent(
            onCopyText = onCopyText,
            onShareText = onShareText,
            onTranslateText = onTranslateText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Colorful header card inside guide sheet
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(VibrantIndigo, VibrantViolet, VibrantSky)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        SelectableBlock {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "How SiteEng Works",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "راهنمای کامل امکانات و نحوه شروع سریع (۱۰۰٪ آفلاین) · روی هر کلمه نگه دارید تا معنی فارسی ببینید!",
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                    color = Color(0xFFFFF3C4),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // What SiteEng helps you do on site
                SelectableBlock {
                    Text(
                        text = "What This App Helps You Do On Site",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SITEENG_PILLARS.forEach { pillar ->
                        Surface(
                            color = pillar.accent.copy(alpha = 0.09f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, pillar.accent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(pillar.accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = pillar.icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                SelectableBlock(modifier = Modifier.weight(1f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = pillar.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = pillar.subtitleEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = pillar.subtitleFa,
                                            style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                                            color = pillar.accent,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Step 1 -> Step 2 -> Step 3
                SelectableBlock {
                    Text(
                        text = "Step 1 → Step 2 → Step 3 Quick Start",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                StepRowCard(
                    stepNumber = "1",
                    title = "Step 1: Field Quick (Pocket Mode)",
                    detail = "Use when on site for Hold Points, Stop Work & IPC remarks with 1-tap audio.",
                    detailFa = "برای استفاده فوری در کارگاه با پخش صوت و کپی سریع",
                    accentColor = VibrantOrange,
                    onClick = {
                        onDismiss()
                        onOpenFieldQuick()
                    },
                    testTag = "guide_sheet_step_1"
                )
                StepRowCard(
                    stepNumber = "2",
                    title = "Step 2: Speak & Negotiate",
                    detail = "Run a guided beginner scenario to practice firm, diplomatic pushback.",
                    detailFa = "تمرین مکالمه و مذاکره مرحله‌به‌مرحله با پیمانکار",
                    accentColor = VibrantViolet,
                    onClick = {
                        onDismiss()
                        onStartBeginnerScenario()
                    },
                    testTag = "guide_sheet_step_2"
                )
                StepRowCard(
                    stepNumber = "3",
                    title = "Step 3: Docs & 1-Year Learn",
                    detail = "Draft formal letters/NCRs, review 54 weekly MoMs & study flashcards daily.",
                    detailFa = "نامه‌نگاری رسمی، ۵۴ صورتجلسه هفتگی و مطالعه روزانه لغات",
                    accentColor = VibrantEmerald,
                    onClick = {
                        onDismiss()
                        onOpenLearn()
                    },
                    testTag = "guide_sheet_step_3"
                )

                // Instant offline translation tip
                Surface(
                    color = VibrantEmerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, VibrantEmerald.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = VibrantEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        SelectableBlock(modifier = Modifier.weight(1f)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Pro Tip: Long-Press Any Word to Translate Offline",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "در هر جای برنامه (حتی همین راهنما!) روی هر کلمه یا جمله انگشت خود را نگه دارید تا منوی «کپی، اشتراک‌گذاری و ترجمه فوری آفلاین به فارسی» باز شود.",
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Bottom quick action buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onStartBeginnerScenario()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VibrantViolet,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("guide_sheet_start_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Try Beginner Scenario", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenDocs()
                        },
                        border = BorderStroke(1.2.dp, VibrantSky),
                        modifier = Modifier.testTag("guide_sheet_docs_btn")
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = VibrantSky, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Docs & MoMs", color = VibrantSky, maxLines = 1)
                    }
                }

                if (isWelcomeCardHidden) {
                    TextButton(
                        onClick = {
                            onRestoreWelcomeCard()
                            onDismiss()
                        },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("guide_sheet_restore_card_btn")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Show \"Start Here\" card on Home again")
                    }
                }
            }
        }
    }
}
