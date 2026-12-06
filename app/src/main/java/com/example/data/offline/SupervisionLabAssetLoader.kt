package com.example.data.offline

import android.content.Context
import android.util.Log
import com.example.model.BoqLineItem
import com.example.model.IpcAuditCase
import com.example.model.IpcAuditOption
import com.example.model.LetterToneLevel
import com.example.model.LetterToneVariant
import com.example.model.NegotiationChoice
import com.example.model.NegotiationSimScenario
import com.example.model.NegotiationToneType
import com.example.model.NegotiationTurn
import com.example.model.RedPenCategory
import com.example.model.RedPenPhrase
import com.example.model.SmartLetterField
import com.example.model.SmartLetterTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val LAB_LOADER_TAG = "SupervisionLabLoader"

data class IpcAuditLabBundle(
    val cases: List<IpcAuditCase>,
    val redPenPhrases: List<RedPenPhrase>
)

object SupervisionLabAssetLoader {

    @Volatile
    private var cachedNegotiationScenarios: List<NegotiationSimScenario>? = null

    @Volatile
    private var cachedIpcAuditLab: IpcAuditLabBundle? = null

    @Volatile
    private var cachedSmartLetters: List<SmartLetterTemplate>? = null

    suspend fun loadNegotiationScenarios(context: Context): List<NegotiationSimScenario> {
        cachedNegotiationScenarios?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedNegotiationScenarios?.let { return@withContext it }
            val loaded = runCatching {
                val raw = context.assets.open("negotiation_scenarios.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                parseNegotiationScenarios(raw)
            }.onFailure { e ->
                Log.w(LAB_LOADER_TAG, "Failed to load negotiation_scenarios.json", e)
            }.getOrDefault(emptyList())
            if (loaded.isNotEmpty()) cachedNegotiationScenarios = loaded
            loaded
        }
    }

    internal fun parseNegotiationScenarios(rawJson: String): List<NegotiationSimScenario> {
        val arr = JSONArray(rawJson)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val title = obj.optString("title").trim()
                if (id.isEmpty() || title.isEmpty()) continue

                val turnsArr = obj.optJSONArray("turns") ?: continue
                val turns = buildList {
                    for (t in 0 until turnsArr.length()) {
                        val tObj = turnsArr.optJSONObject(t) ?: continue
                        val choicesArr = tObj.optJSONArray("choices") ?: continue
                        val choices = buildList {
                            for (c in 0 until choicesArr.length()) {
                                val cObj = choicesArr.optJSONObject(c) ?: continue
                                val toneName = cObj.optString("toneType", NegotiationToneType.FIRM_DIPLOMATIC.name)
                                val toneType = runCatching { NegotiationToneType.valueOf(toneName) }
                                    .getOrDefault(NegotiationToneType.FIRM_DIPLOMATIC)
                                add(
                                    NegotiationChoice(
                                        id = cObj.optString("id", "${id}_t${t}_c$c"),
                                        toneType = toneType,
                                        replyText = cObj.optString("replyText", ""),
                                        consequenceAnalysis = cObj.optString("consequenceAnalysis", ""),
                                        isIdeal = cObj.optBoolean("isIdeal", false)
                                    )
                                )
                            }
                        }
                        if (choices.isEmpty()) continue
                        add(
                            NegotiationTurn(
                                turnNumber = tObj.optInt("turnNumber", t + 1),
                                contractorStatement = tObj.optString("contractorStatement", ""),
                                choices = choices,
                                whyIdealWorks = tObj.optString("whyIdealWorks", ""),
                                keyContractualPhrases = tObj.optJSONArray("keyContractualPhrases").toStringList(),
                                modelIntermediateReply = tObj.optString("modelIntermediateReply", ""),
                                persianCoachingNote = tObj.optString("persianCoachingNote", ""),
                                selfCheckRubric = tObj.optJSONArray("selfCheckRubric").toStringList()
                            )
                        )
                    }
                }
                if (turns.isEmpty()) continue
                add(
                    NegotiationSimScenario(
                        id = id,
                        number = obj.optInt("number", i + 1),
                        title = title,
                        categoryTag = obj.optString("categoryTag", "Site Negotiation"),
                        contractorRole = obj.optString("contractorRole", "Contractor's Representative"),
                        contractorWants = obj.optString("contractorWants", ""),
                        consultantDuty = obj.optString("consultantDuty", ""),
                        contractualClauseHint = obj.optString("contractualClauseHint", ""),
                        turns = turns
                    )
                )
            }
        }
    }

    suspend fun loadIpcAuditLab(context: Context): IpcAuditLabBundle {
        cachedIpcAuditLab?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedIpcAuditLab?.let { return@withContext it }
            val loaded = runCatching {
                val raw = context.assets.open("ipc_audit_lab.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                parseIpcAuditLab(raw)
            }.onFailure { e ->
                Log.w(LAB_LOADER_TAG, "Failed to load ipc_audit_lab.json", e)
            }.getOrDefault(IpcAuditLabBundle(emptyList(), emptyList()))
            if (loaded.cases.isNotEmpty() || loaded.redPenPhrases.isNotEmpty()) {
                cachedIpcAuditLab = loaded
            }
            loaded
        }
    }

    internal fun parseIpcAuditLab(rawJson: String): IpcAuditLabBundle {
        val root = JSONObject(rawJson)
        val casesArr = root.optJSONArray("cases")
        val cases = buildList {
            if (casesArr != null) {
                for (i in 0 until casesArr.length()) {
                    val obj = casesArr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    if (id.isEmpty()) continue

                    val boqArr = obj.optJSONArray("boqItems")
                    val boqItems = buildList {
                        if (boqArr != null) {
                            for (b in 0 until boqArr.length()) {
                                val bObj = boqArr.optJSONObject(b) ?: continue
                                add(
                                    BoqLineItem(
                                        itemNo = bObj.optString("itemNo", "${b + 1}"),
                                        description = bObj.optString("description", ""),
                                        unit = bObj.optString("unit", "LS"),
                                        contractQty = bObj.optDouble("contractQty", 0.0),
                                        previousQty = bObj.optDouble("previousQty", 0.0),
                                        claimedCurrentQty = bObj.optDouble("claimedCurrentQty", 0.0),
                                        unitRateUsd = bObj.optDouble("unitRateUsd", 0.0),
                                        siteStatusNote = bObj.optString("siteStatusNote", ""),
                                        hasDiscrepancy = bObj.optBoolean("hasDiscrepancy", false),
                                        discrepancyExplanation = bObj.optString("discrepancyExplanation", "")
                                    )
                                )
                            }
                        }
                    }

                    val optArr = obj.optJSONArray("auditCommentOptions")
                    val options = buildList {
                        if (optArr != null) {
                            for (o in 0 until optArr.length()) {
                                val oObj = optArr.optJSONObject(o) ?: continue
                                add(
                                    IpcAuditOption(
                                        id = oObj.optString("id", "${id}_opt_$o"),
                                        qualityTag = oObj.optString("qualityTag", "Option"),
                                        commentText = oObj.optString("commentText", ""),
                                        feedback = oObj.optString("feedback", ""),
                                        isCorrect = oObj.optBoolean("isCorrect", false)
                                    )
                                )
                            }
                        }
                    }

                    add(
                        IpcAuditCase(
                            id = id,
                            caseNumber = obj.optInt("caseNumber", i + 1),
                            title = obj.optString("title", "IPC Audit Case"),
                            ipcRef = obj.optString("ipcRef", "IPC"),
                            contractorName = obj.optString("contractorName", "Contractor"),
                            summaryContext = obj.optString("summaryContext", ""),
                            boqItems = boqItems,
                            discrepancyQuestion = obj.optString("discrepancyQuestion", ""),
                            auditCommentOptions = options,
                            persianAuditNote = obj.optString("persianAuditNote", ""),
                            recommendedRedPenComment = obj.optString("recommendedRedPenComment", "")
                        )
                    )
                }
            }
        }

        val phrasesArr = root.optJSONArray("redPenPhrases")
        val redPenPhrases = buildList {
            if (phrasesArr != null) {
                for (i in 0 until phrasesArr.length()) {
                    val pObj = phrasesArr.optJSONObject(i) ?: continue
                    val id = pObj.optString("id").trim()
                    if (id.isEmpty()) continue
                    val catName = pObj.optString("category", RedPenCategory.IPC_DEDUCTIONS.name)
                    val category = runCatching { RedPenCategory.valueOf(catName) }
                        .getOrDefault(RedPenCategory.IPC_DEDUCTIONS)
                    add(
                        RedPenPhrase(
                            id = id,
                            category = category,
                            title = pObj.optString("title", ""),
                            englishComment = pObj.optString("englishComment", ""),
                            persianWeightNote = pObj.optString("persianWeightNote", ""),
                            whenToUse = pObj.optString("whenToUse", "")
                        )
                    )
                }
            }
        }
        return IpcAuditLabBundle(cases = cases, redPenPhrases = redPenPhrases)
    }

    suspend fun loadSmartLetterTemplates(context: Context): List<SmartLetterTemplate> {
        cachedSmartLetters?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedSmartLetters?.let { return@withContext it }
            val loaded = runCatching {
                val raw = context.assets.open("letter_builder_templates.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                parseSmartLetterTemplates(raw)
            }.onFailure { e ->
                Log.w(LAB_LOADER_TAG, "Failed to load letter_builder_templates.json", e)
            }.getOrDefault(emptyList())
            if (loaded.isNotEmpty()) cachedSmartLetters = loaded
            loaded
        }
    }

    internal fun parseSmartLetterTemplates(rawJson: String): List<SmartLetterTemplate> {
        val arr = JSONArray(rawJson)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isEmpty()) continue

                val fieldsArr = obj.optJSONArray("fields")
                val fields = buildList {
                    if (fieldsArr != null) {
                        for (f in 0 until fieldsArr.length()) {
                            val fObj = fieldsArr.optJSONObject(f) ?: continue
                            add(
                                SmartLetterField(
                                    key = fObj.optString("key", "field_$f"),
                                    label = fObj.optString("label", "Field"),
                                    defaultValue = fObj.optString("defaultValue", ""),
                                    multiline = fObj.optBoolean("multiline", false)
                                )
                            )
                        }
                    }
                }

                val toneObj = obj.optJSONObject("toneVariants")
                val toneMap = buildMap {
                    LetterToneLevel.entries.forEach { level ->
                        val vObj = toneObj?.optJSONObject(level.name)
                        put(
                            level,
                            LetterToneVariant(
                                openingVerbPhrase = vObj?.optString("openingVerbPhrase", "Please be advised that")
                                    ?: "Please be advised that",
                                actionDirectivePhrase = vObj?.optString("actionDirectivePhrase", "You are instructed to")
                                    ?: "You are instructed to",
                                closingClause = vObj?.optString("closingClause", "Please confirm compliance.")
                                    ?: "Please confirm compliance.",
                                persianLegalWeightNote = vObj?.optString("persianLegalWeightNote", "") ?: ""
                            )
                        )
                    }
                }

                val openingBlocks = obj.optJSONArray("openingBlocks").toStringList().ifEmpty { listOf("With reference to {{location}},") }
                val contractualRefBlocks = obj.optJSONArray("contractualRefBlocks").toStringList().ifEmpty { listOf("Pursuant to {{clause}},") }
                val observationBlocks = obj.optJSONArray("observationBlocks").toStringList().ifEmpty { listOf("{{observation}}") }
                val actionDeadlineBlocks = obj.optJSONArray("actionDeadlineBlocks").toStringList().ifEmpty { listOf("rectify within {{deadline}}.") }
                val closingBlocks = obj.optJSONArray("closingBlocks").toStringList().ifEmpty { listOf("All rights under the Contract remain reserved.") }

                add(
                    SmartLetterTemplate(
                        id = id,
                        code = obj.optString("code", "LTR"),
                        title = obj.optString("title", "Site Letter"),
                        badge = obj.optString("badge", "LTR"),
                        subtitle = obj.optString("subtitle", ""),
                        defaultSubject = obj.optString("defaultSubject", "Site Notice – {{doc_ref}}"),
                        fields = fields,
                        openingBlocks = openingBlocks,
                        contractualRefBlocks = contractualRefBlocks,
                        observationBlocks = observationBlocks,
                        actionDeadlineBlocks = actionDeadlineBlocks,
                        closingBlocks = closingBlocks,
                        toneVariants = toneMap
                    )
                )
            }
        }
    }

    /**
     * Composes a cleanly formatted, export-ready formal Site Letter / Notice from modular blocks,
     * filled metadata fields, and the selected Tone & Firmness level.
     */
    fun renderSmartLetter(
        template: SmartLetterTemplate,
        fieldValues: Map<String, String>,
        tone: LetterToneLevel,
        openingIdx: Int,
        contractualIdx: Int,
        observationIdx: Int,
        actionIdx: Int,
        closingIdx: Int
    ): String {
        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date())
        fun resolvedField(key: String): String {
            return fieldValues[key]?.trim()?.takeIf { it.isNotBlank() }
                ?: template.fields.firstOrNull { it.key == key }?.defaultValue?.trim().orEmpty()
        }

        fun fill(text: String): String {
            var out = text
            template.fields.forEach { f ->
                val v = resolvedField(f.key)
                out = out.replace("{{${f.key}}}", v)
            }
            // Strip any accidental unresolved placeholder braces so exported letters are always clean
            return out.replace(Regex("\\{\\{[^}]+\\}\\}"), "[TBC]").trim()
        }

        val variant = template.toneVariants[tone] ?: template.toneVariants.values.first()
        val docRef = resolvedField("doc_ref").ifBlank { template.code }
        val contractor = resolvedField("contractor").ifBlank { "Contractor's Representative" }
        val location = resolvedField("location")
        val clause = resolvedField("clause")
        val deadline = resolvedField("deadline")

        val subject = fill(template.defaultSubject)
        val opening = fill(template.openingBlocks.getOrElse(openingIdx) { template.openingBlocks.first() })
        val contractual = fill(template.contractualRefBlocks.getOrElse(contractualIdx) { template.contractualRefBlocks.first() })
        val observation = fill(template.observationBlocks.getOrElse(observationIdx) { template.observationBlocks.first() })
        val actionRaw = fill(template.actionDeadlineBlocks.getOrElse(actionIdx) { template.actionDeadlineBlocks.first() })
        val closing = fill(template.closingBlocks.getOrElse(closingIdx) { template.closingBlocks.first() })
        val toneClosing = fill(variant.closingClause)

        val actionSentence = if (tone == LetterToneLevel.FINAL_WARNING &&
            variant.actionDirectivePhrase.startsWith("Failure to comply")
        ) {
            "You are strictly instructed to $actionRaw"
        } else {
            "${variant.actionDirectivePhrase} $actionRaw"
        }

        return buildString {
            appendLine("==================================================")
            appendLine("${template.title.uppercase(Locale.US)}")
            appendLine("==================================================")
            appendLine("REF NO.     : ${template.code}/$docRef")
            appendLine("DATE        : $dateStr")
            appendLine("TONE LEVEL  : ${tone.labelEn.uppercase(Locale.US)}")
            appendLine("TO          : $contractor")
            appendLine("FROM        : Resident Engineer (The Engineer's Representative)")
            if (location.isNotBlank()) {
                appendLine("LOCATION    : $location")
            }
            if (clause.isNotBlank()) {
                appendLine("CONTRACT REF: $clause")
            }
            if (deadline.isNotBlank()) {
                appendLine("DEADLINE    : $deadline")
            }
            appendLine("SUBJECT     : $subject")
            appendLine("--------------------------------------------------")
            appendLine()
            appendLine("Dear Sir,")
            appendLine()
            appendLine("1. OPENING & CONTEXT")
            appendLine("${variant.openingVerbPhrase} the following matter requires your attention. $opening")
            appendLine()
            appendLine("2. CONTRACTUAL REFERENCE")
            appendLine(contractual)
            appendLine()
            appendLine("3. FACTUAL SITE OBSERVATION")
            appendLine(observation)
            appendLine()
            appendLine("4. REQUIRED ACTION & DEADLINE")
            appendLine(actionSentence)
            appendLine()
            appendLine("5. CONTRACTUAL CLOSING")
            appendLine(toneClosing)
            appendLine(closing)
            appendLine()
            appendLine("Yours faithfully,")
            appendLine("Resident Engineer")
            appendLine("On behalf of the Consultant / Engineer")
        }.trim()
    }

    private fun JSONArray?.toStringList(): List<String> = buildList {
        if (this@toStringList == null) return@buildList
        for (i in 0 until length()) {
            val s = optString(i)
            if (s.isNotBlank()) add(s)
        }
    }
}
