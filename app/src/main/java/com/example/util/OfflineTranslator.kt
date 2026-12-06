package com.example.util

import com.example.model.CourseSentenceItem
import com.example.model.CourseVocabItem
import com.example.model.SitePhrase

data class OfflineTranslationMatch(
    val english: String,
    val persian: String,
    val sourceLabel: String
)

data class OfflineTranslationResult(
    val exactMatch: OfflineTranslationMatch?,
    val relatedMatches: List<OfflineTranslationMatch>,
    val wordBreakdown: List<OfflineTranslationMatch> = emptyList()
)

object OfflineTranslator {

    // Small built-in emergency fallback glossary in case asset loading hasn't completed yet
    private val coreSiteGlossary: Map<String, String> = mapOf(
        "shall" to "باید / ملزم است (الزام قراردادی)",
        "contractor" to "پیمانکار",
        "consultant" to "مهندس مشاور",
        "employer" to "کارفرما",
        "engineer" to "مهندس مشاور / ناظر",
        "resident engineer" to "مهندس مقیم",
        "subcontractor" to "پیمانکار جزء",
        "submittal" to "مدرک فنی ارسالی (سابمیتال)",
        "hold point" to "نقطه توقف الزامی (توقف تا تایید کتبی)",
        "non-conformance" to "عدم انطباق فنی (NCR)",
        "ncr" to "گزارش عدم انطباق (NCR)",
        "wir" to "درخواست بازرسی کار (WIR)",
        "rfi" to "درخواست شفاف‌سازی فنی (RFI)",
        "ipc" to "گواهی پرداخت موقت / صورت‌وضعیت (IPC)",
        "boq" to "فهرست مقادیر و برآورد (BOQ)",
        "itp" to "برنامه بازرسی و آزمایش (ITP)",
        "toc" to "گواهی تحویل موقت (TOC)",
        "dlp" to "دوره تضمین و رفع نقص (DLP)",
        "eot" to "تمدید مدت پیمان (EOT)",
        "hse" to "ایمنی، بهداشت و محیط‌زیست (HSE)",
        "mep" to "تاسیسات مکانیکی، برقی و لوله‌کشی (MEP)",
        "subject to" to "مشروط به / منوط به",
        "without prejudice" to "بدون سلب یا خدشه به حقوق قراردادی",
        "in accordance with" to "مطابق با / بر اساس",
        "prior to" to "پیش از / قبل از",
        "as-built" to "نقشه چون‌ساخت (ازبیلت)",
        "method statement" to "روش اجرایی کار (Method Statement)",
        "toolbox talk" to "جلسه ایمنی صبحگاهی قبل از کار (TBT)",
        "stop work" to "دستور توقف فوری کار",
        "recovery program" to "برنامه زمان‌بندی جبرانی",
        "critical path" to "مسیر بحرانی برنامه زمان‌بندی",
        "liquidated damages" to "خسارت تاخیر قراردادی"
    )

    // Irregular inflections -> base lemma in offline_dict_en_fa.json
    private val irregularBaseMap: Map<String, String> = mapOf(
        "was" to "be",
        "were" to "be",
        "been" to "be",
        "being" to "be",
        "is" to "be",
        "are" to "be",
        "am" to "be",
        "has" to "have",
        "had" to "have",
        "having" to "have",
        "did" to "do",
        "done" to "do",
        "doing" to "do",
        "went" to "go",
        "gone" to "go",
        "made" to "make",
        "making" to "make",
        "taken" to "take",
        "took" to "take",
        "given" to "give",
        "gave" to "give",
        "found" to "find",
        "built" to "build",
        "sent" to "send",
        "spent" to "spend",
        "paid" to "pay",
        "said" to "say",
        "held" to "hold",
        "kept" to "keep",
        "left" to "leave",
        "met" to "meet",
        "led" to "lead",
        "set" to "set",
        "cut" to "cut",
        "put" to "put",
        "run" to "run",
        "ran" to "run",
        "seen" to "see",
        "saw" to "see",
        "shown" to "show",
        "written" to "write",
        "wrote" to "write",
        "driven" to "drive",
        "drove" to "drive",
        "broken" to "break",
        "broke" to "break",
        "fallen" to "fall",
        "fell" to "fall",
        "struck" to "strike",
        "withheld" to "withhold",
        "withdrawn" to "withdraw",
        "withdrew" to "withdraw",
        "submitted" to "submit",
        "stopped" to "stop",
        "planned" to "plan",
        "logged" to "log",
        "tagged" to "tag",
        "wrapped" to "wrap",
        "stripped" to "strip",
        "capped" to "cap",
        "tapped" to "tap",
        "pinned" to "pin",
        "skipped" to "skip",
        "criteria" to "criterion",
        "strata" to "stratum",
        "analyses" to "analysis",
        "indices" to "index",
        "vertices" to "vertex",
        "children" to "child",
        "men" to "man",
        "feet" to "foot"
    )

    // Minimal function words skipped only during multi-word breakdown (still translatable if selected directly)
    private val breakdownSkipWords: Set<String> = setOf(
        "a", "an", "the", "of", "to", "in", "on", "at", "by", "for", "and", "or", "as", "is", "are", "was", "were", "be", "been"
    )

    private fun lookupWordInDict(
        word: String,
        offlineDict: Map<String, String>
    ): String? {
        val w = word.lowercase().trim('-', '\'', '"', '.', ',', ';', ':', '(', ')', '[', ']', '!', '?')
        if (w.isEmpty()) return null

        // Direct lookup in bundled 2,800+ dictionary & core glossary
        offlineDict[w]?.let { return it }
        coreSiteGlossary[w]?.let { return it }

        // Irregular forms
        irregularBaseMap[w]?.let { base ->
            offlineDict[base]?.let { return it }
            coreSiteGlossary[base]?.let { return it }
        }

        // English morphological stemming
        val candidates = buildList {
            if (w.endsWith("'s") && w.length > 3) add(w.dropLast(2))
            if (w.endsWith("ies") && w.length > 4) add(w.dropLast(3) + "y")
            if (w.endsWith("ied") && w.length > 4) add(w.dropLast(3) + "y")
            if (w.endsWith("ves") && w.length > 4) {
                add(w.dropLast(3) + "f")
                add(w.dropLast(3) + "fe")
            }
            if (w.endsWith("es") && w.length > 3) add(w.dropLast(2))
            if (w.endsWith("s") && w.length > 2) add(w.dropLast(1))
            if (w.endsWith("ed") && w.length > 3) {
                add(w.dropLast(2))
                add(w.dropLast(1))
                if (w.length > 4 && w[w.length - 3] == w[w.length - 4]) {
                    add(w.dropLast(3))
                }
            }
            if (w.endsWith("ing") && w.length > 4) {
                add(w.dropLast(3))
                add(w.dropLast(3) + "e")
                if (w.length > 5 && w[w.length - 4] == w[w.length - 5]) {
                    add(w.dropLast(4))
                }
            }
            if (w.endsWith("ily") && w.length > 5) add(w.dropLast(3) + "y")
            if (w.endsWith("ly") && w.length > 4) add(w.dropLast(2))
            if (w.endsWith("er") && w.length > 4) {
                add(w.dropLast(2))
                add(w.dropLast(1))
            }
            if (w.endsWith("est") && w.length > 5) {
                add(w.dropLast(3))
                add(w.dropLast(2))
            }
            if (w.endsWith("ment") && w.length > 6) add(w.dropLast(4))
            if (w.endsWith("ness") && w.length > 6) add(w.dropLast(4))
            if (w.endsWith("tion") && w.length > 6) {
                add(w.dropLast(3) + "e")
                add(w.dropLast(4))
            }
        }

        for (cand in candidates) {
            offlineDict[cand]?.let { return it }
            coreSiteGlossary[cand]?.let { return it }
        }

        // Hyphenated compound word fallback (e.g. "water-cement", "non-compliant", "pre-pour")
        if ('-' in w) {
            val parts = w.split('-').filter { it.length >= 2 }
            if (parts.size >= 2) {
                val translatedParts = parts.mapNotNull { part ->
                    lookupWordInDict(part, offlineDict)
                }
                if (translatedParts.size == parts.size) {
                    return translatedParts.joinToString(" + ")
                }
            }
        }

        return null
    }

    fun lookup(
        rawQuery: String,
        vocabList: List<CourseVocabItem>,
        sentenceList: List<CourseSentenceItem>,
        phraseList: List<SitePhrase>,
        offlineDict: Map<String, String> = emptyMap()
    ): OfflineTranslationResult {
        val cleaned = rawQuery
            .trim()
            .trim('"', '\'', '.', ',', ';', ':', '(', ')', '!', '?', '•')
        if (cleaned.isBlank()) {
            return OfflineTranslationResult(null, emptyList(), emptyList())
        }

        val normalized = cleaned.lowercase().replace(Regex("\\s+"), " ")
        var exact: OfflineTranslationMatch? = null
        val related = LinkedHashMap<String, OfflineTranslationMatch>()

        // 1. Exact match in Course Vocab & Collocations
        for (v in vocabList) {
            val termLower = v.term.lowercase()
            val termBase = termLower.substringBefore("(").trim()
            if (termLower == normalized || termBase == normalized) {
                exact = OfflineTranslationMatch(v.term, v.persian, "لغت دوره · درس ${v.lesson}")
                break
            }
            v.collocations.forEachIndexed { idx, coll ->
                val fa = v.collocationPersian.getOrNull(idx).orEmpty()
                if (fa.isNotBlank() && coll.lowercase().trimEnd('.') == normalized) {
                    exact = OfflineTranslationMatch(coll, fa, "عبارت ترکیبی · درس ${v.lesson}")
                }
            }
            if (exact != null) break
        }

        // 2. Exact match in Key Site Sentences
        if (exact == null) {
            for (s in sentenceList) {
                val sClean = s.english.trim().trimEnd('.')
                if (sClean.equals(normalized, ignoreCase = true) ||
                    (cleaned.length >= 25 && s.english.contains(cleaned, ignoreCase = true))
                ) {
                    exact = OfflineTranslationMatch(s.english, s.persian, "جمله کلیدی · درس ${s.lesson}")
                    break
                }
            }
        }

        // 3. Exact match in Phrasebook (term, example, diplomatic, or firm sentence)
        if (exact == null) {
            for (p in phraseList) {
                if (p.term.equals(cleaned, ignoreCase = true)) {
                    exact = OfflineTranslationMatch(p.term, p.persianNote, "فرهنگ کارگاهی")
                    break
                }
                if (cleaned.length >= 20 && (
                        p.exampleSentence.contains(cleaned, ignoreCase = true) ||
                            p.diplomaticPhrasing.contains(cleaned, ignoreCase = true) ||
                            p.firmPhrasing.contains(cleaned, ignoreCase = true)
                        )
                ) {
                    exact = OfflineTranslationMatch(p.term, p.persianNote, "نکته فارسی فرهنگ کارگاهی")
                    break
                }
            }
        }

        // 4. Exact match in Core Multi-word Glossary or Bundled 2,800+ Offline Dictionary (with stemming!)
        if (exact == null) {
            coreSiteGlossary[normalized]?.let { fa ->
                exact = OfflineTranslationMatch(cleaned, fa, "واژه‌نامه آفلاین کارگاه")
            }
        }
        if (exact == null && !normalized.contains(' ')) {
            lookupWordInDict(normalized, offlineDict)?.let { fa ->
                exact = OfflineTranslationMatch(cleaned, fa, "دیکشنری تخصصی آفلاین")
            }
        } else if (exact == null) {
            // Also check direct multi-word phrase match in offlineDict
            offlineDict[normalized]?.let { fa ->
                exact = OfflineTranslationMatch(cleaned, fa, "دیکشنری تخصصی آفلاین")
            }
        }

        // Tokenize words preserving reading order
        val rawTokens = Regex("[A-Za-z]+(?:-[A-Za-z]+)*")
            .findAll(cleaned)
            .map { it.value }
            .toList()
        val lowerTokenSet = rawTokens.map { it.lowercase() }.toSet()

        // 5. Find related multi-word engineering terms & collocations inside the selection
        for (v in vocabList) {
            val base = v.term.substringBefore("(").trim()
            val baseLower = base.lowercase()
            val matchesMultiWord = baseLower.length >= 3 && (
                (baseLower.contains(' ') && normalized.contains(baseLower)) ||
                    (!baseLower.contains(' ') && lowerTokenSet.contains(baseLower)) ||
                    (rawTokens.size == 1 && baseLower.contains(normalized) && normalized.length >= 3)
                )
            if (matchesMultiWord) {
                related.putIfAbsent(baseLower, OfflineTranslationMatch(v.term, v.persian, "درس ${v.lesson}"))
            }
            v.collocations.forEachIndexed { idx, coll ->
                val fa = v.collocationPersian.getOrNull(idx).orEmpty()
                val collLower = coll.lowercase()
                if (fa.isNotBlank() && (
                        normalized.contains(collLower) ||
                            (rawTokens.size == 1 && normalized.length >= 4 && collLower.contains(normalized))
                        )
                ) {
                    related.putIfAbsent(collLower, OfflineTranslationMatch(coll, fa, "عبارت ترکیبی"))
                }
            }
            if (related.size >= 10) break
        }

        for ((eng, fa) in coreSiteGlossary) {
            if (eng.contains(' ') && normalized.contains(eng)) {
                related.putIfAbsent(eng, OfflineTranslationMatch(eng, fa, "اصطلاح قراردادی"))
            }
        }

        // 6. For multi-word phrases & full sentences (e.g., MoM clauses), build complete ordered offline word breakdown
        val breakdown = LinkedHashMap<String, OfflineTranslationMatch>()
        if (rawTokens.size >= 2) {
            for (token in rawTokens) {
                val low = token.lowercase()
                if (low.length < 2 || low in breakdownSkipWords) continue
                if (breakdown.containsKey(low)) continue
                val meaning = lookupWordInDict(low, offlineDict)
                if (meaning != null) {
                    breakdown[low] = OfflineTranslationMatch(
                        english = token,
                        persian = meaning,
                        sourceLabel = "دیکشنری آفلاین"
                    )
                }
            }
        }

        // If user selected a short 2-3 word phrase with no single exact match, synthesize a clear phrase summary
        if (exact == null && rawTokens.size in 2..3 && breakdown.isNotEmpty()) {
            val combinedFa = breakdown.values.joinToString(" · ") { "${it.english}: ${it.persian}" }
            exact = OfflineTranslationMatch(
                english = cleaned,
                persian = combinedFa,
                sourceLabel = "ترجمه ترکیبی آفلاین"
            )
        }

        val filteredRelated = related.values
            .filterNot { exact != null && it.english.equals(exact.english, ignoreCase = true) }
            .take(8)

        return OfflineTranslationResult(
            exactMatch = exact,
            relatedMatches = filteredRelated,
            wordBreakdown = breakdown.values.toList()
        )
    }
}
