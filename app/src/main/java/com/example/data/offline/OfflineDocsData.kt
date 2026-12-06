package com.example.data.offline

import com.example.model.ChecklistGroup
import com.example.model.ChecklistItemSpec
import com.example.model.DocumentTemplate
import com.example.model.NegotiationScript
import com.example.model.TemplateField

object OfflineDocsData {

    val checklists: List<ChecklistItemSpec> = listOf(
        // IPC Review Checklist
        ChecklistItemSpec(
            key = "ipc_01",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Joint Measurement Sheets Signed",
            detail = "Verify every claimed BOQ quantity matches jointly signed measurement sheets or survey cross-sections.",
            redFlag = "Claiming loose truck counts or unverified percentage estimates."
        ),
        ChecklistItemSpec(
            key = "ipc_02",
            group = ChecklistGroup.IPC_REVIEW,
            title = "QA/QC Test Reports & RFI Clearances Attached",
            detail = "Confirm passing concrete cube tests, FDT compaction certificates, and signed Inspection Requests exist for all billed work.",
            redFlag = "Billing structural concrete or sub-base layers with pending or failed lab tests."
        ),
        ChecklistItemSpec(
            key = "ipc_03",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Open NCR Deductions / Withholdings Applied",
            detail = "Cross-check the active NCR register and withhold full or proportional value for any unresolved non-conforming work.",
            redFlag = "Certifying 100% of an element that has an open structural or waterproofing NCR."
        ),
        ChecklistItemSpec(
            key = "ipc_04",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Variation Orders Formally Approved",
            detail = "Include Variation items ONLY if backed by a signed Site Instruction and approved VO rate/valuation.",
            redFlag = "Unapproved contractor claims slipped into the BOQ summary table."
        ),
        ChecklistItemSpec(
            key = "ipc_05",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Retention & Advance Payment Recovery Checked",
            detail = "Verify contractual retention percentage (typically 5–10%) and pro-rata advance payment recovery formulas.",
            redFlag = "Arithmetic errors or omitted retention on new Variation items."
        ),
        ChecklistItemSpec(
            key = "ipc_06",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Material on Site (MOS) Documentation & Storage",
            detail = "Confirm commercial invoices, mill certificates, proof of ownership, and safe weather-protected site storage.",
            redFlag = "Claiming MOS for unprotected materials or items already incorporated into permanent works (double billing)."
        ),
        ChecklistItemSpec(
            key = "ipc_07",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Previous Cumulative vs. Current Net Reconciliation",
            detail = "Reconcile previous certified cumulative amounts against the last signed IPC to prevent carry-over discrepancies.",
            redFlag = "Mismatched previous-certified baseline inflating net payable amount."
        ),
        ChecklistItemSpec(
            key = "ipc_08",
            group = ChecklistGroup.IPC_REVIEW,
            title = "Insurance, Performance Bond & Program Validity",
            detail = "Confirm CAR insurance, Performance Security, and updated monthly work schedule are valid and current.",
            redFlag = "Expired bonds or missing updated progress program required under Clause 14.3."
        ),

        // Daily & Monthly Report Review Checklist
        ChecklistItemSpec(
            key = "rep_01",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "Manpower & Trade Headcount Verified",
            detail = "Compare reported engineers, foremen, steel fixers, carpenters, and laborers against Consultant's independent site log.",
            redFlag = "Inflated headcount that could later support a prolongation or disruption claim."
        ),
        ChecklistItemSpec(
            key = "rep_02",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "Active vs. Idle Plant & Equipment Separated",
            detail = "Confirm heavy machinery (cranes, excavators, batching plant) clearly distinguishes working hours from breakdown/idle hours.",
            redFlag = "Listing broken-down or standby machines as 'active 10 hours'."
        ),
        ChecklistItemSpec(
            key = "rep_03",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "Weather & Lost-Time Claims Checked",
            detail = "Verify recorded rain, wind, or extreme heat hours against actual site stoppage and objective weather logs.",
            redFlag = "Claiming a full 'weather delay day' when only 30 minutes of light rain occurred."
        ),
        ChecklistItemSpec(
            key = "rep_04",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "Concrete Pour Volumes, Batch Tickets & Cube IDs",
            detail = "Ensure every structural pour lists exact element grid, mix grade, m³ poured, slump range, and sample cube batch ID.",
            redFlag = "Missing cube sampling references or mismatched volumes vs. BOQ."
        ),
        ChecklistItemSpec(
            key = "rep_05",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "Planned vs. Actual Progress & Critical Path Variance",
            detail = "Check S-curve percentages and critical path milestones against the approved Clause 8.3 baseline schedule.",
            redFlag = "Masking critical-path slippage behind early non-critical finishing work."
        ),
        ChecklistItemSpec(
            key = "rep_06",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "RFI, Submittal & NCR Logs Synchronized",
            detail = "Confirm open RFIs, overdue shop drawings, and unresolved NCRs match the Consultant's master register.",
            redFlag = "Omitting open NCRs or misstating Consultant review turnaround times."
        ),
        ChecklistItemSpec(
            key = "rep_07",
            group = ChecklistGroup.REPORT_REVIEW,
            title = "HSE Statistics, Near-Misses & Site Photos",
            detail = "Verify LTI-free hours, toolbox talks, near-miss closures, and timestamped progress photos for key work fronts.",
            redFlag = "Reusing old photos or hiding safety incidents / Stop-Work notices."
        )
    )

    val documentTemplates: List<DocumentTemplate> = listOf(
        DocumentTemplate(
            id = "tpl_ncr",
            title = "Non-Conformance Report (NCR) Notice",
            badge = "QA/QC",
            description = "Formal notice documenting defective work, contractual reference, and required corrective action.",
            fields = listOf(
                TemplateField("ref", "Letter / NCR Ref No.", "e.g., CON/NCR/2026/042", "RE/NCR/2026/042"),
                TemplateField("project", "Project Name", "e.g., Highway Bridge Package B", "Northern Corridor Bridge Package B"),
                TemplateField("contractor", "Contractor Name", "e.g., Apex Civil Contracting", "Apex Civil Contracting Ltd."),
                TemplateField("location", "Element & Location", "e.g., Pier P3 Shear Wall, Grid B-4", "Pier P3 Column Base, Grid B-4"),
                TemplateField("issue", "Description of Non-Conformance", "Describe exact defect & spec violation", "Visible honeycombing (approx. 600mm x 350mm, up to 45mm depth) observed after formwork stripping due to inadequate concrete vibration, violating Specification Section 03300.", multiline = true),
                TemplateField("deadline", "Response Deadline", "e.g., 48 hours / 18 May 2026", "48 hours from receipt of this notice")
            ),
            renderDocument = { f ->
                """
                FORMAL NOTICE OF NON-CONFORMANCE (NCR)
                Ref: ${f["ref"].orEmpty()}
                Project: ${f["project"].orEmpty()}
                To: Project Manager, ${f["contractor"].orEmpty()}
                Subject: Issuance of NCR – ${f["location"].orEmpty()}

                Dear Sir,

                With reference to Sub-Clause 7.5 of the Conditions of Contract and our site inspection today, please be advised that a formal Non-Conformance Report is hereby issued regarding the following works:

                1. Location / Element:
                   ${f["location"].orEmpty()}

                2. Observed Non-Conformance:
                   ${f["issue"].orEmpty()}

                3. Immediate Directive:
                   - Do not carry out any cosmetic patching or cover the affected area prior to written Consultant approval.
                   - Submit your Root-Cause Analysis and Engineering Rectification Method Statement within ${f["deadline"].orEmpty()}.
                   - Please note that certification of payment for the affected element shall be withheld in the Interim Payment Certificate until this NCR is formally closed out.

                Nothing in this notice shall relieve the Contractor of its obligations or waive the Employer's rights under the Contract.

                Yours faithfully,
                Resident Engineer
                """.trimIndent()
            }
        ),
        DocumentTemplate(
            id = "tpl_si",
            title = "Site Instruction (SI) – Corrective Action",
            badge = "Directive",
            description = "Clear written site instruction enforcing specification compliance without unauthorized cost impact.",
            fields = listOf(
                TemplateField("ref", "Site Instruction No.", "e.g., SI-024", "SI-024"),
                TemplateField("project", "Project Name", "Project title", "Northern Corridor Bridge Package B"),
                TemplateField("contractor", "Contractor Name", "Contractor company", "Apex Civil Contracting Ltd."),
                TemplateField("subject", "Subject", "Brief subject line", "Rectification of Displaced Rebar Cover & Curing Compliance at Pier P4"),
                TemplateField("instruction", "Instruction Details", "Exact required actions", "1. Replace damaged plastic spacers with approved 50mm heavy-duty concrete spacer blocks prior to pre-pour inspection.\n2. Immediately reinstate continuous wet hessian and polythene curing on Pier P3 for the remainder of the 7-day curing period.", multiline = true),
                TemplateField("costNote", "Cost & Time Statement", "Contractual cost clarification", "This instruction enforces compliance with existing Contract Specifications and does not constitute a Variation or entitlement to additional time or cost.")
            ),
            renderDocument = { f ->
                """
                SITE INSTRUCTION
                Instruction No.: ${f["ref"].orEmpty()}
                Project: ${f["project"].orEmpty()}
                To: Site Manager, ${f["contractor"].orEmpty()}
                Subject: ${f["subject"].orEmpty()}

                Dear Sir,

                In accordance with Sub-Clause 3.3 of the Conditions of Contract, you are hereby instructed to execute the following actions without delay:

                ${f["instruction"].orEmpty()}

                Contractual Note:
                ${f["costNote"].orEmpty()}

                Please acknowledge receipt of this Site Instruction and confirm completion in writing for our site inspection and verification.

                Yours faithfully,
                Resident Engineer
                """.trimIndent()
            }
        ),
        DocumentTemplate(
            id = "tpl_ipc",
            title = "IPC Review & Deduction Cover Letter",
            badge = "Commercial",
            description = "Formal cover letter explaining certified amounts, measured adjustments, and NCR withholdings.",
            fields = listOf(
                TemplateField("ipcNo", "IPC Number", "e.g., IPC #07", "IPC #07"),
                TemplateField("contractor", "Contractor Name", "Contractor name", "Apex Civil Contracting Ltd."),
                TemplateField("claimed", "Contractor Claimed Amount", "e.g., USD 410,000.00", "USD 410,000.00"),
                TemplateField("certified", "Recommended Certified Amount", "e.g., USD 356,500.00", "USD 356,500.00"),
                TemplateField("adjustments", "Key Adjustments & Withholdings", "List quantity fixes & NCR holds", "- BOQ Item 2.04 (Backfill): Adjusted from 1,850 m³ to 1,420 m³ per signed joint survey.\n- Unapproved Variation (Dewatering): Disallowed pending formal VO determination.\n- Open NCR-042: USD 18,500 withheld pending approved repair and closeout.", multiline = true)
            ),
            renderDocument = { f ->
                """
                INTERIM PAYMENT CERTIFICATE VALUATION NOTICE
                Subject: Review and Certification of ${f["ipcNo"].orEmpty()}
                To: Commercial Manager, ${f["contractor"].orEmpty()}

                Dear Sir,

                With reference to your payment application for ${f["ipcNo"].orEmpty()} in the claimed amount of ${f["claimed"].orEmpty()}, we have completed our technical and commercial verification against the Bill of Quantities and site QA/QC records.

                Recommended Certified Net Amount: ${f["certified"].orEmpty()}

                Summary of Valuation Adjustments & Withholdings:
                ${f["adjustments"].orEmpty()}

                Please note that amounts withheld for open NCRs shall be released in full in the subsequent IPC upon satisfactory rectification and written closeout. The detailed BOQ reconciliation sheet is attached for your records.

                Yours faithfully,
                Resident Engineer
                """.trimIndent()
            }
        ),
        DocumentTemplate(
            id = "tpl_mom",
            title = "Site Progress Meeting Minutes (MoM)",
            badge = "MoM",
            description = "Structured Minutes of Meeting with attendance, key decisions, and clear Action Item ownership.",
            fields = listOf(
                TemplateField("meetingNo", "Meeting Number & Date", "e.g., Weekly Progress Meeting #18 – 14 May 2026", "Weekly Progress Meeting #18 – 14 May 2026"),
                TemplateField("attendees", "Attendees", "Employer, Consultant, Contractor names", "Employer Rep (M. Al-Mansoor), Resident Engineer (Consultant), Project Manager & QA Manager (Contractor)"),
                TemplateField("progressSummary", "Progress & Schedule Status", "Key variance & critical path notes", "Overall physical progress: 42.5% vs. 46.8% planned (-4.3%). Substructure Pile Caps 3 & 4 are 14 days behind baseline critical path due to insufficient rebar crew mobilization.", multiline = true),
                TemplateField("actions", "Action Items (Item | Action | Owner | Due Date)", "List numbered actions", "18.01 | Mobilize 16 additional steel fixers to Pile Cap 3 | Contractor PM | Monday 07:00\n18.02 | Submit resource-loaded Clause 8.6 Recovery Program | Contractor Planner | Tuesday 17:00\n18.03 | Close NCR-042 repair method statement | Contractor QA | Wednesday 14:00\n18.04 | Review revised Bridge Deck Shop Drawing Rev 02 | Consultant | Friday 16:00", multiline = true)
            ),
            renderDocument = { f ->
                """
                MINUTES OF SITE PROGRESS MEETING (MoM)
                Meeting: ${f["meetingNo"].orEmpty()}
                Attendees: ${f["attendees"].orEmpty()}

                1. PROGRESS & SCHEDULE REVIEW
                ${f["progressSummary"].orEmpty()}

                2. AGREED ACTION ITEMS
                (ID | Action Description | Action By | Target Date)
                ${f["actions"].orEmpty()}

                3. DISTRIBUTION & CONFIRMATION
                These Minutes accurately record the discussions and commitments made during the meeting. Any requested amendments must be notified in writing within 48 hours of issuance; otherwise, these Minutes shall stand confirmed as a true record.

                Prepared by: Resident Engineer
                """.trimIndent()
            }
        ),
        DocumentTemplate(
            id = "tpl_delay",
            title = "Notice of Delay & Recovery Program Request",
            badge = "Schedule",
            description = "Contractual notice alerting the Contractor to critical path slippage under Clause 8.6.",
            fields = listOf(
                TemplateField("ref", "Letter Reference", "e.g., RE/SCH/2026/019", "RE/SCH/2026/019"),
                TemplateField("contractor", "Contractor Name", "Contractor name", "Apex Civil Contracting Ltd."),
                TemplateField("activity", "Delayed Critical Activity", "Activity & days behind", "Substructure Pile Caps P3–P5 (currently 14 calendar days behind the approved Clause 8.3 Baseline Program)"),
                TemplateField("causes", "Observed Site Causes", "Objective site observations", "1. Actual steel-fixing manpower averaged 12 workers/day against 28 planned.\n2. Late submission of rebar shop drawings (Rev 00 submitted 11 days behind schedule).", multiline = true),
                TemplateField("dueDate", "Recovery Program Due Date", "Date & time", "Tuesday, 19 May 2026 at 17:00 hours")
            ),
            renderDocument = { f ->
                """
                NOTICE OF SLOW PROGRESS & REQUEST FOR RECOVERY PROGRAM
                Ref: ${f["ref"].orEmpty()}
                To: Project Manager, ${f["contractor"].orEmpty()}
                Subject: Critical Path Slippage – ${f["activity"].orEmpty()}

                Dear Sir,

                This letter serves as formal notice under Sub-Clause 8.6 of the Conditions of Contract that your rate of progress on ${f["activity"].orEmpty()} is too slow to achieve completion within the contractual Time for Completion.

                Based on our contemporary site records, the slippage is primarily attributable to:
                ${f["causes"].orEmpty()}

                Accordingly, you are hereby instructed to submit a detailed, resource-loaded Recovery Program no later than ${f["dueDate"].orEmpty()}, demonstrating the additional manpower, equipment, and extended working shifts you will deploy at your own cost to regain the baseline schedule.

                The Employer expressly reserves all rights under the Contract, including the application of Delay Damages.

                Yours faithfully,
                Resident Engineer
                """.trimIndent()
            }
        ),
        DocumentTemplate(
            id = "tpl_report_query",
            title = "Daily / Monthly Report Discrepancy Notice",
            badge = "Reporting",
            description = "Professional email/letter challenging inaccurate manpower, plant, or weather entries in Contractor reports.",
            fields = listOf(
                TemplateField("reportRef", "Report Number & Date", "e.g., Daily Report #142 (13 May 2026)", "Daily Report #142 (13 May 2026)"),
                TemplateField("contractor", "Contractor Name", "Contractor name", "Apex Civil Contracting Ltd."),
                TemplateField("discrepancies", "Observed Discrepancies", "Bullet factual differences", "- Manpower: Report states 38 steel fixers; Consultant site headcount recorded 21 active on site.\n- Plant: Excavator EX-02 listed as working 9 hours, whereas it remained idle awaiting hydraulic repair all morning.\n- Weather: Report claims 3 hours lost to rain; site log confirms only 25 minutes of light drizzle with no work stoppage.", multiline = true)
            ),
            renderDocument = { f ->
                """
                SUBJECT: Discrepancies Identified in ${f["reportRef"].orEmpty()} – Return for Revision
                To: Site Manager, ${f["contractor"].orEmpty()}

                Dear Sir,

                Upon reviewing ${f["reportRef"].orEmpty()} against our independent site supervision records, we note the following factual discrepancies:

                ${f["discrepancies"].orEmpty()}

                As daily and monthly progress reports serve as contemporary project records, we are unable to endorse the submission in its current form. Please verify against gate attendance sheets and reissue the corrected report within 24 hours.

                Best regards,
                Resident Engineer
                """.trimIndent()
            }
        )
    )

    val negotiationScripts: List<NegotiationScript> = listOf(
        NegotiationScript(
            id = "neg_01",
            topic = "Pushing Back on Concrete Quality Shortcuts",
            contractorPushback = "\"We're just 5 mm short on cover in one spot—nobody will notice once we pour, and delaying the truck costs us thousands!\"",
            firmDiplomaticReply = "\"I understand the standby cost is frustrating, so let's get your steel fixers here for 20 minutes to adjust those bars and add proper spacers. Cover protects the rebar from corrosion for 50 years—I cannot sign off a known non-compliance.\"",
            contractualAnchor = "Specification Section 03200 (Concrete Cover Tolerances) & ITP Hold Point",
            avoidSaying = "\"I don't care about your money, you always try to cheat on rebar!\"",
            persianTip = "هزینه توقف پیمانکار را انکار نکنید؛ یک راه‌حل سریع (۲۰ دقیقه اصلاح) پیشنهاد دهید ولی روی خط قرمز فنی کوتاه نیایید."
        ),
        NegotiationScript(
            id = "neg_02",
            topic = "Rejecting Verbal Site Agreements Used as Claims",
            contractorPushback = "\"Your inspector stood next to us last Tuesday and nodded when we widened the trench—so that's an instruction for a Variation!\"",
            firmDiplomaticReply = "\"A site inspector's observation or presence does not constitute a Variation Instruction under the Contract. Only written Site Instructions issued by the Engineer authorize changes to scope or payment.\"",
            contractualAnchor = "Sub-Clause 3.3 (Instructions of the Engineer) & Sub-Clause 13.1",
            avoidSaying = "\"My inspector would never say that, you're making stories up!\"",
            persianTip = "بجای وارد شدن به بحث «کی چی گفت»، مستقیم به اصل قرارداد ارجاع دهید: فقط دستور کار کتبی (written Site Instruction) معتبر است."
        ),
        NegotiationScript(
            id = "neg_03",
            topic = "Challenging Unrealistic Schedule Promises",
            contractorPushback = "\"Don't worry about this week's delay—we'll double our speed next month and finish ahead of schedule.\"",
            firmDiplomaticReply = "\"I'd welcome seeing that recovery, so let's put concrete numbers behind it. Show me the daily output rate, formwork sets, and confirmed crew roster in a written recovery plan by Tuesday.\"",
            contractualAnchor = "Sub-Clause 8.6 (Rate of Progress)",
            avoidSaying = "\"You've said that three times already and you never deliver!\"",
            persianTip = "وعده کلی را با لحن مثبت به عدد و تعهد مکتوب تبدیل کنید (Show me the daily output rate...)."
        ),
        NegotiationScript(
            id = "neg_04",
            topic = "Handling Pushback on IPC Withholdings",
            contractorPushback = "\"If you deduct USD 20,000 for that small waterproofing defect, our subcontractor will walk off site tomorrow!\"",
            firmDiplomaticReply = "\"We want your subcontractor paid quickly too—the fastest way to release the USD 20,000 is to rectify the seam overlap and pass our flood test this week so we certify it in full next cycle.\"",
            contractualAnchor = "Sub-Clause 14.6 (Withholding for Non-Conforming Work)",
            avoidSaying = "\"Managing your subcontractors is not my problem.\"",
            persianTip = "تاکید کنید که آزادسازی پول کاملاً در دست خود پیمانکار است؛ به محض رفع نقص و قبولی تست، مبلغ کامل آزاد می‌شود."
        ),
        NegotiationScript(
            id = "neg_05",
            topic = "Enforcing Method Statement Before Work Starts",
            contractorPushback = "\"We've built twenty retaining walls before—we don't need to wait for your comments on a Method Statement just to start excavation.\"",
            firmDiplomaticReply = "\"Your team's experience is valuable, and that's why an approved Method Statement will be straightforward to finalize. However, for HSE and quality assurance—especially adjacent to live utilities—we cannot permit excavation until it is approved.\"",
            contractualAnchor = "ITP Hold Point & Contract HSE Management Plan",
            avoidSaying = "\"I don't care what you built before, follow my orders!\"",
            persianTip = "تجربه پیمانکار را محترمانه تایید کنید (Your team's experience is valuable)، سپس الزام ایمنی و قراردادی Method Statement را قاطعانه اعمال کنید."
        ),
        NegotiationScript(
            id = "neg_06",
            topic = "De-escalating Heated Arguments on Site",
            contractorPushback = "\"You're deliberately blocking our progress and looking for tiny faults every single day!\"",
            firmDiplomaticReply = "\"Let's step back for a second. Neither of us benefits from delays—my job is strictly to verify the works meet the contract drawings and protect everyone's liability. Let's list the exact three items open right now and close them together today.\"",
            contractualAnchor = "Objective Engineering Impartiality (Sub-Clause 3.5)",
            avoidSaying = "\"Calm down! You're the ones making mistakes every day!\"",
            persianTip = "وقتی پیمانکار عصبانی شد، هرگز نگویید 'Calm down'. بجای آن از 'Let's step back for a second' استفاده کنید و بحث را به ۳ مورد مشخص و قابل حل برگردانید."
        )
    )
}
