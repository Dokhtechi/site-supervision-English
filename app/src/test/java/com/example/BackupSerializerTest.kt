package com.example

import com.example.data.local.BackupSerializer
import com.example.data.local.BookmarkedPhraseEntity
import com.example.data.local.ChecklistProgressEntity
import com.example.data.local.CompletedDrillEntity
import com.example.data.local.CompletedScenarioEntity
import com.example.data.local.MasteredSentenceEntity
import com.example.data.local.MasteredVocabEntity
import com.example.data.local.SavedDocumentEntity
import com.example.data.local.SiteEngBackupPayload
import com.example.data.local.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit tests verifying offline JSON Backup & Restore serialization,
 * Persian/UTF-8 round-trip preservation, validation errors, and schema clamping.
 */
class BackupSerializerTest {

    @Test
    fun backupRoundTripPreservesAllProgressDocumentsAndPreferences() {
        val original = SiteEngBackupPayload(
            schemaVersion = BackupSerializer.CURRENT_SCHEMA_VERSION,
            appId = BackupSerializer.EXPECTED_APP_ID,
            appVersion = "1.0",
            exportedAt = 1765000000000L,
            preferences = UserPreferences(
                showPersianNotes = false,
                forceOfflineMode = true,
                darkThemeEnabled = true,
                fontScale = 1.2f,
                dailyDrillIndex = 4,
                studyStreakDays = 19,
                lastStudyEpochDay = 20428L,
                hasDismissedWelcomeGuide = true
            ),
            savedDocuments = listOf(
                SavedDocumentEntity(
                    id = 7L,
                    title = "NCR-014 — Honeycombing \"Pier 3\"",
                    docType = "NCR",
                    content = "Line 1: Rectification required.\nنکته فارسی: بتن‌ریزی متوقف شد.\tRef\\Sub-Clause 7.5",
                    updatedAt = 1764999000000L
                )
            ),
            completedScenarios = listOf(
                CompletedScenarioEntity("neg_01", bestScore = 3, totalTurns = 3, completedAt = 1764900000000L),
                CompletedScenarioEntity("ipc_case_02", bestScore = 1, totalTurns = 1, completedAt = 1764950000000L)
            ),
            checklistProgress = listOf(
                ChecklistProgressEntity("ipc_1", isChecked = true, updatedAt = 1764910000000L),
                ChecklistProgressEntity("rep_2", isChecked = false, updatedAt = 1764920000000L)
            ),
            bookmarkedPhrases = listOf(
                BookmarkedPhraseEntity("fp_hold_1", savedAt = 1764930000000L),
                BookmarkedPhraseEntity("rp_01", savedAt = 1764940000000L)
            ),
            completedDrills = listOf(
                CompletedDrillEntity("drill_1", completedAt = 1764955000000L)
            ),
            masteredVocab = listOf(
                MasteredVocabEntity("v_m1_01", masteredAt = 1764960000000L),
                MasteredVocabEntity("v_m1_02", masteredAt = 1764965000000L)
            ),
            masteredSentences = listOf(
                MasteredSentenceEntity("s_m1_01", masteredAt = 1764970000000L)
            )
        )

        val json = BackupSerializer.toJson(original)
        val parsedResult = BackupSerializer.fromJson(json)
        assertTrue("Expected valid backup JSON to parse cleanly", parsedResult.isSuccess)

        val restored = parsedResult.getOrThrow()
        assertEquals(original.schemaVersion, restored.schemaVersion)
        assertEquals(original.appId, restored.appId)
        assertEquals(original.appVersion, restored.appVersion)
        assertEquals(original.exportedAt, restored.exportedAt)

        // Preferences
        assertEquals(original.preferences.showPersianNotes, restored.preferences.showPersianNotes)
        assertEquals(original.preferences.forceOfflineMode, restored.preferences.forceOfflineMode)
        assertEquals(original.preferences.darkThemeEnabled, restored.preferences.darkThemeEnabled)
        assertEquals(original.preferences.fontScale, restored.preferences.fontScale, 0.001f)
        assertEquals(original.preferences.dailyDrillIndex, restored.preferences.dailyDrillIndex)
        assertEquals(original.preferences.studyStreakDays, restored.preferences.studyStreakDays)
        assertEquals(original.preferences.lastStudyEpochDay, restored.preferences.lastStudyEpochDay)
        assertEquals(original.preferences.hasDismissedWelcomeGuide, restored.preferences.hasDismissedWelcomeGuide)

        // Saved documents (auto-generated id resets to 0 on restore while keeping exact content/Persian/escapes)
        assertEquals(1, restored.savedDocuments.size)
        assertEquals(original.savedDocuments[0].title, restored.savedDocuments[0].title)
        assertEquals(original.savedDocuments[0].docType, restored.savedDocuments[0].docType)
        assertEquals(original.savedDocuments[0].content, restored.savedDocuments[0].content)
        assertEquals(original.savedDocuments[0].updatedAt, restored.savedDocuments[0].updatedAt)

        // Progress collections
        assertEquals(original.completedScenarios, restored.completedScenarios)
        assertEquals(original.checklistProgress, restored.checklistProgress)
        assertEquals(original.bookmarkedPhrases, restored.bookmarkedPhrases)
        assertEquals(original.completedDrills, restored.completedDrills)
        assertEquals(original.masteredVocab, restored.masteredVocab)
        assertEquals(original.masteredSentences, restored.masteredSentences)
    }

    @Test
    fun rejectsMalformedEmptyOrForeignBackupFiles() {
        assertTrue(BackupSerializer.fromJson("").isFailure)
        assertTrue(BackupSerializer.fromJson("{broken json").isFailure)
        assertTrue(BackupSerializer.fromJson("[]").isFailure)
        assertTrue(BackupSerializer.fromJson("{\"foo\": \"bar\"}").isFailure)
        assertTrue(
            BackupSerializer.fromJson("{\"schemaVersion\": 99, \"appId\": \"com.aistudio.siteeng.krmvqt\"}").isFailure
        )
        assertTrue(
            BackupSerializer.fromJson("{\"schemaVersion\": 1, \"appId\": \"com.other.unrelated.app\"}").isFailure
        )
    }

    @Test
    fun clampsOutOfRangePreferencesAndDeduplicatesIdsGracefully() {
        val raw = """
            {
              "schemaVersion": 1,
              "appId": "com.aistudio.siteeng.krmvqt",
              "preferences": {
                "fontScale": 5.0,
                "studyStreakDays": -3
              },
              "bookmarkedPhrases": [
                { "phraseId": "fp_hold_1", "savedAt": 100 },
                { "phraseId": "fp_hold_1", "savedAt": 200 },
                { "phraseId": "  ", "savedAt": 300 }
              ]
            }
        """.trimIndent()

        val result = BackupSerializer.fromJson(raw)
        assertTrue(result.isSuccess)
        val payload = result.getOrThrow()
        assertEquals(1.35f, payload.preferences.fontScale, 0.001f)
        assertEquals(1, payload.preferences.studyStreakDays)
        assertEquals(1, payload.bookmarkedPhrases.size)
        assertEquals("fp_hold_1", payload.bookmarkedPhrases[0].phraseId)
        assertFalse(payload.preferences.hasDismissedWelcomeGuide)
    }
}
