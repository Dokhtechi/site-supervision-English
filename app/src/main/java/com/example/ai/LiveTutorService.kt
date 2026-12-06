package com.example.ai

import android.util.Log
import com.example.model.AiTutorEvaluation
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "LiveTutorService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class LiveTutorService {

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "grammarClarityFix" to Schema.string(
                description = "Corrected version of the engineer's draft fixing grammar, prepositions, and technical clarity while keeping their original intent."
            ),
            "naturalOnSiteEnglish" to Schema.string(
                description = "A polished, natural, confident on-site English response suitable for a Resident or Site Supervision Engineer working for an international consulting firm."
            ),
            "contractualFirmnessScore" to Schema.integer(
                description = "Score from 1 to 10 rating how professionally firm, objective, and contractually sound the user's draft is (1-3 too soft/risky, 4-6 moderate, 7-9 firm and diplomatic, 10 authoritative FIDIC-grade)."
            ),
            "firmnessLabel" to Schema.string(
                description = "Short label for the score, e.g., 'Too Soft', 'Needs Contractual Backing', 'Firm & Professional', 'Overly Confrontational'."
            ),
            "coachingNotes" to Schema.string(
                description = "2 to 3 concise sentences of practical coaching covering tone, civil engineering terminology, and contractual protection."
            ),
            "persianHint" to Schema.string(
                description = "1 to 2 concise sentences in natural Persian summarizing the key takeaway or phrase tip for an Iranian civil engineer."
            ),
            "contractorFollowUp" to Schema.string(
                description = "A realistic 1-2 sentence pushback or follow-up reply from the contractor so the user can continue practicing the conversation."
            )
        )
    )

    private val tutorSystemInstruction = content {
        text(
            "You are a senior Principal Resident Engineer and English communication coach for an international civil engineering consulting firm. " +
                "Your student is an intermediate English speaker preparing to work abroad as a Site Supervision / Resident Engineer. " +
                "Evaluate their spoken or written response to realistic civil site supervision scenarios (concrete/rebar, earthworks, QA/QC, HSE, IPCs, daily/monthly reports, MoMs, NCRs, Site Instructions, contractor negotiations). " +
                "Always encourage firm, calm, objective, FIDIC-aligned professionalism—never aggressive, never overly passive. " +
                "Use authentic terminology (Hold Point, ITP, BOQ, NCR, method statement, curing, FDT/MDD, Variation Order, retention, EOT)."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = evaluationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = tutorSystemInstruction
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = tutorSystemInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun evaluateResponse(
        siteSituation: String,
        engineerDraft: String,
        focusTopic: String
    ): AiTutorEvaluation {
        val prompt = """
            Focus Area: $focusTopic
            Site Situation / Contractor Statement:
            $siteSituation

            Resident Engineer's Draft Response:
            $engineerDraft

            Provide structured JSON coaching feedback and a realistic contractor follow-up line.
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        val cleanedJson = jsonString
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        if (cleanedJson.isBlank()) {
            throw IllegalStateException("AI Tutor returned an empty response.")
        }

        val json = JSONObject(cleanedJson)
        return AiTutorEvaluation(
            grammarClarityFix = json.optString("grammarClarityFix", engineerDraft),
            naturalOnSiteEnglish = json.optString("naturalOnSiteEnglish", engineerDraft),
            contractualFirmnessScore = json.optInt("contractualFirmnessScore", 6).coerceIn(1, 10),
            firmnessLabel = json.optString("firmnessLabel", "Professional Review"),
            coachingNotes = json.optString("coachingNotes", "Keep your response objective and anchored to the Contract clauses."),
            persianHint = json.optString("persianHint", "پاسخ خود را مستند، آرام و مبتنی بر بندهای قرارداد بیان کنید."),
            contractorFollowUp = json.optString("contractorFollowUp", "Understood, Engineer—we will review the specification and get back to you.")
        )
    }

    private val translationSchema = Schema.obj(
        properties = mapOf(
            "persianTranslation" to Schema.string(
                description = "Accurate, natural, professional Persian translation tailored for a civil engineering site supervision context."
            ),
            "engineeringNote" to Schema.string(
                description = "Brief 1-sentence Persian note explaining any technical civil engineering or FIDIC contractual nuance."
            )
        )
    )

    private val translatorInstruction = content {
        text(
            "You are an expert bilingual English-to-Persian civil engineering and FIDIC contract translator. " +
                "Translate the user's selected English word, phrase, or sentence into clear, fluent, technically accurate Persian."
        )
    }

    private fun buildTranslationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = translationSchema
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryTranslatorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildTranslationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = translatorInstruction
        )
    }

    private val fallbackTranslatorModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildTranslationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = translatorInstruction
        )
    }

    suspend fun translateToPersian(selectedText: String): Pair<String, String> {
        val prompt = "Translate this civil engineering English text into natural Persian:\n\"$selectedText\""
        val jsonString = try {
            withTimeout(18_000L) {
                val buf = StringBuilder()
                primaryTranslatorModel.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
                buf.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e !is TimeoutCancellationException && !isTransientAiFailure(e)) throw e
            withTimeout(25_000L) {
                val buf = StringBuilder()
                fallbackTranslatorModel.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
                buf.toString()
            }
        }
        val cleanedJson = jsonString
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleanedJson)
        return obj.optString("persianTranslation", selectedText) to obj.optString("engineeringNote", "")
    }
}
