package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.SiteEngBackupPayload
import com.example.data.local.UserPreferences
import com.example.ui.AppDataState
import com.example.ui.BackupUiState
import com.example.ui.components.SelectableBlock
import com.example.util.MaleVoiceAccent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val GITHUB_REPO_URL = "https://github.com/Dokhtechi/site-supervision-English"
private const val GITHUB_RELEASES_URL = "https://github.com/Dokhtechi/site-supervision-English/releases"

private data class FontPreset(val label: String, val scale: Float)

private val FONT_PRESETS = listOf(
    FontPreset("کوچک", 0.85f),
    FontPreset("معمولی", 1.0f),
    FontPreset("بزرگ", 1.15f),
    FontPreset("خیلی بزرگ", 1.30f)
)

private data class StudyStep(
    val stepNumber: String,
    val duration: String,
    val title: String,
    val description: String
)

private val DAILY_STUDY_PLAN = listOf(
    StudyStep(
        stepNumber = "۱",
        duration = "۷ دقیقه",
        title = "لغات تخصصی و فلش‌کارت دوره (تب Learn ← بخش Vocab)",
        description = "هر روز ۲ تا ۳ لغت جدید را به ترتیب درس و جلسه (Lesson / Session) بخوانید؛ تلفظ صوتی انگلیسی را گوش دهید، عبارات ترکیبی (Collocations) را لمس کنید و در پایان با فلش‌کارت‌های زیر لیست مرور کنید و تیک «بلد شدم» بزنید."
    ),
    StudyStep(
        stepNumber = "۲",
        duration = "۶ دقیقه",
        title = "حفظ جملات کلیدی کارگاه (تب Learn ← بخش Sentences)",
        description = "روزانه ۱ تا ۲ جمله کلیدی کارگاهی را با صدای طبیعی مردانه گوش دهید و با صدای بلند تکرار کنید. سپس با فلش‌کارت جمله‌ای (حالت فارسی به انگلیسی) خودتان را بسنجید تا جمله کامل ملکه ذهنتان شود."
    ),
    StudyStep(
        stepNumber = "۳",
        duration = "۷ دقیقه",
        title = "مکالمه واقعی و مذاکره با پیمانکار (تب Speak و Field Quick)",
        description = "یک مرحله از سناریوهای مذاکره کارگاهی (Negotiation Sim) یا شبیه‌ساز مکالمه را تمرین کنید و در کارگاه برای پاسخ‌های فوری از تب Field Quick استفاده کنید. هر زمان اینترنت داشتید، با Live AI Tutor تمرین آزاد انجام دهید."
    ),
    StudyStep(
        stepNumber = "۴",
        duration = "۵ دقیقه",
        title = "صورت‌وضعیت، نامه‌ها و ۵۴ صورتجلسه (تب Docs و Phrases)",
        description = "هفته‌ای دو بار پرونده‌های بررسی صورت‌وضعیت (IPC Lab)، چک‌لیست‌ها یا نمونه‌های ۵۴ صورتجلسه هفتگی (54 MoMs) را مرور کنید و با Letter Builder یک مکاتبه رسمی (NCR، SI، اخطار تاخیر) بسازید."
    )
)

@Composable
fun SettingsScreen(
    appData: AppDataState,
    selectedVoiceAccent: MaleVoiceAccent,
    backupUiState: BackupUiState,
    pendingRestorePayload: SiteEngBackupPayload?,
    suggestedBackupFilename: String,
    onSelectVoiceAccent: (MaleVoiceAccent) -> Unit,
    onTestVoice: () -> Unit,
    onBack: () -> Unit,
    onSetFontScale: (Float) -> Unit,
    onTogglePersianNotes: () -> Unit,
    onToggleForceOffline: () -> Unit,
    onOpenHowItWorks: () -> Unit,
    onExportBackupUri: (android.net.Uri) -> Unit,
    onInspectBackupUri: (android.net.Uri) -> Unit,
    onConfirmRestore: () -> Unit,
    onCancelRestore: () -> Unit,
    onClearBackupStatus: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val preferences: UserPreferences = appData.preferences
    val percentText = "${(preferences.fontScale * 100).roundToInt()}%"

    // Zero-permission Android Storage Access Framework launchers for Backup Export & Import
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onExportBackupUri(uri)
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onInspectBackupUri(uri)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_navigate_back)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تنظیمات، پشتیبان‌گیری و راهنما",
                        style = MaterialTheme.typography.titleLarge.copy(
                            textDirection = TextDirection.Rtl
                        )
                    )
                    Text(
                        text = "Settings, Backup & Restore, GitHub Updates & Guide",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Backup & Restore Progress, Learning & Saved Items
                item {
                    BackupRestoreSectionCard(
                        appData = appData,
                        backupUiState = backupUiState,
                        onExportClick = { exportBackupLauncher.launch(suggestedBackupFilename) },
                        onImportClick = {
                            importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onDismissStatus = onClearBackupStatus
                    )
                }

                // 2. GitHub Repository & Updates Section
                item {
                    GitHubUpdatesSectionCard(
                        onOpenReleases = { onOpenUrl(GITHUB_RELEASES_URL) },
                        onOpenRepository = { onOpenUrl(GITHUB_REPO_URL) },
                        onCopyRepoUrl = { onCopyText("GitHub Repository", GITHUB_REPO_URL) }
                    )
                }

                // 3. Font Size Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.FormatSize,
                        title = "اندازه فونت برنامه",
                        subtitle = "متن‌های انگلیسی و فارسی کل برنامه را متناسب با راحتی چشم خود بزرگ یا کوچک کنید."
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = {
                                    onSetFontScale((preferences.fontScale - 0.05f).coerceAtLeast(0.85f))
                                },
                                modifier = Modifier.testTag("font_size_decrease_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TextDecrease,
                                    contentDescription = "کوچک کردن فونت",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            Slider(
                                value = preferences.fontScale,
                                onValueChange = onSetFontScale,
                                valueRange = 0.85f..1.35f,
                                steps = 9,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("font_size_slider")
                            )

                            IconButton(
                                onClick = {
                                    onSetFontScale((preferences.fontScale + 0.05f).coerceAtMost(1.35f))
                                },
                                modifier = Modifier.testTag("font_size_increase_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TextIncrease,
                                    contentDescription = "بزرگ کردن فونت",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "مقیاس فعلی متن:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = percentText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FONT_PRESETS.forEach { preset ->
                                val isSelected = kotlin.math.abs(preferences.fontScale - preset.scale) < 0.04f
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSetFontScale(preset.scale) },
                                    label = {
                                        Text(
                                            text = preset.label,
                                            maxLines = 1
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("font_preset_${(preset.scale * 100).roundToInt()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Live preview box
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "پیش‌نمایش زنده فونت:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Pre-pour rebar inspection is a mandatory Hold Point under the ITP.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDirection = TextDirection.Ltr
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "بازرسی آرماتور پیش از بتن‌ریزی یک نقطه توقف الزامی در برنامه کنترل کیفیت است.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 4. Display & Mode Preferences (Dark/Light Mode toggle intentionally lives in Home TopAppBar)
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Translate,
                        title = "تنظیمات مطالعه و حالت آفلاین",
                        subtitle = "شخصی‌سازی محیط مطالعه روزانه (تغییر تم شب/روز از آیکون بالای صفحه اصلی انجام می‌شود)"
                    ) {
                        SettingsSwitchRow(
                            icon = Icons.Rounded.Translate,
                            title = "نمایش نکات و راهنمای فارسی",
                            subtitle = "نمایش توضیح کاربردی فارسی در کنار عبارات و تمرین‌ها",
                            checked = preferences.showPersianNotes,
                            onCheckedChange = { onTogglePersianNotes() },
                            testTag = "settings_persian_switch"
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        SettingsSwitchRow(
                            icon = Icons.Rounded.CloudOff,
                            title = "قفل روی حالت آفلاین",
                            subtitle = "استفاده کامل از بانک اطلاعاتی داخلی بدون مصرف اینترنت",
                            checked = preferences.forceOfflineMode,
                            onCheckedChange = { onToggleForceOffline() },
                            testTag = "settings_offline_switch"
                        )
                    }
                }

                // 5. Natural Male Voice & Accent Settings
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.RecordVoiceOver,
                        title = "صدای گوینده انگلیسی (مردانه و طبیعی)",
                        subtitle = "انتخاب لهجه طبیعی مردانه با مکث و لحن روان مهندسی (آفلاین)"
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MaleVoiceAccent.entries.forEach { accent ->
                                FilterChip(
                                    selected = selectedVoiceAccent == accent,
                                    onClick = { onSelectVoiceAccent(accent) },
                                    label = { Text(accent.labelFa, maxLines = 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_accent_${accent.name.lowercase()}")
                                )
                            }
                        }
                        FilledTonalButton(
                            onClick = onTestVoice,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_male_voice_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پخش نمونه صدای مردانه کارگاهی")
                        }
                    }
                }

                // 6. Fluent Persian User Guide & Daily Study Plan
                item {
                    SelectableBlock {
                        SettingsSectionCard(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = "راهنمای استفاده از برنامه و نقشه راه ۱ ساله",
                            subtitle = "چطور با SiteEng در یک دوره ۱ ساله منظم به زبان انگلیسی کارگاهی مسلط شویم؟"
                        ) {
                            Text(
                                text = "این برنامه ویژه مهندسان ناظر و مقیم (Resident / Site Supervision Engineer) با سطح زبان متوسط طراحی شده است و کل محتوای آموزشی آن به صورت ۱۰۰٪ آفلاین درون گوشی ذخیره شده تا در کارگاه، سفر یا بدون اینترنت همیشه همراه شما باشد.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            FilledTonalButton(
                                onClick = onOpenHowItWorks,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_open_quick_guide_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("نمایش راهنمای سریع شروع (How It Works)")
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Course Duration & 1-Year Roadmap Highlight Box
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "مدت زمان دوره: ۱ سال کامل (۱۲ ماه · ۴۸ درس هفتگی · ۱۴۴ جلسه)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "این دوره شامل ۳۳۶ واژه تخصصی عمرانی (به‌همراه بیش از ۱۰۰۰ عبارت ترکیبی و مثال)، ۲۴۰ جمله کلیدی و کاربردی کارگاه با تلفظ صوتی، فلش‌کارت لغت و جمله، و سناریوهای مکالمه واقعی است:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "• ماه ۱ تا ۳ (درس ۱ تا ۱۲): تجهیز کارگاه، نقشه‌برداری، عملیات خاکی و فونداسیون\n" +
                                            "• ماه ۴ تا ۶ (درس ۱۳ تا ۲۴): بتن‌ریزی، آرماتوربندی، قالب‌بندی، اسکلت فلزی، پل و آسفالت\n" +
                                            "• ماه ۷ تا ۹ (درس ۲۵ تا ۳۶): تأسیسات زیرزمینی، کنترل کیفیت (QA/QC و NCR) و ایمنی (HSE)\n" +
                                            "• ماه ۱۰ تا ۱۲ (درس ۳۷ تا ۴۸): گزارش پیشرفت، جلسات کارگاهی، صورت‌وضعیت (IPC)، ادعاها، مکاتبات و تحویل پروژه",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // 5 clean bottom tabs overview
                            GuideBulletBox(
                                title = "آشنایی سریع با ۵ تب اصلی برنامه:",
                                lines = listOf(
                                    "• خانه (Home): راهنمای شروع سریع، دسترسی فوری به Field Quick، مرور موارد نشان‌شده، آمار پیشرفت و چالش ۲ دقیقه‌ای.",
                                    "• پاسخ فوری کارگاه (Field Quick): ۲۰ عبارت آماده و قاطع برای توقف کار (Hold Point)، کسورات IPC، مصوبات جلسه و پاسخ به پیمانکار با کپی، پخش صوت و نشان‌گذاری تک‌لمسی.",
                                    "• مکالمه و مذاکره (Speak): شبیه‌ساز ۸ مذاکره حساس با پیمانکار، تمرین‌های چندمرحله‌ای آفلاین و معلم هوشمند آنلاین (Live AI Tutor).",
                                    "• اسناد و صورتجلسات (Docs): آزمایشگاه بررسی صورت‌وضعیت (IPC Lab)، فرم‌ساز نامه‌های هوشمند (Letters)، آرشیو ۵۴ صورتجلسه هفتگی کارگاه (54 MoMs)، برگه تقلب شخصی (Cheat-Sheet) و چک‌لیست‌ها.",
                                    "• آموزش و لغات (Learn): شامل دوره ۱ ساله لغات (۳۳۶ واژه)، جملات کلیدی کارگاه (۲۴۰ جمله) به‌همراه فلش‌کارت، و بانک عبارات کارگاهی (Phrases) در ۷ دسته عمرانی.",
                                    "• قابلیت انتخاب متن در کل برنامه: روی هر کلمه یا جمله انگشت خود را نگه دارید تا منوی «کپی، اشتراک‌گذاری و ترجمه فوری آفلاین به فارسی» باز شود."
                                )
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "برنامه یادگیری پیشنهادی روزانه (۲۵ دقیقه در روز برای تسلط کامل در ۱ سال)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                DAILY_STUDY_PLAN.forEach { step ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = step.stepNumber,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = step.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                                        shape = RoundedCornerShape(6.dp)
                                                    ) {
                                                        Text(
                                                            text = step.duration,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = step.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Offline vs Online tip
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "نکته طلایی برای پیشرفت سریع:",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Text(
                                            text = "همه تمرین‌های اصلی، فرهنگ لغت، چک‌لیست‌ها، قالب نامه‌ها و تلفظ صوتی کاملاً آفلاین کار می‌کنند؛ بنابراین در مسیر رفت‌وآمد یا داخل کارگاه هم بدون اینترنت تمرین کنید. هر هفته یک نسخه پشتیبان بگیرید تا پیشرفتتان همیشه امن بماند.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. About & Creator Info Card
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Info,
                        title = "درباره برنامه",
                        subtitle = "مشخصات نسخه و سازنده"
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_creator_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "سازنده برنامه:",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "محمد عظیمی",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "نسخه برنامه:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "V.${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Restore confirmation preview dialog so user reviews backup contents before replacing local data
    if (pendingRestorePayload != null) {
        RestoreBackupConfirmDialog(
            payload = pendingRestorePayload,
            onConfirm = onConfirmRestore,
            onDismiss = onCancelRestore
        )
    }
}

@Composable
private fun BackupRestoreSectionCard(
    appData: AppDataState,
    backupUiState: BackupUiState,
    onExportClick: () -> Unit,
    onImportClick: () -> Unit,
    onDismissStatus: () -> Unit
) {
    val isBusy = backupUiState is BackupUiState.Busy
    val masteredTotal = appData.masteredVocabIds.size + appData.masteredSentenceIds.size

    SettingsSectionCard(
        icon = Icons.Rounded.Backup,
        title = "پشتیبان‌گیری و بازیابی پیشرفت (Backup & Restore)",
        subtitle = "ذخیره فایل JSON از پیشرفت یادگیری، سناریوهای تکمیل‌شده، لغات، نشان‌شده‌ها و نامه‌های ذخیره‌شده برای انتقال به گوشی جدید یا پس از نصب مجدد"
    ) {
        // Current stored data summary box
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "اطلاعات فعلی ذخیره شده روی گوشی شما:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "• ${appData.completedScenarios.size} سناریو و پرونده IPC تکمیل‌شده · ${appData.completedDrillIds.size} تمرین سریع\n" +
                        "• $masteredTotal لغت و جمله مسلط‌شده · ${appData.bookmarkedPhraseIds.size} عبارت نشان‌شده\n" +
                        "• ${appData.savedDocuments.size} نامه و یادداشت شخصی · استریک ${appData.preferences.studyStreakDays} روزه",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Action Buttons (Export & Restore via zero-permission Android SAF)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onExportClick,
                enabled = !isBusy,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_export_backup_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("ذخیره پشتیبان", maxLines = 1)
            }
            OutlinedButton(
                onClick = onImportClick,
                enabled = !isBusy,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("settings_import_backup_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("بازیابی فایل", maxLines = 1)
            }
        }

        // Clear inline feedback for Busy / Success / Error
        when (backupUiState) {
            BackupUiState.Idle -> Unit
            is BackupUiState.Busy -> {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = backupUiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            is BackupUiState.Success -> {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_status_success")
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = backupUiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissStatus,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close notice",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            is BackupUiState.Error -> {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_status_error")
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = backupUiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissStatus,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close error",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GitHubUpdatesSectionCard(
    onOpenReleases: () -> Unit,
    onOpenRepository: () -> Unit,
    onCopyRepoUrl: () -> Unit
) {
    SettingsSectionCard(
        icon = Icons.Rounded.SystemUpdate,
        title = "گیت‌هاب و بروزرسانی برنامه (GitHub & Updates)",
        subtitle = "بررسی و دانلود نسخه‌های جدید APK از صفحه رسمی مخزن در GitHub"
    ) {
        // Installed Version Row
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "نسخه نصب‌شده فعلی:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = GITHUB_REPO_URL,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onCopyRepoUrl,
                        modifier = Modifier
                            .size(34.dp)
                            .testTag("settings_copy_github_url_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy GitHub URL",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Open Releases & Repository Buttons
        Button(
            onClick = onOpenReleases,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_github_releases_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("بررسی و دانلود نسخه جدید (GitHub Releases)")
        }

        OutlinedButton(
            onClick = onOpenRepository,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_github_repo_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("باز کردن صفحه مخزن در GitHub")
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun RestoreBackupConfirmDialog(
    payload: SiteEngBackupPayload,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val dateLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(payload.exportedAt))

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        AlertDialog(
            onDismissRequest = onDismiss,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Restore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "تایید بازیابی فایل پشتیبان",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "فایل پشتیبان معتبر است و شامل اطلاعات زیر می‌باشد. با تایید، پیشرفت فعلی با این نسخه جایگزین می‌شود:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "• تاریخ پشتیبان: $dateLabel (نسخه ${payload.appVersion})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• سناریوها و پرونده‌های IPC: ${payload.completedScenarios.size} مورد",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• لغات و جملات مسلط‌شده: ${payload.totalMasteredCount} مورد",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• عبارات نشان‌شده (Bookmarks): ${payload.bookmarkedPhrases.size} مورد",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• نامه‌ها و یادداشت‌های شخصی: ${payload.savedDocuments.size} سند",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "• استریک مطالعه: ${payload.preferences.studyStreakDays} روز",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.testTag("confirm_restore_backup_btn")
                ) {
                    Text("بازیابی و جایگزینی")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cancel_restore_backup_btn")
                ) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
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
        Spacer(modifier = Modifier.width(4.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun GuideBulletBox(
    title: String,
    lines: List<String>
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            lines.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
