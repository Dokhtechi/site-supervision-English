package com.example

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
    fun negotiationSimulatorHas8CompleteScenarios() {
        val assetsDir = resolveAssetsDir()
        val scenarios = StrictJsonParser(
            File(assetsDir, "negotiation_scenarios.json").readText(Charsets.UTF_8)
        ).parseRoot() as List<*>
        assertEquals("Expected 8 contractor negotiation scenarios", 8, scenarios.size)
        for (raw in scenarios) {
            val s = raw as Map<*, *>
            assertTrue((s["title"] as? String).orEmpty().isNotBlank())
            val turns = s["turns"] as List<*>
            assertTrue("Negotiation scenario ${s["id"]} must have >= 2 turns", turns.size >= 2)
            for (tRaw in turns) {
                val t = tRaw as Map<*, *>
                val choices = t["choices"] as List<*>
                assertEquals("Each negotiation turn should have 3 choices", 3, choices.size)
                assertTrue(
                    "Each negotiation turn must have contractorStatement",
                    (t["contractorStatement"] as? String).orEmpty().isNotBlank()
                )
            }
        }
    }

    @Test
    fun ipcAuditLabHasCasesAndRedPenPhrases() {
        val assetsDir = resolveAssetsDir()
        val root = StrictJsonParser(
            File(assetsDir, "ipc_audit_lab.json").readText(Charsets.UTF_8)
        ).parseRoot() as Map<*, *>
        val cases = root["cases"] as List<*>
        val phrases = root["redPenPhrases"] as List<*>
        assertEquals("Expected 4 Mini-IPC audit cases", 4, cases.size)
        assertTrue("Expected >= 20 consultant red-pen phrases, got ${phrases.size}", phrases.size >= 20)
        for (cRaw in cases) {
            val c = cRaw as Map<*, *>
            val boqItems = c["boqItems"] as List<*>
            val options = c["auditCommentOptions"] as List<*>
            assertTrue("IPC case ${c["id"]} must contain boqItems", boqItems.isNotEmpty())
            assertTrue("IPC case ${c["id"]} must contain auditCommentOptions", options.isNotEmpty())
        }
    }

    @Test
    fun smartLetterTemplatesHas6CompleteBuilders() {
        val assetsDir = resolveAssetsDir()
        val templates = StrictJsonParser(
            File(assetsDir, "letter_builder_templates.json").readText(Charsets.UTF_8)
        ).parseRoot() as List<*>
        assertEquals("Expected 6 smart letter templates", 6, templates.size)
        for (tRaw in templates) {
            val t = tRaw as Map<*, *>
            assertTrue((t["title"] as? String).orEmpty().isNotBlank())
            val fields = t["fields"] as List<*>
            val openingBlocks = t["openingBlocks"] as List<*>
            val contractualRefBlocks = t["contractualRefBlocks"] as List<*>
            val observationBlocks = t["observationBlocks"] as List<*>
            val actionDeadlineBlocks = t["actionDeadlineBlocks"] as List<*>
            val closingBlocks = t["closingBlocks"] as List<*>
            val toneVariants = t["toneVariants"] as Map<*, *>
            assertTrue("Letter template ${t["id"]} must have fields", fields.isNotEmpty())
            assertTrue("Letter template ${t["id"]} must have openingBlocks", openingBlocks.isNotEmpty())
            assertTrue("Letter template ${t["id"]} must have contractualRefBlocks", contractualRefBlocks.isNotEmpty())
            assertTrue("Letter template ${t["id"]} must have observationBlocks", observationBlocks.isNotEmpty())
            assertTrue("Letter template ${t["id"]} must have actionDeadlineBlocks", actionDeadlineBlocks.isNotEmpty())
            assertTrue("Letter template ${t["id"]} must have closingBlocks", closingBlocks.isNotEmpty())
            assertEquals("Letter template ${t["id"]} must have 3 toneVariants", 3, toneVariants.size)
        }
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
