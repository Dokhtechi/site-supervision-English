package com.example.model

/**
 * MODULE A: Interactive Contractor Negotiation Simulator Models (100% Offline JSON-backed)
 */
enum class NegotiationToneType(val badgeLabel: String) {
    WEAK_PASSIVE("Too Weak / Passive"),
    TOO_AGGRESSIVE("Too Aggressive / Emotional"),
    FIRM_DIPLOMATIC("Firm, Contractual & Diplomatic")
}

data class NegotiationChoice(
    val id: String,
    val toneType: NegotiationToneType,
    val replyText: String,
    val consequenceAnalysis: String,
    val isIdeal: Boolean
)

data class NegotiationTurn(
    val turnNumber: Int,
    val contractorStatement: String,
    val choices: List<NegotiationChoice>,
    val whyIdealWorks: String,
    val keyContractualPhrases: List<String>,
    val modelIntermediateReply: String,
    val persianCoachingNote: String,
    val selfCheckRubric: List<String>
)

data class NegotiationSimScenario(
    val id: String,
    val number: Int,
    val title: String,
    val categoryTag: String,
    val contractorRole: String,
    val contractorWants: String,
    val consultantDuty: String,
    val contractualClauseHint: String,
    val turns: List<NegotiationTurn>
)

/**
 * MODULE B: Interim Payment Certificate (IPC) & Report Audit Lab Models
 */
data class BoqLineItem(
    val itemNo: String,
    val description: String,
    val unit: String,
    val contractQty: Double,
    val previousQty: Double,
    val claimedCurrentQty: Double,
    val unitRateUsd: Double,
    val siteStatusNote: String,
    val hasDiscrepancy: Boolean,
    val discrepancyExplanation: String
)

data class IpcAuditOption(
    val id: String,
    val qualityTag: String,
    val commentText: String,
    val feedback: String,
    val isCorrect: Boolean
)

data class IpcAuditCase(
    val id: String,
    val caseNumber: Int,
    val title: String,
    val ipcRef: String,
    val contractorName: String,
    val summaryContext: String,
    val boqItems: List<BoqLineItem>,
    val discrepancyQuestion: String,
    val auditCommentOptions: List<IpcAuditOption>,
    val persianAuditNote: String,
    val recommendedRedPenComment: String
)

enum class RedPenCategory(val label: String, val shortLabel: String) {
    IPC_DEDUCTIONS("IPC Quantity Reductions & Deductions", "IPC Deductions"),
    PROGRESS_REPORTS("Daily & Monthly Report Comments", "Progress Reports"),
    MOM_ACTIONS("Binding MoM Action Items", "MoM Actions")
}

data class RedPenPhrase(
    val id: String,
    val category: RedPenCategory,
    val title: String,
    val englishComment: String,
    val persianWeightNote: String,
    val whenToUse: String
)

/**
 * MODULE C: Smart Site Letter & Notice Builder with Tone & Firmness Calibrator
 */
enum class LetterToneLevel(
    val labelEn: String,
    val labelFa: String,
    val shortLabel: String,
    val legalWeightSummaryFa: String
) {
    STANDARD_REMINDER(
        labelEn = "Standard Reminder",
        labelFa = "یادآوری رسمی استاندارد",
        shortLabel = "Reminder",
        legalWeightSummaryFa = "لحن محترمانه و همکارانه برای اولین تذکر مکتوب؛ بدون تنش اما ثبت رسمی در پرونده پروژه برای پیگیری بعدی."
    ),
    FIRM_CONTRACTUAL(
        labelEn = "Firm Contractual Notice",
        labelFa = "اخطار قاطع قراردادی",
        shortLabel = "Firm Notice",
        legalWeightSummaryFa = "لحن الزام‌آور و استناد مستقیم به بندهای قرارداد؛ مسئولیت تاخیر یا عدم انطباق را به‌طور رسمی متوجه پیمانکار می‌کند."
    ),
    FINAL_WARNING(
        labelEn = "Final Warning before Penalty",
        labelFa = "اخطار نهایی پیش از جریمه/کسر",
        shortLabel = "Final Warning",
        legalWeightSummaryFa = "بالاترین سطح هشدار قراردادی؛ پیش‌نیاز قانونی برای کسر از صورت‌وضعیت (IPC)، صدور دستور توقف کار یا اعمال خسارت تاخیر."
    )
}

data class LetterToneVariant(
    val openingVerbPhrase: String,
    val actionDirectivePhrase: String,
    val closingClause: String,
    val persianLegalWeightNote: String
)

data class SmartLetterField(
    val key: String,
    val label: String,
    val defaultValue: String,
    val multiline: Boolean = false
)

data class SmartLetterTemplate(
    val id: String,
    val code: String,
    val title: String,
    val badge: String,
    val subtitle: String,
    val defaultSubject: String,
    val fields: List<SmartLetterField>,
    val openingBlocks: List<String>,
    val contractualRefBlocks: List<String>,
    val observationBlocks: List<String>,
    val actionDeadlineBlocks: List<String>,
    val closingBlocks: List<String>,
    val toneVariants: Map<LetterToneLevel, LetterToneVariant>
)
