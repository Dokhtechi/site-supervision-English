package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TaskAlt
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.SelectableBlock
import com.example.ui.theme.BlueprintNavy
import com.example.ui.theme.SafetyAmberBright

enum class FieldQuickCategory(
    val shortLabel: String,
    val sectionTitle: String,
    val subtitle: String,
    val icon: ImageVector
) {
    HOLD_STOP_WORK(
        shortLabel = "Hold / Stop Work",
        sectionTitle = "Hold Point & Stop Work Enforcement",
        subtitle = "Block uninspected pours, HSE breaches, and superseded drawings immediately.",
        icon = Icons.Rounded.PanTool
    ),
    IPC_DEDUCTIONS(
        shortLabel = "IPC Deductions",
        sectionTitle = "IPC Quantity Deduction & Non-Conforming Work Remarks",
        subtitle = "Audit-defensible payment remarks for overclaims, failed tests, and unapproved VOs.",
        icon = Icons.AutoMirrored.Rounded.ReceiptLong
    ),
    MOM_ACTIONS(
        shortLabel = "MoM Actions",
        sectionTitle = "Site Meeting (MoM) Action Items & Deadlines",
        subtitle = "Record clear owners, hard deadlines, recovery programs, and without-prejudice clauses.",
        icon = Icons.Rounded.TaskAlt
    ),
    PUSHBACK(
        shortLabel = "Pushback",
        sectionTitle = "Firm Contractual Pushback (Claims & Shortcuts)",
        subtitle = "Reject verbal clearances, material substitutions, and inflated claims calmly.",
        icon = Icons.Rounded.Gavel
    )
}

data class FieldQuickItem(
    val id: String,
    val category: FieldQuickCategory,
    val situation: String,
    val clauseTag: String,
    val englishScript: String,
    val persianContext: String
)

object FieldQuickCatalog {
    val items: List<FieldQuickItem> = listOf(
        // 1. Hold Point / Stop Work Enforcement
        FieldQuickItem(
            id = "fp_hold_1",
            category = FieldQuickCategory.HOLD_STOP_WORK,
            situation = "Block Concrete Pour Without WIR Sign-Off",
            clauseTag = "ITP Hold Point",
            englishScript = "Hold all concrete placement immediately. This pour is a mandatory ITP Hold Point and cannot proceed until rebar cover, formwork alignment, and the signed WIR are cleared in writing.",
            persianContext = "توقف فوری بتن‌ریزی: بتن‌ریزی نقطه توقف الزامی ITP است و بدون تایید کتبی کاور آرماتور، قالب‌بندی و امضای WIR مجاز نیست."
        ),
        FieldQuickItem(
            id = "fp_hold_2",
            category = FieldQuickCategory.HOLD_STOP_WORK,
            situation = "Immediate HSE Stop Work Order",
            clauseTag = "HSE Zero-Tolerance",
            englishScript = "Stop work in this zone right now. Working at height without certified full-body harnesses and guardrails is a critical safety breach. Work resumes only after HSE verification.",
            persianContext = "دستور توقف فوری ایمنی (Stop Work): کار در ارتفاع بدون هارنس استاندارد و حفاظ نقض بحرانی ایمنی است و تنها پس از تایید HSE ازسرگرفته می‌شود."
        ),
        FieldQuickItem(
            id = "fp_hold_3",
            category = FieldQuickCategory.HOLD_STOP_WORK,
            situation = "Unapproved Drawing Revision on Site",
            clauseTag = "IFC Drawing Control",
            englishScript = "Please suspend installation on this elevation. Your crew is working off Revision 0, which has been superseded. Only stamped IFC Revision 2 drawings are valid for construction.",
            persianContext = "توقف اجرا به دلیل نقشه منسوخ‌شده: اکیپ با ویرایش قدیمی کار می‌کند؛ تنها نقشه‌های ممهور به مهر IFC آخرین ویرایش معتبرند."
        ),
        FieldQuickItem(
            id = "fp_hold_4",
            category = FieldQuickCategory.HOLD_STOP_WORK,
            situation = "Reject Out-of-Spec Concrete Slump / Water Addition",
            clauseTag = "QA/QC Spec Limit",
            englishScript = "This transit mixer is rejected on site. Measured slump exceeds the approved mix tolerance, and adding water on site is strictly prohibited. Please record the batch ticket and return the truck.",
            persianContext = "رد میکسر بتن در کارگاه: اسلامپ بیش از حد مجاز طرح اختلاط است و افزودن آب در کارگاه اکیداً ممنوع است؛ شماره بچ ثبت و میکسر مرجوع شود."
        ),
        FieldQuickItem(
            id = "fp_hold_5",
            category = FieldQuickCategory.HOLD_STOP_WORK,
            situation = "Hold Backfilling Before Compaction & Survey Check",
            clauseTag = "Cl. 7.3 Inspection",
            englishScript = "Do not place the next backfill lift yet. We must witness the field density test (FDT) and verify 95% MDD compaction before covering this layer.",
            persianContext = "توقف خاکریزی لایه بعدی تا انجام آزمایش تراکم درجا (FDT) و احراز ۹۵٪ حداکثر چگالی خشک (MDD) پیش از پوشاندن لایه."
        ),

        // 2. IPC Quantity Deduction & Non-Conforming Work Remarks
        FieldQuickItem(
            id = "fp_ipc_1",
            category = FieldQuickCategory.IPC_DEDUCTIONS,
            situation = "Deduct Unverified BOQ Quantities",
            clauseTag = "FIDIC Cl. 14.6",
            englishScript = "Claimed quantity is reduced to the jointly measured figure only. The balance is withheld pending signed survey backup sheets and approved as-built cross-sections.",
            persianContext = "کسر مقادیر تاییدنشده در صورت‌وضعیت: تنها مقدار برداشت مشترک تایید می‌شود و مابقی تا ارائه شیت‌های نقشه‌برداری امضاشده و مقاطع ازبیلت معلق می‌ماند."
        ),
        FieldQuickItem(
            id = "fp_ipc_2",
            category = FieldQuickCategory.IPC_DEDUCTIONS,
            situation = "Withhold Payment for Failed Cube / Open NCR",
            clauseTag = "NCR Holdback",
            englishScript = "Payment for this structural concrete item is withheld in full due to failed 28-day compressive strength results under open NCR. Certification will only follow approved rectification.",
            persianContext = "نگه‌داشت کامل پرداخت بتن سازه‌ای به دلیل رد شدن مقاومت ۲۸ روزه و باز بودن NCR؛ تایید پرداخت منوط به اصلاح تاییدشده است."
        ),
        FieldQuickItem(
            id = "fp_ipc_3",
            category = FieldQuickCategory.IPC_DEDUCTIONS,
            situation = "Exclude Unapproved Variation Order (VO)",
            clauseTag = "FIDIC Cl. 13.1",
            englishScript = "This claimed extra item is excluded from the current IPC. No written Engineer's Variation Instruction or approved rate build-up exists to support interim certification.",
            persianContext = "حذف آیتم کار اضافه از صورت‌وضعیت: به دلیل نبود دستور تغییر کتبی مهندس مشاور و آنالیز بهای مصوب، امکان تایید موقت وجود ندارد."
        ),
        FieldQuickItem(
            id = "fp_ipc_4",
            category = FieldQuickCategory.IPC_DEDUCTIONS,
            situation = "Defer Material on Site (MOS) Without Backup",
            clauseTag = "MOS Verification",
            englishScript = "Material on Site claim is deferred until original delivery notes, mill test certificates, proof of ownership, and compliant covered storage are verified by the Resident Engineer.",
            persianContext = "تعویق پرداخت مصالح پای کار (MOS) تا زمان بررسی بارنامه‌های اصل، گواهی آزمون کارخانه، سند مالکیت و انبارداری استاندارد."
        ),
        FieldQuickItem(
            id = "fp_ipc_5",
            category = FieldQuickCategory.IPC_DEDUCTIONS,
            situation = "Apply Pro-Rata Deduction for Incomplete Finishing",
            clauseTag = "Partial Completion",
            englishScript = "Item is certified at 75% pro-rata only. The remaining 25% is retained until joint sealing, curing verification, and snag rectification are completed and signed off.",
            persianContext = "تایید درصدی (۷۵٪) آیتم ناقص و نگه‌داشت ۲۵٪ باقیمانده تا تکمیل درزگیری، عمل‌آوری و رفع ایرادات (Snag List)."
        ),

        // 3. Site Meeting (MoM) Action Items & Deadlines
        FieldQuickItem(
            id = "fp_mom_1",
            category = FieldQuickCategory.MOM_ACTIONS,
            situation = "Assign Clear Owner & Hard Deadline",
            clauseTag = "MoM Action Item",
            englishScript = "Action recorded: Contractor's Construction Manager to submit the revised two-week look-ahead and rebar shop drawing schedule by Thursday 14:00 without fail.",
            persianContext = "ثبت دقیق اقدام در صورتجلسه: تعیین شخص مسئول (مدیر اجرا) و ضرب‌الاجل قطعی (پنج‌شنبه ساعت ۱۴) برای ارائه برنامه دوهفته‌ای و شاپ دراوینگ."
        ),
        FieldQuickItem(
            id = "fp_mom_2",
            category = FieldQuickCategory.MOM_ACTIONS,
            situation = "Record Recovery Program Directive",
            clauseTag = "FIDIC Cl. 8.6",
            englishScript = "Noted for the minutes: Current progress shows a 12-day slippage on the critical path. Contractor shall submit a resource-loaded Recovery Program within 7 days at no additional cost.",
            persianContext = "ثبت تاخیر مسیر بحرانی در صورتجلسه: الزام پیمانکار به ارائه برنامه جبرانی مبتنی بر منابع ظرف ۷ روز بدون تحمیل هزینه اضافی به کارفرما."
        ),
        FieldQuickItem(
            id = "fp_mom_3",
            category = FieldQuickCategory.MOM_ACTIONS,
            situation = "Minute Open NCR Closeout Requirement",
            clauseTag = "QA/QC Tracking",
            englishScript = "Agreed in meeting: All overdue NCRs older than 14 days must be closed with photographic evidence and signed Engineer verification before the next monthly IPC submission.",
            persianContext = "مصوبه جلسه: تمام NCRهای بیش از ۱۴ روز باید پیش از ارسال صورت‌وضعیت ماه آینده با مستندات عکس و تایید ناظر بسته شوند."
        ),
        FieldQuickItem(
            id = "fp_mom_4",
            category = FieldQuickCategory.MOM_ACTIONS,
            situation = "Record EOT Discussion Without Prejudice",
            clauseTag = "Without Prejudice",
            englishScript = "For the record, today's technical discussion is strictly without prejudice to the Contract. Any EOT entitlement will be assessed solely upon timely formal notice and contemporaneous records.",
            persianContext = "ثبت شرط «بدون خدشه به حقوق قراردادی»: بررسی فنی امروز هیچ تعهدی برای تمدید مدت ایجاد نمی‌کند و ملاک فقط اخطار به‌موقع و مستندات هم‌زمان است."
        ),
        FieldQuickItem(
            id = "fp_mom_5",
            category = FieldQuickCategory.MOM_ACTIONS,
            situation = "Closeout Window for MoM Objections",
            clauseTag = "MoM Binding Notice",
            englishScript = "These minutes will be issued today and deemed accurate and binding unless written factual comments are submitted by the Contractor within 48 hours of receipt.",
            persianContext = "اعلام مهلت ۴۸ ساعته اعتراض به صورتجلسه: در صورت عدم ارسال اصلاحیه کتبی و مستند ظرف ۴۸ ساعت، مفاد صورتجلسه قطعی و لازم‌الاجرا تلقی می‌شود."
        ),

        // 4. Firm Contractual Pushback (Claims & Shortcuts)
        FieldQuickItem(
            id = "fp_push_1",
            category = FieldQuickCategory.PUSHBACK,
            situation = "Refuse Verbal Clearance / Demand Formal Submittal",
            clauseTag = "Cl. 3.3 Written Form",
            englishScript = "I appreciate the schedule pressure, however verbal clearances have no contractual standing. Please submit the formal request with supporting calculations so we can review it promptly.",
            persianContext = "رد محترمانه ولی قاطع توافق شفاهی: فشار زمان‌بندی درک می‌شود اما تاییدیه شفاهی وجاهت قراردادی ندارد؛ درخواست رسمی با محاسبات ارسال شود."
        ),
        FieldQuickItem(
            id = "fp_push_2",
            category = FieldQuickCategory.PUSHBACK,
            situation = "Reject Unapproved Cheaper Material Substitution",
            clauseTag = "Approved Vendor List",
            englishScript = "We cannot accept an unapproved alternative on site. If you propose an equivalent brand, submit a full Material Submittal with third-party test compliance before procurement.",
            persianContext = "مخالفت با تعویض مصالح ارزان‌تر: کالای خارج از لیست مصوب پذیرفته نیست؛ برای برند معادل باید سابمیتال کامل با تاییدیه آزمایشگاه مستقل پیش از خرید ارائه شود."
        ),
        FieldQuickItem(
            id = "fp_push_3",
            category = FieldQuickCategory.PUSHBACK,
            situation = "Challenge 'Only Cosmetic Defect' Excuse",
            clauseTag = "Durability & Cover",
            englishScript = "Honeycombing over reinforcement is a durability and cover defect, not cosmetic. Please chip back to sound concrete and submit an approved non-shrink repair mortar method statement.",
            persianContext = "رد بهانه «ظاهری بودن نقص»: کرموشدگی روی آرماتور نقص دوام و کاور بتن است؛ تا بتن سالم تخریب و روش ترمیم با ملات بدون انقباض تایید شود."
        ),
        FieldQuickItem(
            id = "fp_push_4",
            category = FieldQuickCategory.PUSHBACK,
            situation = "Reject Inflated Standby Equipment Claim",
            clauseTag = "Daily Site Log",
            englishScript = "Standby costs cannot be certified without contemporaneous daily logs signed by our inspector showing the equipment was mobilized, serviceable, and blocked solely by Employer-caused delay.",
            persianContext = "رد ادعای بیکاری ماشین‌آلات: بدون گزارش روزانه هم‌زمان با امضای ناظر که آماده به کار بودن دستگاه و تاخیر ناشی از کارفرما را ثابت کند، هزینه بیکاری قابل تایید نیست."
        ),
        FieldQuickItem(
            id = "fp_push_5",
            category = FieldQuickCategory.PUSHBACK,
            situation = "Refuse Retroactive Extra-Work Claim",
            clauseTag = "FIDIC Cl. 20.1 Notice",
            englishScript = "Proceeding with extra work without prior written instruction is strictly at the Contractor's own risk. Retroactive claims without timely contractual notice cannot be entertained.",
            persianContext = "رد ادعای عطف‌به‌ماسبق کار اضافه: اجرای کار خارج از پیمان بدون دستور کتبی قبلی به ریسک پیمانکار است و ادعای بدون اخطار به‌موقع قابل پذیرش نیست."
        )
    )
}

@Composable
fun FieldQuickScreen(
    bookmarkedIds: Set<String>,
    onToggleBookmark: (String) -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSaveNote: (String, String, String) -> Unit,
    onOpenLetterBuilder: () -> Unit,
    onOpenIpcLab: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<FieldQuickCategory?>(null) }
    var onlyBookmarked by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val bookmarkedCount = remember(bookmarkedIds) {
        FieldQuickCatalog.items.count { bookmarkedIds.contains(it.id) }
    }

    val filteredItems = remember(selectedCategory, onlyBookmarked, searchQuery, bookmarkedIds) {
        val q = searchQuery.trim().lowercase()
        FieldQuickCatalog.items.filter { item ->
            val catMatch = selectedCategory == null || item.category == selectedCategory
            val bmMatch = !onlyBookmarked || bookmarkedIds.contains(item.id)
            val queryMatch = q.isEmpty() ||
                item.situation.lowercase().contains(q) ||
                item.englishScript.lowercase().contains(q) ||
                item.clauseTag.lowercase().contains(q) ||
                item.persianContext.contains(q)
            catMatch && bmMatch && queryMatch
        }
    }

    val groupedByCategory = remember(filteredItems) {
        FieldQuickCategory.entries.mapNotNull { cat ->
            val list = filteredItems.filter { it.category == cat }
            if (list.isEmpty()) null else cat to list
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("field_quick_screen")
        ) {
            // 1. High-Visibility Field Quick Header Banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BlueprintNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(BlueprintNavy, BlueprintNavy.copy(alpha = 0.86f))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = SafetyAmberBright.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, SafetyAmberBright.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = SafetyAmberBright,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "FIELD QUICK · POCKET MODE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SafetyAmberBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "${FieldQuickCatalog.items.size} Offline Scripts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                            Text(
                                text = "Instant On-Site Supervision Replies",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Ready-to-speak & ready-to-paste lines for Hold Points, IPC deductions, MoM deadlines, and contractor pushback — 100% offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f)
                            )
                        }
                    }
                }
            }

            // 2. Fast Search + Category & Bookmark Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search: pour, slump, IPC, NCR, MoM, EOT, HSE...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("field_quick_search")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategory == null && !onlyBookmarked,
                                onClick = {
                                    selectedCategory = null
                                    onlyBookmarked = false
                                },
                                label = { Text("All (${FieldQuickCatalog.items.size})") },
                                modifier = Modifier.testTag("fq_filter_all")
                            )
                        }
                        item {
                            FilterChip(
                                selected = onlyBookmarked,
                                onClick = { onlyBookmarked = !onlyBookmarked },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (onlyBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("Pinned ($bookmarkedCount)") },
                                modifier = Modifier.testTag("fq_filter_pinned")
                            )
                        }
                        items(FieldQuickCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = if (selectedCategory == cat) null else cat
                                },
                                leadingIcon = {
                                    Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(cat.shortLabel) },
                                modifier = Modifier.testTag("fq_filter_${cat.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 3. Empty Filter State
            if (groupedByCategory.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (onlyBookmarked) Icons.Rounded.BookmarkBorder else Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = if (onlyBookmarked) "No Pinned Field Quick Items Yet" else "No Matching Scripts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (onlyBookmarked) {
                                    "Tap the bookmark icon on any Field Quick card to pin your go-to site responses here and on the Home dashboard."
                                } else {
                                    "Try clearing your filter or searching another keyword like concrete, IPC, or EOT."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    selectedCategory = null
                                    onlyBookmarked = false
                                    searchQuery = ""
                                }
                            ) {
                                Text("Show All Field Quick Scripts")
                            }
                        }
                    }
                }
            }

            // 4. Categorized On-Site Cards
            groupedByCategory.forEach { (category, categoryItems) ->
                item(key = "header_${category.name}") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = category.sectionTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = category.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(categoryItems, key = { it.id }) { item ->
                    FieldQuickCard(
                        item = item,
                        isBookmarked = bookmarkedIds.contains(item.id),
                        onToggleBookmark = { onToggleBookmark(item.id) },
                        onSpeakText = onSpeakText,
                        onCopyText = onCopyText,
                        onShareText = onShareText,
                        onSaveNote = onSaveNote
                    )
                }
            }

            // 5. Fast Escalation Footer (Formal Letter / IPC Audit Lab)
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "NEED TO ESCALATE IN WRITING?",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onOpenLetterBuilder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fq_jump_letter_builder")
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Letter Builder", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenIpcLab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fq_jump_ipc_lab")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("IPC Audit Lab", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun FieldQuickCard(
    item: FieldQuickItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSaveNote: (String, String, String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isBookmarked) 1.5.dp else 1.dp,
            color = if (isBookmarked) MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fq_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Card Header: Clause Badge + Situation + Bookmark Toggle
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                text = item.clauseTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = item.category.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = item.situation,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("fq_bookmark_${item.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Ready-to-Use Site English Script (selectable for instant offline Persian word lookup)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectableBlock {
                    Text(
                        text = "\"${item.englishScript}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Clear Persian Meaning & Contractual Context (always visible in Field Quick)
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectableBlock {
                    Text(
                        text = item.persianContext,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }

            // One-Tap Action Row: Speak (TTS), Copy, Share, Save
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { onSpeakText(item.englishScript) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fq_speak_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_phrase),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Speak", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { onCopyText(item.situation, item.englishScript) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fq_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Copy", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }

                IconButton(
                    onClick = {
                        onShareText(
                            item.situation,
                            "${item.situation} [${item.clauseTag}]\n\n${item.englishScript}\n\n${item.persianContext}"
                        )
                    },
                    modifier = Modifier.testTag("fq_share_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_text),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = {
                        onSaveNote(
                            item.situation,
                            "Field Quick · ${item.clauseTag}",
                            "${item.situation}\nClause / Reference: ${item.clauseTag}\n\n${item.englishScript}\n\n${item.persianContext}"
                        )
                    },
                    modifier = Modifier.testTag("fq_save_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = stringResource(R.string.cd_save_draft),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
