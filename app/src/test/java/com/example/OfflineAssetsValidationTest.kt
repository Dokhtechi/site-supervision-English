package com.example

import com.example.model.LetterToneLevel
import com.example.model.NegotiationToneType
import com.example.model.RedPenCategory
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit test that strictly parses and validates EVERY bundled offline JSON asset
 * under app/src/main/assets/ without requiring an Android emulator or network connection.
 * Runs cleanly both locally and in GitHub Actions CI (`./gradlew test`).
 */
class OfflineAssetsValidationTest {

    private val expectedAssets = listOf(
        "vocab_q1.json",
        "vocab_q2.json",
        "vocab_q3.json",
        "vocab_q4.json",
        "sentences_q1.json",
        "sentences_q2.json",
        "sentences_q3.json",
        "sentences_q4.json",
        "moms_w1_27.json",
        "moms_w28_54.json",
        "offline_dict_en_fa.json",
        "negotiation_scenarios.json",
        "ipc_audit_lab.json",
        "letter_builder_templates.json"
    )

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate app/src/main/assets from working dir: ${File(".").absolutePath}")
    }

    @Test
    fun allExpectedOfflineJsonAssetsExistAndParseStrictly() {
        val assetsDir = resolveAssetsDir()
        for (fileName in expectedAssets) {
            val file = File(assetsDir, fileName)
            assertTrue("Missing required offline asset: $fileName", file.exists() && file.isFile)
            val raw = file.readText(Charsets.UTF_8)
            assertTrue("Offline asset is blank: $fileName", raw.isNotBlank())
            val parsed = StrictJsonParser(raw).parseRoot()
            assertNotNull("Parsed JSON root was null for $fileName", parsed)
        }
    }

    @Test
    fun courseVocabAssetsContainValidStructuredEntries() {
        val assetsDir = resolveAssetsDir()
        var totalVocab = 0
        for (q in 1..4) {
            val file = File(assetsDir, "vocab_q$q.json")
            val list = StrictJsonParser(file.readText(Charsets.UTF_8)).parseRoot() as List<*>
            assertTrue("vocab_q$q.json must be non-empty", list.isNotEmpty())
            totalVocab += list.size
            for (item in list) {
                val obj = item as Map<*, *>
                assertTrue("vocab term blank in q$q", (obj["term"] as? String).orEmpty().isNotBlank())
                assertTrue("vocab persian blank in q$q", (obj["persian"] as? String).orEmpty().isNotBlank())
                val month = (obj["month"] as? Number)?.toInt() ?: 0
                assertTrue("vocab month out of 1..12 in q$q: $month", month in 1..12)
            }
        }
        assertTrue("Expected at least 300 total course vocabulary items, got $totalVocab", totalVocab >= 300)
    }

    @Test
    fun courseSentenceAssetsContainValidStructuredEntries() {
        val assetsDir = resolveAssetsDir()
        var totalSentences = 0
        for (q in 1..4) {
            val file = File(assetsDir, "sentences_q$q.json")
            val list = StrictJsonParser(file.readText(Charsets.UTF_8)).parseRoot() as List<*>
            assertTrue("sentences_q$q.json must be non-empty", list.isNotEmpty())
            totalSentences += list.size
            for (item in list) {
                val obj = item as Map<*, *>
                assertTrue("sentence english blank in q$q", (obj["english"] as? String).orEmpty().isNotBlank())
                assertTrue("sentence persian blank in q$q", (obj["persian"] as? String).orEmpty().isNotBlank())
            }
        }
        assertTrue("Expected at least 200 total course sentences, got $totalSentences", totalSentences >= 200)
    }

    @Test
    fun weeklyMomsCoverAll54Weeks() {
        val assetsDir = resolveAssetsDir()
        val firstHalf = StrictJsonParser(File(assetsDir, "moms_w1_27.json").readText(Charsets.UTF_8)).parseRoot() as List<*>
        val secondHalf = StrictJsonParser(File(assetsDir, "moms_w28_54.json").readText(Charsets.UTF_8)).parseRoot() as List<*>
        val combined = firstHalf + secondHalf
        assertEquals("Expected exactly 54 weekly MoM templates", 54, combined.size)

        val weeks = combined.map { ((it as Map<*, *>)["week"] as Number).toInt() }.toSet()
        assertEquals("Weekly MoMs must cover weeks 1..54 uniquely", (1..54).toSet(), weeks)
    }

    @Test
    fun offlineDictionaryIsComprehensiveAndClean() {
        val assetsDir = resolveAssetsDir()
        val dict = StrictJsonParser(File(assetsDir, "offline_dict_en_fa.json").readText(Charsets.UTF_8)).parseRoot() as Map<*, *>
        assertTrue("Expected >= 2500 dictionary entries, got ${dict.size}", dict.size >= 2500)
        assertFalse("Expected non-blank translation for 'concrete'", (dict["concrete"] as? String).orEmpty().isBlank())
        assertFalse("Expected non-blank translation for 'contractor'", (dict["contractor"] as? String).orEmpty().isBlank())
    }

    @Test
    fun negotiationSimulatorHas8CompleteScenariosWithValidSchema() {
        val assetsDir = resolveAssetsDir()
        val scenarios = StrictJsonParser(
            File(assetsDir, "negotiation_scenarios.json").readText(Charsets.UTF_8)
        ).parseRoot() as List<*>
        assertEquals("Expected 8 contractor negotiation scenarios", 8, scenarios.size)

        val validToneTypes = NegotiationToneType.entries.map { it.name }.toSet()
        val seenScenarioIds = mutableSetOf<String>()
        val requiredScenarioStrings = listOf(
            "id", "title", "categoryTag", "contractorRole",
            "contractorWants", "consultantDuty", "contractualClauseHint"
        )

        for (raw in scenarios) {
            val s = raw as Map<*, *>
            val id = requireNonBlankString(s, "id", "negotiation_scenarios.json")
            assertTrue("Duplicate negotiation scenario id: $id", seenScenarioIds.add(id))
            assertTrue("Scenario $id missing positive number", ((s["number"] as? Number)?.toInt() ?: 0) > 0)
            for (key in requiredScenarioStrings) {
                requireNonBlankString(s, key, "scenario $id")
            }

            val turns = s["turns"] as List<*>
            assertTrue("Negotiation scenario $id must have >= 2 turns", turns.size >= 2)
            for ((turnIdx, tRaw) in turns.withIndex()) {
                val t = tRaw as Map<*, *>
                val turnCtx = "scenario $id turn ${turnIdx + 1}"
                assertTrue("$turnCtx missing positive turnNumber", ((t["turnNumber"] as? Number)?.toInt() ?: 0) > 0)
                requireNonBlankString(t, "contractorStatement", turnCtx)
                requireNonBlankString(t, "whyIdealWorks", turnCtx)
                requireNonBlankString(t, "modelIntermediateReply", turnCtx)
                requireNonBlankString(t, "persianCoachingNote", turnCtx)

                val keyPhrases = t["keyContractualPhrases"] as? List<*>
                assertTrue("$turnCtx must have non-empty keyContractualPhrases", !keyPhrases.isNullOrEmpty())
                val rubric = t["selfCheckRubric"] as? List<*>
                assertTrue("$turnCtx must have non-empty selfCheckRubric", !rubric.isNullOrEmpty())

                val choices = t["choices"] as List<*>
                assertEquals("$turnCtx should have 3 choices", 3, choices.size)
                var idealCount = 0
                val seenChoiceIds = mutableSetOf<String>()
                for (cRaw in choices) {
                    val c = cRaw as Map<*, *>
                    val cid = requireNonBlankString(c, "id", "$turnCtx choice")
                    assertTrue("Duplicate choice id $cid in $turnCtx", seenChoiceIds.add(cid))
                    val tone = requireNonBlankString(c, "toneType", "$turnCtx choice $cid")
                    assertTrue("Invalid NegotiationToneType '$tone' in $turnCtx", tone in validToneTypes)
                    requireNonBlankString(c, "replyText", "$turnCtx choice $cid")
                    requireNonBlankString(c, "consequenceAnalysis", "$turnCtx choice $cid")
                    assertTrue("Missing boolean isIdeal in $turnCtx choice $cid", c["isIdeal"] is Boolean)
                    if (c["isIdeal"] == true) idealCount++
                }
                assertEquals("$turnCtx must have exactly 1 ideal choice", 1, idealCount)
            }
        }
    }

    @Test
    fun ipcAuditLabHasCasesAndRedPenPhrasesWithValidSchema() {
        val assetsDir = resolveAssetsDir()
        val root = StrictJsonParser(
            File(assetsDir, "ipc_audit_lab.json").readText(Charsets.UTF_8)
        ).parseRoot() as Map<*, *>
        val cases = root["cases"] as List<*>
        val phrases = root["redPenPhrases"] as List<*>
        assertEquals("Expected 4 Mini-IPC audit cases", 4, cases.size)
        assertTrue("Expected >= 20 consultant red-pen phrases, got ${phrases.size}", phrases.size >= 20)

        val seenCaseIds = mutableSetOf<String>()
        val requiredCaseStrings = listOf(
            "id", "title", "ipcRef", "contractorName", "summaryContext",
            "discrepancyQuestion", "persianAuditNote", "recommendedRedPenComment"
        )
        for (cRaw in cases) {
            val c = cRaw as Map<*, *>
            val cid = requireNonBlankString(c, "id", "ipc_audit_lab.json case")
            assertTrue("Duplicate IPC case id: $cid", seenCaseIds.add(cid))
            assertTrue("IPC case $cid missing positive caseNumber", ((c["caseNumber"] as? Number)?.toInt() ?: 0) > 0)
            for (key in requiredCaseStrings) {
                requireNonBlankString(c, key, "IPC case $cid")
            }

            val boqItems = c["boqItems"] as List<*>
            assertTrue("IPC case $cid must contain >= 2 boqItems", boqItems.size >= 2)
            var discrepancyCount = 0
            for (bRaw in boqItems) {
                val b = bRaw as Map<*, *>
                val itemNo = requireNonBlankString(b, "itemNo", "IPC case $cid boqItem")
                requireNonBlankString(b, "description", "IPC case $cid item $itemNo")
                requireNonBlankString(b, "unit", "IPC case $cid item $itemNo")
                requireNonBlankString(b, "siteStatusNote", "IPC case $cid item $itemNo")
                requireNonBlankString(b, "discrepancyExplanation", "IPC case $cid item $itemNo")
                assertTrue("contractQty must be numeric in $cid/$itemNo", b["contractQty"] is Number)
                assertTrue("previousQty must be numeric in $cid/$itemNo", b["previousQty"] is Number)
                assertTrue("claimedCurrentQty must be numeric in $cid/$itemNo", b["claimedCurrentQty"] is Number)
                assertTrue("unitRateUsd must be numeric in $cid/$itemNo", b["unitRateUsd"] is Number)
                assertTrue("hasDiscrepancy must be boolean in $cid/$itemNo", b["hasDiscrepancy"] is Boolean)
                if (b["hasDiscrepancy"] == true) discrepancyCount++
            }
            assertTrue("IPC case $cid must flag at least 1 discrepancy item", discrepancyCount >= 1)

            val options = c["auditCommentOptions"] as List<*>
            assertTrue("IPC case $cid must contain >= 3 auditCommentOptions", options.size >= 3)
            var correctCount = 0
            for (oRaw in options) {
                val o = oRaw as Map<*, *>
                val oid = requireNonBlankString(o, "id", "IPC case $cid option")
                requireNonBlankString(o, "qualityTag", "IPC case $cid option $oid")
                requireNonBlankString(o, "commentText", "IPC case $cid option $oid")
                requireNonBlankString(o, "feedback", "IPC case $cid option $oid")
                assertTrue("isCorrect must be boolean in $cid option $oid", o["isCorrect"] is Boolean)
                if (o["isCorrect"] == true) correctCount++
            }
            assertEquals("IPC case $cid must have exactly 1 correct audit option", 1, correctCount)
        }

        val validRedPenCategories = RedPenCategory.entries.map { it.name }.toSet()
        val seenPhraseIds = mutableSetOf<String>()
        for (pRaw in phrases) {
            val p = pRaw as Map<*, *>
            val pid = requireNonBlankString(p, "id", "redPenPhrases")
            assertTrue("Duplicate redPenPhrase id: $pid", seenPhraseIds.add(pid))
            val cat = requireNonBlankString(p, "category", "redPenPhrase $pid")
            assertTrue("Invalid RedPenCategory '$cat' in redPenPhrase $pid", cat in validRedPenCategories)
            requireNonBlankString(p, "title", "redPenPhrase $pid")
            requireNonBlankString(p, "englishComment", "redPenPhrase $pid")
            requireNonBlankString(p, "persianWeightNote", "redPenPhrase $pid")
            requireNonBlankString(p, "whenToUse", "redPenPhrase $pid")
        }
    }

    @Test
    fun smartLetterTemplatesHas6CompleteBuildersWithValidSchemaAndPlaceholders() {
        val assetsDir = resolveAssetsDir()
        val templates = StrictJsonParser(
            File(assetsDir, "letter_builder_templates.json").readText(Charsets.UTF_8)
        ).parseRoot() as List<*>
        assertEquals("Expected 6 smart letter templates", 6, templates.size)

        val expectedTones = LetterToneLevel.entries.map { it.name }.toSet()
        val placeholderRegex = Regex("\\{\\{([a-zA-Z0-9_]+)\\}\\}")
        val seenTemplateIds = mutableSetOf<String>()
        val requiredTemplateStrings = listOf("id", "code", "title", "badge", "subtitle", "defaultSubject")

        for (tRaw in templates) {
            val t = tRaw as Map<*, *>
            val tid = requireNonBlankString(t, "id", "letter_builder_templates.json")
            assertTrue("Duplicate letter template id: $tid", seenTemplateIds.add(tid))
            for (key in requiredTemplateStrings) {
                requireNonBlankString(t, key, "letter template $tid")
            }

            val fields = t["fields"] as List<*>
            assertTrue("Letter template $tid must have fields", fields.isNotEmpty())
            val definedFieldKeys = mutableSetOf<String>()
            for (fRaw in fields) {
                val f = fRaw as Map<*, *>
                val fKey = requireNonBlankString(f, "key", "letter template $tid field")
                assertTrue("Duplicate field key '$fKey' in template $tid", definedFieldKeys.add(fKey))
                requireNonBlankString(f, "label", "letter template $tid field $fKey")
                requireNonBlankString(f, "defaultValue", "letter template $tid field $fKey")
            }

            val blockKeys = listOf(
                "openingBlocks",
                "contractualRefBlocks",
                "observationBlocks",
                "actionDeadlineBlocks",
                "closingBlocks"
            )
            val allTemplatedTexts = mutableListOf(t["defaultSubject"] as String)
            for (bKey in blockKeys) {
                val blocks = t[bKey] as? List<*>
                assertTrue("Letter template $tid must have non-empty $bKey", !blocks.isNullOrEmpty())
                blocks!!.forEach { entry ->
                    val str = entry as? String
                    assertTrue("Blank entry in $tid.$bKey", !str.isNullOrBlank())
                    allTemplatedTexts.add(str!!)
                }
            }

            val toneVariants = t["toneVariants"] as Map<*, *>
            assertEquals("Letter template $tid must define all 3 LetterToneLevel keys", expectedTones, toneVariants.keys)
            for (toneKey in expectedTones) {
                val v = toneVariants[toneKey] as Map<*, *>
                requireNonBlankString(v, "openingVerbPhrase", "$tid.$toneKey")
                requireNonBlankString(v, "actionDirectivePhrase", "$tid.$toneKey")
                val closingClause = requireNonBlankString(v, "closingClause", "$tid.$toneKey")
                requireNonBlankString(v, "persianLegalWeightNote", "$tid.$toneKey")
                allTemplatedTexts.add(closingClause)
            }

            // Ensure every {{placeholder}} in subject, blocks, or tone closings maps to a real defined field
            for (text in allTemplatedTexts) {
                for (match in placeholderRegex.findAll(text)) {
                    val refKey = match.groupValues[1]
                    assertTrue(
                        "Template $tid references undefined placeholder '{{$refKey}}' (defined: $definedFieldKeys)",
                        refKey in definedFieldKeys
                    )
                }
            }
        }
    }

    private fun requireNonBlankString(obj: Map<*, *>, key: String, context: String): String {
        val value = obj[key] as? String
        assertTrue("Missing or blank required string '$key' in $context", !value.isNullOrBlank())
        return value!!
    }

    /**
     * Minimal strict RFC-8259 recursive-descent JSON parser so pure JVM tests validate
     * JSON syntax and structure directly with zero external runtime dependencies.
     */
    private class StrictJsonParser(private val src: String) {
        private var pos = 0

        fun parseRoot(): Any? {
            skipWhitespace()
            val value = parseValue()
            skipWhitespace()
            if (pos != src.length) {
                error("Unexpected trailing characters at index $pos")
            }
            return value
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= src.length) error("Unexpected end of JSON input")
            return when (src[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> error("Unexpected character '${src[pos]}' at index $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            val map = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (peek('}')) {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                when {
                    peek(',') -> pos++
                    peek('}') -> {
                        pos++
                        return map
                    }
                    else -> error("Expected ',' or '}' in JSON object at index $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            val list = ArrayList<Any?>()
            skipWhitespace()
            if (peek(']')) {
                pos++
                return list
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                when {
                    peek(',') -> pos++
                    peek(']') -> {
                        pos++
                        return list
                    }
                    else -> error("Expected ',' or ']' in JSON array at index $pos")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < src.length) {
                val c = src[pos++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) error("Unterminated escape sequence at end of JSON")
                        when (val esc = src[pos++]) {
                            '"', '\\', '/' -> sb.append(esc)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > src.length) error("Invalid unicode escape at index $pos")
                                val hex = src.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> error("Invalid escape '\\$esc' at index ${pos - 1}")
                        }
                    }
                    else -> {
                        if (c.code < 0x20) error("Unescaped control character in string at index ${pos - 1}")
                        sb.append(c)
                    }
                }
            }
            error("Unterminated JSON string")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek('-')) pos++
            if (pos >= src.length || src[pos] !in '0'..'9') error("Invalid number at index $start")
            while (pos < src.length && src[pos] in '0'..'9') pos++
            var isDecimal = false
            if (peek('.')) {
                isDecimal = true
                pos++
                if (pos >= src.length || src[pos] !in '0'..'9') error("Invalid fraction at index $pos")
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            if (peek('e') || peek('E')) {
                isDecimal = true
                pos++
                if (peek('+') || peek('-')) pos++
                if (pos >= src.length || src[pos] !in '0'..'9') error("Invalid exponent at index $pos")
                while (pos < src.length && src[pos] in '0'..'9') pos++
            }
            val token = src.substring(start, pos)
            return if (isDecimal) token.toDouble() else token.toLong()
        }

        private fun parseBoolean(): Boolean {
            return when {
                src.startsWith("true", pos) -> {
                    pos += 4
                    true
                }
                src.startsWith("false", pos) -> {
                    pos += 5
                    false
                }
                else -> error("Invalid boolean literal at index $pos")
            }
        }

        private fun parseNull(): Any? {
            if (!src.startsWith("null", pos)) error("Invalid null literal at index $pos")
            pos += 4
            return null
        }

        private fun skipWhitespace() {
            while (pos < src.length && src[pos] in charArrayOf(' ', '\t', '\r', '\n')) {
                pos++
            }
        }

        private fun peek(expected: Char): Boolean = pos < src.length && src[pos] == expected

        private fun expect(expected: Char) {
            if (pos >= src.length || src[pos] != expected) {
                error("Expected '$expected' at index $pos")
            }
            pos++
        }
    }
}
