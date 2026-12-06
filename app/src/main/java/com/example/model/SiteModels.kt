package com.example.model

enum class PhraseCategory(val label: String, val shortLabel: String) {
    CONCRETE_REBAR("Concrete & Rebar", "Concrete"),
    EARTHWORKS("Earthworks & Compaction", "Earthworks"),
    QA_QC("QA/QC & Testing", "QA/QC"),
    HSE_SAFETY("HSE & Safety", "HSE"),
    MEETINGS_NEGOTIATION("Meetings & Negotiation", "Meetings"),
    PAYMENTS_CLAIMS("Payments & Claims", "IPC & Claims"),
    LETTERS_NOTICES("Letters & Formal Notices", "Letters")
}

data class SitePhrase(
    val id: String,
    val category: PhraseCategory,
    val term: String,
    val pronunciationGuide: String,
    val exampleSentence: String,
    val persianNote: String,
    val diplomaticPhrasing: String,
    val firmPhrasing: String,
    val isLetterFormula: Boolean = false
)

data class RoleplayOption(
    val id: String,
    val label: String,
    val toneTag: String,
    val replyText: String,
    val coachingFeedback: String,
    val isOptimal: Boolean
)

data class RoleplayTurn(
    val turnNumber: Int,
    val contractorLine: String,
    val situationCue: String,
    val options: List<RoleplayOption>,
    val modelProfessionalReply: String,
    val persianCoachingNote: String,
    val speakingPrompt: String
)

data class RoleplayScenario(
    val id: String,
    val title: String,
    val category: PhraseCategory,
    val difficulty: String,
    val estimatedMinutes: Int,
    val contextSummary: String,
    val contractorRole: String,
    val objective: String,
    val keyVocab: List<String>,
    val turns: List<RoleplayTurn>
)

enum class ChecklistGroup(val title: String, val subtitle: String) {
    IPC_REVIEW(
        "IPC Review Checklist",
        "Verify quantities, QA/QC hold points, and deductions before certifying payment."
    ),
    REPORT_REVIEW(
        "Daily & Monthly Report Audit",
        "Cross-check site progress logs, manpower, tests, and schedule variances."
    )
}

data class ChecklistItemSpec(
    val key: String,
    val group: ChecklistGroup,
    val title: String,
    val detail: String,
    val redFlag: String
)

data class TemplateField(
    val key: String,
    val label: String,
    val placeholder: String,
    val defaultValue: String,
    val multiline: Boolean = false
)

data class DocumentTemplate(
    val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val fields: List<TemplateField>,
    val renderDocument: (Map<String, String>) -> String
)

data class NegotiationScript(
    val id: String,
    val topic: String,
    val contractorPushback: String,
    val firmDiplomaticReply: String,
    val contractualAnchor: String,
    val avoidSaying: String,
    val persianTip: String
)

data class QuickDrill(
    val id: String,
    val focusArea: String,
    val prompt: String,
    val contractorQuote: String,
    val choices: List<RoleplayOption>,
    val takeaway: String,
    val persianTip: String
)

data class AiTutorEvaluation(
    val grammarClarityFix: String,
    val naturalOnSiteEnglish: String,
    val contractualFirmnessScore: Int,
    val firmnessLabel: String,
    val coachingNotes: String,
    val persianHint: String,
    val contractorFollowUp: String
)

data class CourseVocabItem(
    val id: String,
    val month: Int,
    val lesson: Int,
    val session: Int,
    val topic: String,
    val term: String,
    val pronunciation: String,
    val persian: String,
    val collocations: List<String>,
    val collocationPersian: List<String> = emptyList(),
    val example: String
)

data class CourseSentenceItem(
    val id: String,
    val month: Int,
    val lesson: Int,
    val session: Int,
    val topic: String,
    val context: String,
    val english: String,
    val pronunciation: String,
    val persian: String
)

data class WeeklyMomItem(
    val itemNo: String,
    val category: String,
    val discussion: String,
    val actionBy: String,
    val dueDate: String,
    val status: String
)

data class WeeklyMom(
    val id: String,
    val week: Int,
    val code: String,
    val phase: String,
    val title: String,
    val dateLabel: String,
    val venue: String,
    val chairperson: String,
    val attendees: List<String>,
    val summary: String,
    val items: List<WeeklyMomItem>,
    val usefulPhrases: List<String>
)

enum class AppTab(val label: String) {
    HOME("Home"),
    FIELD_QUICK("Field Quick"),
    VOCAB("Vocab"),
    MOMS("MoMs"),
    ROLEPLAY("Speak"),
    DOCS("Docs"),
    PHRASEBOOK("Phrases")
}
