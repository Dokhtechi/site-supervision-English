package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import java.util.Locale

private const val TTS_TAG = "OfflineSpeechPlayer"

enum class MaleVoiceAccent(val labelFa: String, val locale: Locale) {
    US("مردانه آمریکایی (US)", Locale.US),
    UK("مردانه بریتانیایی (UK)", Locale.UK)
}

/**
 * Natural-sounding, offline-ready Male English TTS player tuned for civil engineering speech.
 *
 * Key naturalness upgrades:
 * 1. Prefers Google Speech Services neural male voices (e.g., en-us-x-iom, tpd, iol, en-gb-x-rjs, gbd, gbb)
 *    and strictly filters out female/legacy robotic voices.
 * 2. Normalizes engineering units, symbols & abbreviations into natural spoken words (mm -> millimeters,
 *    MPa -> megapascals, m3 -> cubic meters, etc.) so sentences flow smoothly.
 * 3. Breaks multi-sentence text into clauses with natural 160ms breathing pauses (playSilentUtterance)
 *    instead of monotonous robotic continuous streams.
 * 4. Applies subtle acoustic pitch calibration ONLY if the device lacks a dedicated male voice pack.
 */
class OfflineSpeechPlayer(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var hasNativeMaleVoice = false
    private var preferredAccent: MaleVoiceAccent = MaleVoiceAccent.US
    private var activeVoiceSummary: String = "Natural Male English"
    private var triedFallbackEngine = false
    private var pendingSpeech: Pair<String, Boolean>? = null

    companion object {
        private const val GOOGLE_TTS_ENGINE = "com.google.android.tts"

        // High-quality Google Android Neural / WaveNet MALE voice signatures (ordered by naturalness)
        private val PREFERRED_US_MALE_TOKENS = listOf(
            "en-us-x-iom", // Warm, articulate neural US Male (top naturalness)
            "en-us-x-tpd", // Deep, authoritative neural US Male
            "en-us-x-iol", // Clear professional US Male
            "en-us-x-sfb",
            "en-us-x-tpa"
        )
        private val PREFERRED_UK_MALE_TOKENS = listOf(
            "en-gb-x-rjs", // Rich, natural neural UK Male
            "en-gb-x-gbd", // Warm engineering consultant UK Male
            "en-gb-x-gbb"  // Crisp clear UK Male
        )
        private val PREFERRED_OTHER_EN_MALE_TOKENS = listOf(
            "en-au-x-aud",
            "en-au-x-aub",
            "en-in-x-end",
            "en-in-x-ene"
        )

        // Known female voice markers to strictly avoid
        private val KNOWN_FEMALE_TOKENS = listOf(
            "female", "woman", "girl",
            "en-us-x-sfg", "en-us-x-tpf", "en-us-x-tpc", "en-us-x-iob", "en-us-x-iog",
            "en-gb-x-gba", "en-gb-x-gbc", "en-gb-x-gbg", "en-gb-x-fis",
            "en-au-x-aua", "en-au-x-auc", "en-in-x-ena", "en-in-x-enc",
            "samantha", "karen", "victoria", "zoe", "aria", "jenny", "joanna", "amy", "emma"
        )

        // Generic male name hints across OEM engines (Samsung, Microsoft, Pico, etc.)
        private val GENERIC_MALE_HINTS = listOf(
            "male", "#male", "_m_", "-m-", "david", "mark", "daniel", "george",
            "arthur", "oliver", "andrew", "brian", "ryan", "guy", "matthew", "james"
        )

        /**
         * Converts civil engineering abbreviations, units, and dense punctuation into natural
         * human-readable spoken English so TTS prosody flows smoothly without robotic stumbles.
         */
        internal fun naturalizeForSpeech(raw: String): String {
            var s = raw
                .replace("“", "")
                .replace("”", "")
                .replace("\"", "")
                .replace("•", "")
                .replace("—", ", ")
                .replace("–", ", ")
                .replace(" | ", ", ")
                .replace(" / ", " or ")
                .replace(" & ", " and ")

            // Expand engineering units when preceded by numbers (e.g., "150 mm" -> "150 millimeters")
            s = s.replace(Regex("(\\d)\\s*mm\\b"), "$1 millimeters")
            s = s.replace(Regex("(\\d)\\s*cm\\b"), "$1 centimeters")
            s = s.replace(Regex("(\\d)\\s*MPa\\b"), "$1 megapascals")
            s = s.replace(Regex("(\\d)\\s*kPa\\b"), "$1 kilopascals")
            s = s.replace(Regex("(\\d)\\s*kN\\b"), "$1 kilonewtons")
            s = s.replace(Regex("(\\d)\\s*kg/m(?:³|3\\b)"), "$1 kilograms per cubic meter")
            s = s.replace(Regex("(\\d)\\s*m(?:³|3\\b)"), "$1 cubic meters")
            s = s.replace(Regex("(\\d)\\s*m(?:²|2\\b)"), "$1 square meters")

            // Expand common formal/site abbreviations into natural spoken words
            s = s.replace(Regex("\\bw/c\\b", RegexOption.IGNORE_CASE), "water cement")
            s = s.replace(Regex("\\be\\.g\\.\\b", RegexOption.IGNORE_CASE), "for example,")
            s = s.replace(Regex("\\bi\\.e\\.\\b", RegexOption.IGNORE_CASE), "that is,")
            s = s.replace(Regex("\\bvs\\.\\b", RegexOption.IGNORE_CASE), "versus")
            s = s.replace(Regex("\\bNo\\.\\s*(?=\\d)"), "Number ")
            s = s.replace(Regex("\\bRef:\\s*"), "Reference, ")
            s = s.replace(Regex("\\bRev\\.\\s*"), "Revision ")
            s = s.replace(Regex("\\bMoM\\b"), "Minutes of Meeting")

            // Clean extra whitespace
            return s.replace(Regex("\\s+"), " ").trim()
        }
    }

    init {
        // Prefer Google TTS engine for natural neural male voices, falling back to system default if unavailable
        tts = try {
            TextToSpeech(appContext, this, GOOGLE_TTS_ENGINE)
        } catch (_: Exception) {
            triedFallbackEngine = true
            TextToSpeech(appContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            if (!triedFallbackEngine) {
                triedFallbackEngine = true
                tts?.shutdown()
                tts = TextToSpeech(appContext, this)
            }
            return
        }

        val engine = tts ?: return
        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        configureNaturalMaleVoice(engine)
        pendingSpeech?.let { (queuedText, queuedSlow) ->
            pendingSpeech = null
            speak(queuedText, queuedSlow)
        }
    }

    fun setAccent(accent: MaleVoiceAccent) {
        preferredAccent = accent
        tts?.let { if (isReady) configureNaturalMaleVoice(it) }
    }

    fun getAccent(): MaleVoiceAccent = preferredAccent

    fun getActiveVoiceSummary(): String = activeVoiceSummary

    private fun configureNaturalMaleVoice(engine: TextToSpeech) {
        val targetLocale = preferredAccent.locale
        val langResult = engine.setLanguage(targetLocale)
        val fallbackResult = if (langResult == TextToSpeech.LANG_MISSING_DATA ||
            langResult == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            engine.setLanguage(Locale.US)
        } else {
            langResult
        }

        isReady = fallbackResult != TextToSpeech.LANG_MISSING_DATA &&
            fallbackResult != TextToSpeech.LANG_NOT_SUPPORTED

        if (!isReady) return

        val voices = try {
            engine.voices.orEmpty()
        } catch (e: Exception) {
            Log.w(TTS_TAG, "Unable to enumerate TTS voices", e)
            emptySet()
        }

        val bestMale = pickBestNaturalMaleVoice(voices, preferredAccent)
        if (bestMale != null) {
            val applied = engine.setVoice(bestMale)
            if (applied == TextToSpeech.SUCCESS) {
                hasNativeMaleVoice = true
                // Subtle warmth without distorting a natural male voice
                engine.setPitch(0.96f)
                engine.setSpeechRate(0.94f)
                activeVoiceSummary = "${preferredAccent.labelFa} (${bestMale.name.substringAfterLast('-')})"
                Log.d(TTS_TAG, "Selected natural male voice: ${bestMale.name} (quality=${bestMale.quality}, net=${bestMale.isNetworkConnectionRequired})")
                return
            }
        }

        // Graceful acoustic fallback if the device only has a single default voice installed
        hasNativeMaleVoice = false
        engine.setPitch(0.80f)
        engine.setSpeechRate(0.93f)
        activeVoiceSummary = "${preferredAccent.labelFa} (تن صدای مردانه)"
        Log.d(TTS_TAG, "No dedicated male voice pack found; applied warm male pitch calibration (0.80f)")
    }

    private fun pickBestNaturalMaleVoice(
        voices: Set<Voice>,
        accent: MaleVoiceAccent
    ): Voice? {
        val englishVoices = voices.filter { voice ->
            val lang = voice.locale?.language?.lowercase(Locale.ROOT)
            lang == "en"
        }
        if (englishVoices.isEmpty()) return null

        val primaryTokens = if (accent == MaleVoiceAccent.US) PREFERRED_US_MALE_TOKENS else PREFERRED_UK_MALE_TOKENS
        val secondaryTokens = if (accent == MaleVoiceAccent.US) PREFERRED_UK_MALE_TOKENS else PREFERRED_US_MALE_TOKENS

        var bestVoice: Voice? = null
        var bestScore = Int.MIN_VALUE

        for (voice in englishVoices) {
            val features = voice.features.orEmpty()
            // Never pick a voice whose pack is not installed on the device
            if (features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue

            val nameLower = voice.name.lowercase(Locale.ROOT)
            val featuresLower = features.joinToString(" ").lowercase(Locale.ROOT)
            val combined = "$nameLower $featuresLower"

            // Skip explicitly female voices
            if (KNOWN_FEMALE_TOKENS.any { combined.contains(it) }) continue

            val isPrimaryMale = primaryTokens.any { nameLower.contains(it) }
            val isSecondaryMale = secondaryTokens.any { nameLower.contains(it) }
            val isOtherMale = PREFERRED_OTHER_EN_MALE_TOKENS.any { nameLower.contains(it) }
            val isGenericMale = GENERIC_MALE_HINTS.any { combined.contains(it) }

            // Require positive male identification so we never accidentally pick an unlabeled female voice
            if (!isPrimaryMale && !isSecondaryMale && !isOtherMale && !isGenericMale) continue

            var score = 0
            if (isPrimaryMale) {
                score += 1200 - primaryTokens.indexOfFirst { nameLower.contains(it) }.coerceAtLeast(0) * 30
            } else if (isSecondaryMale) {
                score += 900 - secondaryTokens.indexOfFirst { nameLower.contains(it) }.coerceAtLeast(0) * 30
            } else if (isOtherMale) {
                score += 700
            } else if (isGenericMale) {
                score += 500
            }

            // Strongly reward natural high/very-high neural quality
            score += when {
                voice.quality >= Voice.QUALITY_VERY_HIGH -> 350
                voice.quality >= Voice.QUALITY_HIGH -> 260
                voice.quality >= Voice.QUALITY_NORMAL -> 120
                else -> 0
            }

            // Strongly prefer offline local installed voices so audio works instantaneously without internet
            if (!voice.isNetworkConnectionRequired) {
                score += 600
            }

            // Reward preferred locale country
            val country = voice.locale?.country?.uppercase(Locale.ROOT).orEmpty()
            if (country == accent.locale.country.uppercase(Locale.ROOT)) {
                score += 120
            } else if (country == "US" || country == "GB") {
                score += 80
            }

            // Penalize sluggish latency
            if (voice.latency >= Voice.LATENCY_HIGH) {
                score -= 90
            }

            if (score > bestScore) {
                bestScore = score
                bestVoice = voice
            }
        }

        return bestVoice
    }

    fun speak(text: String, slow: Boolean = false) {
        if (text.isBlank()) return
        val engine = tts
        if (engine == null || !isReady) {
            pendingSpeech = text to slow
            return
        }

        val cleaned = naturalizeForSpeech(text)
        if (cleaned.isBlank()) return

        val wordCount = cleaned.split(' ').count { it.isNotBlank() }
        // Slightly steadier articulation for isolated single vocabulary terms, conversational pace for sentences
        val targetRate = when {
            slow -> 0.78f
            wordCount <= 3 -> 0.89f
            else -> 0.95f
        }
        val targetPitch = if (hasNativeMaleVoice) 0.96f else 0.80f

        engine.setSpeechRate(targetRate)
        engine.setPitch(targetPitch)

        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
        }

        // Split long passages into natural sentence chunks with subtle 160ms breathing pauses
        val chunks = cleaned
            .split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val baseId = "siteeng_tts_${System.currentTimeMillis()}"
        runCatching {
            if (chunks.size <= 1) {
                engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, params, baseId)
            } else {
                chunks.forEachIndexed { index, sentence ->
                    val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    engine.speak(sentence, mode, params, "${baseId}_$index")
                    if (index < chunks.lastIndex) {
                        engine.playSilentUtterance(160L, TextToSpeech.QUEUE_ADD, "${baseId}_pause_$index")
                    }
                }
            }
        }.onFailure { e ->
            Log.w(TTS_TAG, "TTS speak failed gracefully", e)
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}

object DeviceActions {
    fun copyToClipboard(context: Context, label: String, text: String) {
        runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        }
    }

    fun readClipboardText(context: Context): String {
        return runCatching {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return ""
            val clip = clipboard.primaryClip ?: return ""
            if (clip.itemCount <= 0) return ""
            clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
        }.getOrDefault("")
    }

    fun sharePlainText(context: Context, subject: String, text: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(intent, "Share or Export Site Document")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    fun createSpeechInputIntent(prompt: String): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        }
    }

    fun openUrl(context: Context, url: String): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
