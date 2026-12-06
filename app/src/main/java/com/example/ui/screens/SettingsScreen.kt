package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.R
import com.example.data.local.UserPreferences
import com.example.ui.components.SelectableBlock
import com.example.util.MaleVoiceAccent
import kotlin.math.roundToInt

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
        title = "لغات تخصصی و فلش‌کارت دوره (تب Vocab ← بخش Vocab)",
        description = "هر روز ۲ تا ۳ لغت جدید را به ترتیب درس و جلسه (Lesson / Session) بخوانید؛ تلفظ صوتی انگلیسی را گوش دهید، عبارات ترکیبی (Collocations) را لمس کنید و در پایان با فلش‌کارت‌های زیر لیست مرور کنید و تیک «بلد شدم» بزنید."
    ),
    StudyStep(
        stepNumber = "۲",
        duration = "۶ دقیقه",
        title = "حفظ جملات کلیدی کارگاه (تب Vocab ← بخش Key Sentences)",
        description = "روزانه ۱ تا ۲ جمله کلیدی کارگاهی را با صدای طبیعی مردانه گوش دهید و با صدای بلند تکرار کنید. سپس با فلش‌کارت جمله‌ای (حالت فارسی به انگلیسی) خودتان را بسنجید تا جمله کامل ملکه ذهنتان شود."
    ),
    StudyStep(
        stepNumber = "۳",
        duration = "۷ دقیقه",
        title = "چالش سریع و مکالمه واقعی (تب Home و Roleplay)",
        description = "چالش کوتاه صفحه Home را بزنید و یک مرحله از سناریوهای شبیه‌ساز کارگاهی (Roleplay) را تمرین کنید. هر زمان اینترنت داشتید، در بخش «Live AI Tutor» موقعیت‌های واقعی پروژه را تمرین کنید تا نمره قاطعیت و اصلاح گرامر بگیرید."
    ),
    StudyStep(
        stepNumber = "۴",
        duration = "۵ دقیقه",
        title = "اسناد، چک‌لیست‌ها و عبارات دیپلماتیک (تب Docs و Phrases)",
        description = "هفته‌ای دو بار چک‌لیست صورت‌وضعیت (IPC) یا گزارش روزانه را مرور کنید، با فرم‌ساز نامه‌ها یک مکاتبه رسمی (NCR، SI، MoM یا اخطار تاخیر) بسازید و لحن «دیپلماتیک» در برابر «قاطع قراردادی» را در بخش Phrases مقایسه کنید."
    )
)

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    selectedVoiceAccent: MaleVoiceAccent,
    onSelectVoiceAccent: (MaleVoiceAccent) -> Unit,
    onTestVoice: () -> Unit,
    onBack: () -> Unit,
    onSetFontScale: (Float) -> Unit,
    onTogglePersianNotes: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    onToggleForceOffline: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val percentText = "${(preferences.fontScale * 100).roundToInt()}%"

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
                        text = "تنظیمات و راهنمای یادگیری",
                        style = MaterialTheme.typography.titleLarge.copy(
                            textDirection = TextDirection.Rtl
                        )
                    )
                    Text(
                        text = "Settings, Font Size & Persian Study Guide",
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
                // 1. Font Size Section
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

                // 2. Display & Mode Preferences
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Translate,
                        title = "تنظیمات نمایش و مطالعه",
                        subtitle = "شخصی‌سازی محیط برنامه متناسب با شرایط کارگاه یا مطالعه روزانه"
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
                            icon = Icons.Rounded.DarkMode,
                            title = "حالت شب (تیره)",
                            subtitle = "مناسب مطالعه در نور کم و صرفه‌جویی در باتری",
                            checked = preferences.darkThemeEnabled,
                            onCheckedChange = { onToggleDarkTheme() },
                            testTag = "settings_dark_switch"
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

                // 2.5 Natural Male Voice & Accent Settings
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
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("پخش نمونه صدای مردانه کارگاهی")
                        }
                    }
                }

                // 3. Fluent Persian User Guide & Daily Study Plan
                item {
                    SelectableBlock {
                        SettingsSectionCard(
                            icon = Icons.Rounded.MenuBook,
                            title = "راهنمای استفاده از برنامه و نقشه راه ۱ ساله",
                            subtitle = "چطور با SiteEng در یک دوره ۱ ساله منظم به زبان انگلیسی کارگاهی مسلط شویم؟"
                        ) {
                        Text(
                            text = "این برنامه ویژه مهندسان ناظر و مقیم (Resident / Site Supervision Engineer) با سطح زبان متوسط طراحی شده است و کل محتوای آموزشی آن به صورت ۱۰۰٪ آفلاین درون گوشی ذخیره شده تا در کارگاه، سفر یا بدون اینترنت همیشه همراه شما باشد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(8.dp))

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
                                    text = "این دوره شامل ۳۳۶ واژه تخصصی عمرانی (به‌همراه بیش از ۱۰۰۰ عبارت ترکیبی و مثال)، ۲۴۰ جمله کلیدی و کاربردی کارگاه با تلفظ صوتی عادی و آهسته، فلش‌کارت لغت و جمله، و سناریوهای مکالمه واقعی است:",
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

                        // 6 tabs overview
                        GuideBulletBox(
                            title = "آشنایی سریع با ۶ بخش اصلی برنامه:",
                            lines = listOf(
                                "• خانه (Home): نمایش تمرکز روزانه، آمار پیشرفت ذخیره شده روی گوشی، دسترسی سریع به دوره ۱ ساله و یک تمرین ۲ دقیقه‌ای.",
                                "• دوره لغات و جملات (Vocab): شامل دو بخش «لغات دوره (۳۳۶ واژه)» با معنی فارسی زیر هر عبارت ترکیبی و «جملات کلیدی کارگاه (۲۴۰ جمله)» مرتب‌شده به ترتیب ماه، درس و جلسه، به‌همراه فلش‌کارت تمرینی در زیر هر بخش.",
                                "• صورتجلسات هفتگی (MoMs): آرشیو کامل ۵۴ صورتجلسه واقعی و تخصصی کارگاهی (از هفته ۱ تجهیز کارگاه تا هفته ۵۴ تحویل قطعی) به زبان اصلی انگلیسی برای ایده‌گرفتن در نگارش صورتجلسات واقعی.",
                                "• مکالمه و شبیه‌ساز (Speak): سناریوهای چندمرحله‌ای آفلاین (بتن‌ریزی، اختلاف IPC، تاخیر برنامه، تراکم خاک، ایمنی گودبرداری) + بخش معلم هوشمند آنلاین (Live AI Tutor).",
                                "• اسناد و مکاتبات (Docs): چک‌لیست‌های تیک‌زدنی صورت‌وضعیت (IPC) و گزارش روزانه، فرم‌ساز نامه‌های رسمی (NCR، SI، MoM، اخطار تاخیر) و جملات مذاکره.",
                                "• عبارات کارگاهی (Phrases): بانک عبارات و اصطلاحات سریع در ۷ دسته عمرانی با مقایسه لحن «محترمانه» در برابر «قاطع قراردادی».",
                                "• قابلیت انتخاب متن در کل برنامه: در هر جای برنامه روی هر کلمه یا جمله انگشت خود را نگه دارید تا بلافاصله منوی «کپی، اشتراک‌گذاری و ترجمه فوری به فارسی» باز شود."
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
                                        text = "همه تمرین‌های اصلی، فرهنگ لغت، چک‌لیست‌ها، قالب نامه‌ها و تلفظ صوتی کاملاً آفلاین کار می‌کنند؛ بنابراین در مسیر رفت‌وآمد یا داخل کارگاه هم بدون اینترنت تمرین کنید. سعی کنید هر جمله مدل را حداقل ۲ بار با صدای بلند تکرار کنید تا در جلسات واقعی بدون مکث صحبت کنید.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                // 4. About & Creator Info Card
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
                                            text = "V.1.0",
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
