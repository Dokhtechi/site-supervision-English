package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R

enum class FieldPocketCategory(
    val shortLabel: String,
    val titleEn: String,
    val icon: ImageVector
) {
    HOLD_STOP_WORK("Hold / Stop Work", "Hold Point & Stop Work Enforcement", Icons.Rounded.PanTool),
    IPC_DEDUCTIONS("IPC Deductions", "IPC Quantity Deduction Remarks", Icons.Rounded.ReceiptLong),
    MOM_ACTIONS("MoM Actions", "Site Meeting Action Items", Icons.Rounded.TaskAlt),
    PUSHBACK("Pushback", "Contractor Pushback Replies", Icons.Rounded.Gavel)
}

data class FieldPocketItem(
    val id: String,
    val category: FieldPocketCategory,
    val situation: String,
    val clauseTag: String,
    val englishScript: String,
    val persianHint: String
)

private val fieldPocketCatalog: List<FieldPocketItem> = listOf(
    // 1. Hold Point / Stop Work Enforcement
    FieldPocketItem(
        id = "fp_hold_1",
        category = FieldPocketCategory.HOLD_STOP_WORK,
        situation = "Block Concrete Pour Without WIR Sign-Off",
        clauseTag = "ITP Hold Point",
        englishScript = "Hold all concrete placement immediately. This pour is a mandatory ITP Hold Point and cannot proceed until rebar cover, formwork alignment, and the signed WIR are cleared in writing.",
        persianHint = "برای توقف فوری بتن‌ریزی قبل از تایید کتبی آرماتوربندی، قالب‌بندی و امضای WIR."
    ),
    FieldPocketItem(
        id = "fp_hold_2",
        category = FieldPocketCategory.HOLD_STOP_WORK,
        situation = "Immediate HSE Stop Work Order",
        clauseTag = "HSE Zero-Tolerance",
        englishScript = "Stop work in this zone right now. Working at height without certified full-body harnesses and guardrails is a critical safety breach. Work resumes only after HSE verification.",
        persianHint = "دستور توقف فوری کار به دلیل نقص بحرانی ایمنی (کار در ارتفاع بدون هارنس و حفاظ)."
    ),
    FieldPocketItem(
        id = "fp_hold_3",
        category = FieldPocketCategory.HOLD_STOP_WORK,
        situation = "Unapproved Drawing Revision on Site",
        clauseTag = "IFC Drawing Control",
        englishScript = "Please suspend installation on this elevation. Your crew is working off Revision 0, which has been superseded. Only stamped IFC Revision 2 drawings are valid for construction.",
        persianHint = "توقف اجرا وقتی تیم پیمانکار با نقشه منسوخ‌شده کار می‌کند نه آخرین نسخه IFC."
    ),
    FieldPocketItem(
        id = "fp_hold_4",
        category = FieldPocketCategory.HOLD_STOP_WORK,
        situation = "Reject Out-of-Spec Concrete Slump / Temp",
        clauseTag = "QA/QC Spec Limit",
        englishScript = "This transit mixer is rejected on site. Measured slump exceeds the approved mix tolerance, and adding water on site is strictly prohibited. Please record the batch ticket and return the truck.",
        persianHint = "رد کردن میکسر بتن به دلیل اسلامپ خارج از محدوده یا اضافه کردن آب در کارگاه."
    ),

    // 2. IPC Quantity Deduction Remarks
    FieldPocketItem(
        id = "fp_ipc_1",
        category = FieldPocketCategory.IPC_DEDUCTIONS,
        situation = "Deduct Unverified BOQ Quantities",
        clauseTag = "FIDIC Cl. 14.6",
        englishScript = "Claimed quantity is reduced to the jointly measured figure only. The balance is withheld pending signed survey backup sheets and approved as-built cross-sections.",
        persianHint = "کسر مقادیر تاییدنشده صورت‌وضعیت تا ارائه صورت‌جلسه برداشت مشترک و نقشه‌های ازبیلت."
    ),
    FieldPocketItem(
        id = "fp_ipc_2",
        category = FieldPocketCategory.IPC_DEDUCTIONS,
        situation = "Withhold Payment for Failed Cube / Open NCR",
        clauseTag = "NCR Holdback",
        englishScript = "Payment for this structural concrete item is withheld in full due to failed 28-day compressive strength results under open NCR. Certification will only follow approved rectification.",
        persianHint = "نگه‌داشت پرداخت آیتم بتن به دلیل رد شدن تست ۲۸ روزه و باز بودن گزارش عدم انطباق."
    ),
    FieldPocketItem(
        id = "fp_ipc_3",
        category = FieldPocketCategory.IPC_DEDUCTIONS,
        situation = "Exclude Unapproved Variation Order (VO)",
        clauseTag = "FIDIC Cl. 13.1",
        englishScript = "This claimed extra item is excluded from the current IPC. No written Engineer's Variation Instruction or approved rate build-up exists to support interim certification.",
        persianHint = "حذف آیتم کار اضافه از صورت‌وضعیت به دلیل نداشتن دستور تغییر کتبی و آنالیز بهای مصوب."
    ),
    FieldPocketItem(
        id = "fp_ipc_4",
        category = FieldPocketCategory.IPC_DEDUCTIONS,
        situation = "Partial Payment for Material on Site (MOS)",
        clauseTag = "MOS Verification",
        englishScript = "Material on Site claim is deferred until original delivery notes, mill test certificates, proof of ownership, and compliant covered storage are verified by the Resident Engineer.",
        persianHint = "تعویق پرداخت مصالح پای کار تا زمان ارائه بارنامه، گواهی کارخانه و انبارداری استاندارد."
    ),

    // 3. MoM Action Items
    FieldPocketItem(
        id = "fp_mom_1",
        category = FieldPocketCategory.MOM_ACTIONS,
        situation = "Assign Clear Owner & Hard Deadline",
        clauseTag = "MoM Action Item",
        englishScript = "Action recorded: Contractor's Construction Manager to submit the revised two-week look-ahead and rebar shop drawing schedule by Thursday 14:00 without fail.",
        persianHint = "ثبت دقیق مسئول اقدام و ضرب‌الاجل قطعی در صورتجلسه هفتگی کارگاه."
    ),
    FieldPocketItem(
        id = "fp_mom_2",
        category = FieldPocketCategory.MOM_ACTIONS,
        situation = "Record Recovery Program Directive",
        clauseTag = "FIDIC Cl. 8.6",
        englishScript = "Noted for the minutes: Current progress shows a 12-day slippage on the critical path. Contractor shall submit a resource-loaded Recovery Program within 7 days at no additional cost.",
        persianHint = "ثبت تاخیر مسیر بحرانی و الزام پیمانکار به ارائه برنامه جبرانی بدون هزینه اضافی."
    ),
    FieldPocketItem(
        id = "fp_mom_3",
        category = FieldPocketCategory.MOM_ACTIONS,
        situation = "Minute Open NCR Closeout Requirement",
        clauseTag = "QA/QC Tracking",
        englishScript = "Agreed in meeting: All overdue NCRs older than 14 days must be closed with photographic evidence and signed Engineer verification before the next monthly IPC submission.",
        persianHint = "ثبت الزام بستن تمام NCRهای معوق با مستندات عکس و تایید ناظر پیش از صورت‌وضعیت بعدی."
    ),
    FieldPocketItem(
        id = "fp_mom_4",
        category = FieldPocketCategory.MOM_ACTIONS,
        situation = "Record EOT Discussion Without Prejudice",
        clauseTag = "Without Prejudice",
        englishScript = "For the record, today's technical discussion is strictly without prejudice to the Contract. Any EOT entitlement will be assessed solely upon timely formal notice and contemporaneous records.",
        persianHint = "ثبت جمله طلایی «بدون خدشه به حقوق قراردادی» هنگام بحث درباره ادعای تمدید مدت پیمان."
    ),

    // 4. Contractor Pushback
    FieldPocketItem(
        id = "fp_push_1",
        category = FieldPocketCategory.PUSHBACK,
        situation = "Refuse Verbal Agreement / Demand Formal Submittal",
        clauseTag = "Cl. 3.3 Written Form",
        englishScript = "I appreciate the schedule pressure, however verbal clearances have no contractual standing. Please submit the formal request with supporting calculations so we can review it promptly.",
        persianHint = "رد مودبانه ولی قاطع درخواست شفاهی پیمانکار و ارجاع به مکاتبه و سابمیتال رسمی."
    ),
    FieldPocketItem(
        id = "fp_push_2",
        category = FieldPocketCategory.PUSHBACK,
        situation = "Reject Unapproved Cheaper Material Substitution",
        clauseTag = "Approved Vendor List",
        englishScript = "We cannot accept an unapproved alternative on site. If you propose an equivalent brand, submit a full Material Submittal with third-party test compliance before procurement.",
        persianHint = "مخالفت حرفه‌ای با جایگزینی مصالح ارزان‌تر بدون سابمیتال فنی و تایید آزمایشگاهی."
    ),
    FieldPocketItem(
        id = "fp_push_3",
        category = FieldPocketCategory.PUSHBACK,
        situation = "Challenge 'Only Cosmetic Defect' Excuse",
        clauseTag = "Durability & Cover",
        englishScript = "Honeycombing over reinforcement is a durability and cover defect, not cosmetic. Please chip back to sound concrete and submit an approved non-shrink repair mortar method statement.",
        persianHint = "رد کردن بهانه «ظاهری بودن» کرموشدگی بتن و الزام به ارائه روش ترمیم استاندارد."
    ),
    FieldPocketItem(
        id = "fp_push_4",
        category = FieldPocketCategory.PUSHBACK,
        situation = "Reject Inflated Standby Equipment Claim",
        clauseTag = "Daily Site Log",
        englishScript = "Standby costs cannot be certified without contemporaneous daily logs signed by our inspector showing the equipment was mobilized, serviceable, and blocked solely by Employer-caused delay.",
        persianHint = "رد ادعای اغراق‌آمیز بیکاری ماشین‌آلات به استناد گزارش‌های روزانه کارگاهی."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldPocketBottomSheet(
    showPersianNotes: Boolean,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSaveNote: (String, String, String) -> Unit,
    onOpenLetterBuilder: () -> Unit,
    onOpenIpcLab: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCategory by remember { mutableStateOf<FieldPocketCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredItems = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        fieldPocketCatalog.filter { item ->
            val catMatch = selectedCategory == null || item.category == selectedCategory
            val queryMatch = q.isEmpty() ||
                item.situation.lowercase().contains(q) ||
                item.englishScript.lowercase().contains(q) ||
                item.clauseTag.lowercase().contains(q) ||
                item.persianHint.contains(q)
            catMatch && queryMatch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("field_pocket_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // Sheet Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Field Pocket · Quick-Action Mode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Instant offline site scripts — 1-tap speak or copy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("field_pocket_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_navigate_back)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Fast Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Filter: pour, slump, IPC, EOT, HSE, MoM...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("field_pocket_search")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Category Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All (${fieldPocketCatalog.size})") },
                        modifier = Modifier.testTag("field_pocket_cat_all")
                    )
                }
                items(FieldPocketCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        leadingIcon = {
                            Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(cat.shortLabel) },
                        modifier = Modifier.testTag("field_pocket_cat_${cat.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Quick-Action Script Cards
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    FieldPocketCard(
                        item = item,
                        showPersianNotes = showPersianNotes,
                        onSpeakText = onSpeakText,
                        onCopyText = onCopyText,
                        onShareText = onShareText,
                        onSaveNote = onSaveNote
                    )
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenLetterBuilder()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("field_pocket_jump_letter")
                        ) {
                            Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Formal Letter", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenIpcLab()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("field_pocket_jump_ipc")
                        ) {
                            Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("IPC Audit Lab", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldPocketCard(
    item: FieldPocketItem,
    showPersianNotes: Boolean,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onSaveNote: (String, String, String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("field_pocket_card_${item.id}")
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
                Column(modifier = Modifier.weight(1f)) {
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
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = item.category.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.situation,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                SelectableBlock {
                    Text(
                        text = "\"${item.englishScript}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (showPersianNotes) {
                SelectableBlock {
                    Text(
                        text = item.persianHint,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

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
                        .testTag("fp_speak_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_phrase),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Speak", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = { onCopyText(item.situation, item.englishScript) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fp_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_text),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                IconButton(
                    onClick = { onShareText(item.situation, "${item.situation} [${item.clauseTag}]\n\n${item.englishScript}") },
                    modifier = Modifier.testTag("fp_share_${item.id}")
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
                            "Field Pocket · ${item.clauseTag}",
                            "${item.situation}\nClause / Standard: ${item.clauseTag}\n\n${item.englishScript}"
                        )
                    },
                    modifier = Modifier.testTag("fp_save_${item.id}")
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
