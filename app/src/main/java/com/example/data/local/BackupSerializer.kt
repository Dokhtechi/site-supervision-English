package com.example.data.local

/**
 * Structured snapshot of all persisted user progress, learning state, bookmarks,
 * saved letters/notes, checklists, and app preferences for offline Backup & Restore.
 */
data class SiteEngBackupPayload(
    val schemaVersion: Int = BackupSerializer.CURRENT_SCHEMA_VERSION,
    val appId: String = BackupSerializer.EXPECTED_APP_ID,
    val appVersion: String = "1.0",
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: UserPreferences = UserPreferences(),
    val savedDocuments: List<SavedDocumentEntity> = emptyList(),
    val completedScenarios: List<CompletedScenarioEntity> = emptyList(),
    val checklistProgress: List<ChecklistProgressEntity> = emptyList(),
    val bookmarkedPhrases: List<BookmarkedPhraseEntity> = emptyList(),
    val completedDrills: List<CompletedDrillEntity> = emptyList(),
    val masteredVocab: List<MasteredVocabEntity> = emptyList(),
    val masteredSentences: List<MasteredSentenceEntity> = emptyList()
) {
    val totalMasteredCount: Int
        get() = masteredVocab.size + masteredSentences.size

    val totalTrackedItemsCount: Int
        get() = savedDocuments.size +
            completedScenarios.size +
            bookmarkedPhrases.size +
            completedDrills.size +
            masteredVocab.size +
            masteredSentences.size +
            checklistProgress.count { it.isChecked }
}

/**
 * Pure-Kotlin, reflection-free JSON serializer & strict validator for SiteEng backup files.
 * Works identically across Android Release (R8 minified) builds and pure JVM unit tests with zero external dependencies.
 */
object BackupSerializer {
    const val CURRENT_SCHEMA_VERSION = 1
    const val EXPECTED_APP_ID = "com.aistudio.siteeng.krmvqt"

    fun toJson(payload: SiteEngBackupPayload): String {
        val sb = StringBuilder(4096)
        sb.append("{\n")
        sb.append("  \"schemaVersion\": ").append(payload.schemaVersion).append(",\n")
        sb.append("  \"appId\": ").append(quote(payload.appId)).append(",\n")
        sb.append("  \"appVersion\": ").append(quote(payload.appVersion)).append(",\n")
        sb.append("  \"exportedAt\": ").append(payload.exportedAt).append(",\n")

        // Preferences
        val p = payload.preferences
        sb.append("  \"preferences\": {\n")
        sb.append("    \"showPersianNotes\": ").append(p.showPersianNotes).append(",\n")
        sb.append("    \"forceOfflineMode\": ").append(p.forceOfflineMode).append(",\n")
        sb.append("    \"darkThemeEnabled\": ").append(p.darkThemeEnabled).append(",\n")
        sb.append("    \"fontScale\": ").append(p.fontScale).append(",\n")
        sb.append("    \"dailyDrillIndex\": ").append(p.dailyDrillIndex).append(",\n")
        sb.append("    \"studyStreakDays\": ").append(p.studyStreakDays).append(",\n")
        sb.append("    \"lastStudyEpochDay\": ").append(p.lastStudyEpochDay).append(",\n")
        sb.append("    \"hasDismissedWelcomeGuide\": ").append(p.hasDismissedWelcomeGuide).append("\n")
        sb.append("  },\n")

        // Saved Documents & Notes
        sb.append("  \"savedDocuments\": [")
        payload.savedDocuments.forEachIndexed { idx, doc ->
            if (idx > 0) sb.append(",")
            sb.append("\n    {\n")
            sb.append("      \"title\": ").append(quote(doc.title)).append(",\n")
            sb.append("      \"docType\": ").append(quote(doc.docType)).append(",\n")
            sb.append("      \"content\": ").append(quote(doc.content)).append(",\n")
            sb.append("      \"updatedAt\": ").append(doc.updatedAt).append("\n")
            sb.append("    }")
        }
        if (payload.savedDocuments.isNotEmpty()) sb.append("\n  ")
        sb.append("],\n")

        // Completed Scenarios & IPC Cases
        sb.append("  \"completedScenarios\": [")
        payload.completedScenarios.forEachIndexed { idx, sc ->
            if (idx > 0) sb.append(",")
            sb.append("\n    {\n")
            sb.append("      \"scenarioId\": ").append(quote(sc.scenarioId)).append(",\n")
            sb.append("      \"bestScore\": ").append(sc.bestScore).append(",\n")
            sb.append("      \"totalTurns\": ").append(sc.totalTurns).append(",\n")
            sb.append("      \"completedAt\": ").append(sc.completedAt).append("\n")
            sb.append("    }")
        }
        if (payload.completedScenarios.isNotEmpty()) sb.append("\n  ")
        sb.append("],\n")

        // Checklist Progress
        sb.append("  \"checklistProgress\": [")
        payload.checklistProgress.forEachIndexed { idx, item ->
            if (idx > 0) sb.append(",")
            sb.append("\n    {\n")
            sb.append("      \"itemKey\": ").append(quote(item.itemKey)).append(",\n")
            sb.append("      \"isChecked\": ").append(item.isChecked).append(",\n")
            sb.append("      \"updatedAt\": ").append(item.updatedAt).append("\n")
            sb.append("    }")
        }
        if (payload.checklistProgress.isNotEmpty()) sb.append("\n  ")
        sb.append("],\n")

        // Bookmarked Phrases / Field Quick / Red-Pen
        sb.append("  \"bookmarkedPhrases\": [")
        payload.bookmarkedPhrases.forEachIndexed { idx, bm ->
            if (idx > 0) sb.append(",")
            sb.append("\n    { \"phraseId\": ").append(quote(bm.phraseId))
                .append(", \"savedAt\": ").append(bm.savedAt).append(" }")
        }
        if (payload.bookmarkedPhrases.isNotEmpty()) sb.append("\n  ")
        sb.append("],\n")

        // Completed Drills
        sb.append("  \"completedDrills\": [")
        payload.completedDrills.forEachIndexed { idx, drill ->
            if (idx > 0) sb.append(",")
            sb.append("\n    { \"drillId\": ").append(quote(drill.drillId))
                .append(", \"completedAt\": ").append(drill.completedAt).append(" }")
        }
        if (payload.completedDrills.isNotEmpty()) sb.append("\n  ")
        sb.append("],\n")

        // Mastered Vocabulary
        sb.append("  \"masteredVocab\": [")
        payload.masteredVocab.forEachIndexed { idx, item ->
            if (idx > 0) sb.append(",")
            sb.append("\n    { \"vocabId\": ").append(quote(item.vocabId))
                .append(", \"masteredAt\": ").append(item.masteredAt).append(" }")
        }
        if (payload.masteredVocab.isNotEmpty()) sb.append("\n  ")
        sb.append("],\n")

        // Mastered Key Sentences
        sb.append("  \"masteredSentences\": [")
        payload.masteredSentences.forEachIndexed { idx, item ->
            if (idx > 0) sb.append(",")
            sb.append("\n    { \"sentenceId\": ").append(quote(item.sentenceId))
                .append(", \"masteredAt\": ").append(item.masteredAt).append(" }")
        }
        if (payload.masteredSentences.isNotEmpty()) sb.append("\n  ")
        sb.append("]\n")

        sb.append("}\n")
        return sb.toString()
    }

    fun fromJson(rawJson: String): Result<SiteEngBackupPayload> = runCatching {
        val trimmed = rawJson.trim().removePrefix("\uFEFF")
        if (trimmed.isBlank()) {
            throw IllegalArgumentException("Backup file is empty.")
        }
        val root = JsonReader(trimmed).parseRoot() as? Map<*, *>
            ?: throw IllegalArgumentException("Invalid backup format: root JSON must be an object.")

        val schemaVersion = (root["schemaVersion"] as? Number)?.toInt()
            ?: throw IllegalArgumentException("Not a valid SiteEng backup file (missing schemaVersion).")
        if (schemaVersion < 1 || schemaVersion > CURRENT_SCHEMA_VERSION) {
            throw IllegalArgumentException("Unsupported backup version ($schemaVersion). Please update SiteEng first.")
        }

        val appId = (root["appId"] as? String).orEmpty()
        if (appId.isNotBlank() && !appId.startsWith("com.aistudio.siteeng")) {
            throw IllegalArgumentException("This backup file belongs to another application ($appId).")
        }

        val appVersion = (root["appVersion"] as? String)?.ifBlank { "1.0" } ?: "1.0"
        val exportedAt = (root["exportedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()

        val prefsMap = root["preferences"] as? Map<*, *>
        val preferences = if (prefsMap != null) {
            UserPreferences(
                showPersianNotes = prefsMap["showPersianNotes"] as? Boolean ?: true,
                forceOfflineMode = prefsMap["forceOfflineMode"] as? Boolean ?: false,
                darkThemeEnabled = prefsMap["darkThemeEnabled"] as? Boolean ?: false,
                fontScale = ((prefsMap["fontScale"] as? Number)?.toFloat() ?: 1.0f).coerceIn(0.85f, 1.35f),
                dailyDrillIndex = ((prefsMap["dailyDrillIndex"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
                studyStreakDays = ((prefsMap["studyStreakDays"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                lastStudyEpochDay = ((prefsMap["lastStudyEpochDay"] as? Number)?.toLong() ?: 0L).coerceAtLeast(0L),
                hasDismissedWelcomeGuide = prefsMap["hasDismissedWelcomeGuide"] as? Boolean ?: false
            )
        } else {
            UserPreferences()
        }

        val savedDocuments = (root["savedDocuments"] as? List<*>).orEmpty().mapNotNull { entry ->
            val obj = entry as? Map<*, *> ?: return@mapNotNull null
            val title = (obj["title"] as? String).orEmpty().trim()
            val content = (obj["content"] as? String).orEmpty()
            if (title.isBlank() && content.isBlank()) return@mapNotNull null
            SavedDocumentEntity(
                id = 0L,
                title = title.ifBlank { "Untitled Site Note" },
                docType = (obj["docType"] as? String)?.ifBlank { "Site Note" } ?: "Site Note",
                content = content,
                updatedAt = (obj["updatedAt"] as? Number)?.toLong() ?: exportedAt
            )
        }

        val completedScenarios = (root["completedScenarios"] as? List<*>).orEmpty().mapNotNull { entry ->
            val obj = entry as? Map<*, *> ?: return@mapNotNull null
            val id = (obj["scenarioId"] as? String).orEmpty().trim()
            if (id.isBlank()) return@mapNotNull null
            CompletedScenarioEntity(
                scenarioId = id,
                bestScore = ((obj["bestScore"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
                totalTurns = ((obj["totalTurns"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                completedAt = (obj["completedAt"] as? Number)?.toLong() ?: exportedAt
            )
        }.distinctBy { it.scenarioId }

        val checklistProgress = (root["checklistProgress"] as? List<*>).orEmpty().mapNotNull { entry ->
            val obj = entry as? Map<*, *> ?: return@mapNotNull null
            val key = (obj["itemKey"] as? String).orEmpty().trim()
            if (key.isBlank()) return@mapNotNull null
            ChecklistProgressEntity(
                itemKey = key,
                isChecked = obj["isChecked"] as? Boolean ?: false,
                updatedAt = (obj["updatedAt"] as? Number)?.toLong() ?: exportedAt
            )
        }.distinctBy { it.itemKey }

        val bookmarkedPhrases = (root["bookmarkedPhrases"] as? List<*>).orEmpty().mapNotNull { entry ->
            when (entry) {
                is String -> entry.trim().takeIf { it.isNotBlank() }?.let {
                    BookmarkedPhraseEntity(phraseId = it, savedAt = exportedAt)
                }
                is Map<*, *> -> {
                    val id = (entry["phraseId"] as? String).orEmpty().trim()
                    if (id.isBlank()) null
                    else BookmarkedPhraseEntity(
                        phraseId = id,
                        savedAt = (entry["savedAt"] as? Number)?.toLong() ?: exportedAt
                    )
                }
                else -> null
            }
        }.distinctBy { it.phraseId }

        val completedDrills = (root["completedDrills"] as? List<*>).orEmpty().mapNotNull { entry ->
            when (entry) {
                is String -> entry.trim().takeIf { it.isNotBlank() }?.let {
                    CompletedDrillEntity(drillId = it, completedAt = exportedAt)
                }
                is Map<*, *> -> {
                    val id = (entry["drillId"] as? String).orEmpty().trim()
                    if (id.isBlank()) null
                    else CompletedDrillEntity(
                        drillId = id,
                        completedAt = (entry["completedAt"] as? Number)?.toLong() ?: exportedAt
                    )
                }
                else -> null
            }
        }.distinctBy { it.drillId }

        val masteredVocab = (root["masteredVocab"] as? List<*>).orEmpty().mapNotNull { entry ->
            when (entry) {
                is String -> entry.trim().takeIf { it.isNotBlank() }?.let {
                    MasteredVocabEntity(vocabId = it, masteredAt = exportedAt)
                }
                is Map<*, *> -> {
                    val id = (entry["vocabId"] as? String).orEmpty().trim()
                    if (id.isBlank()) null
                    else MasteredVocabEntity(
                        vocabId = id,
                        masteredAt = (entry["masteredAt"] as? Number)?.toLong() ?: exportedAt
                    )
                }
                else -> null
            }
        }.distinctBy { it.vocabId }

        val masteredSentences = (root["masteredSentences"] as? List<*>).orEmpty().mapNotNull { entry ->
            when (entry) {
                is String -> entry.trim().takeIf { it.isNotBlank() }?.let {
                    MasteredSentenceEntity(sentenceId = it, masteredAt = exportedAt)
                }
                is Map<*, *> -> {
                    val id = (entry["sentenceId"] as? String).orEmpty().trim()
                    if (id.isBlank()) null
                    else MasteredSentenceEntity(
                        sentenceId = id,
                        masteredAt = (entry["masteredAt"] as? Number)?.toLong() ?: exportedAt
                    )
                }
                else -> null
            }
        }.distinctBy { it.sentenceId }

        SiteEngBackupPayload(
            schemaVersion = schemaVersion,
            appId = appId.ifBlank { EXPECTED_APP_ID },
            appVersion = appVersion,
            exportedAt = exportedAt,
            preferences = preferences,
            savedDocuments = savedDocuments,
            completedScenarios = completedScenarios,
            checklistProgress = checklistProgress,
            bookmarkedPhrases = bookmarkedPhrases,
            completedDrills = completedDrills,
            masteredVocab = masteredVocab,
            masteredSentences = masteredSentences
        )
    }

    private fun quote(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (c in value) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (c.code < 0x20) {
                        sb.append(String.format("\\u%04x", c.code))
                    } else {
                        sb.append(c)
                    }
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private class JsonReader(private val input: String) {
        private var pos = 0

        fun parseRoot(): Any? {
            skipWhitespace()
            val value = parseValue()
            skipWhitespace()
            if (pos != input.length) {
                throw IllegalArgumentException("Unexpected trailing JSON content at index $pos")
            }
            return value
        }

        private fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= input.length) throw IllegalArgumentException("Unexpected end of JSON file")
            return when (input[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected character '${input[pos]}' at index $pos")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            expect('{')
            skipWhitespace()
            val result = LinkedHashMap<String, Any?>()
            if (peek('}')) {
                pos++
                return result
            }
            while (true) {
                skipWhitespace()
                val key = parseString()
                skipWhitespace()
                expect(':')
                val value = parseValue()
                result[key] = value
                skipWhitespace()
                when {
                    peek(',') -> pos++
                    peek('}') -> {
                        pos++
                        return result
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}' in JSON object at index $pos")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            expect('[')
            skipWhitespace()
            val result = ArrayList<Any?>()
            if (peek(']')) {
                pos++
                return result
            }
            while (true) {
                result.add(parseValue())
                skipWhitespace()
                when {
                    peek(',') -> pos++
                    peek(']') -> {
                        pos++
                        return result
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']' in JSON array at index $pos")
                }
            }
        }

        private fun parseString(): String {
            expect('"')
            val sb = StringBuilder()
            while (pos < input.length) {
                val c = input[pos++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= input.length) throw IllegalArgumentException("Unterminated escape sequence")
                        when (val esc = input[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > input.length) throw IllegalArgumentException("Invalid unicode escape")
                                val hex = input.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> throw IllegalArgumentException("Invalid escape '\\$esc'")
                        }
                    }
                    else -> sb.append(c)
                }
            }
            throw IllegalArgumentException("Unterminated JSON string")
        }

        private fun parseBoolean(): Boolean {
            return when {
                input.startsWith("true", pos) -> {
                    pos += 4
                    true
                }
                input.startsWith("false", pos) -> {
                    pos += 5
                    false
                }
                else -> throw IllegalArgumentException("Invalid boolean literal at index $pos")
            }
        }

        private fun parseNull(): Any? {
            if (input.startsWith("null", pos)) {
                pos += 4
                return null
            }
            throw IllegalArgumentException("Invalid null literal at index $pos")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (peek('-')) pos++
            while (pos < input.length && input[pos] in '0'..'9') pos++
            var isFloat = false
            if (pos < input.length && input[pos] == '.') {
                isFloat = true
                pos++
                while (pos < input.length && input[pos] in '0'..'9') pos++
            }
            if (pos < input.length && (input[pos] == 'e' || input[pos] == 'E')) {
                isFloat = true
                pos++
                if (pos < input.length && (input[pos] == '+' || input[pos] == '-')) pos++
                while (pos < input.length && input[pos] in '0'..'9') pos++
            }
            val token = input.substring(start, pos)
            return if (isFloat) token.toDouble() else token.toLong()
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos] <= ' ') pos++
        }

        private fun expect(ch: Char) {
            if (pos >= input.length || input[pos] != ch) {
                throw IllegalArgumentException("Expected '$ch' at index $pos")
            }
            pos++
        }

        private fun peek(ch: Char): Boolean = pos < input.length && input[pos] == ch
    }
}
