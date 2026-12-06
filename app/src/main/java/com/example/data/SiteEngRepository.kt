package com.example.data

import android.content.Context
import com.example.BuildConfig
import com.example.data.local.BookmarkedPhraseEntity
import com.example.data.local.ChecklistProgressEntity
import com.example.data.local.CompletedDrillEntity
import com.example.data.local.CompletedScenarioEntity
import com.example.data.local.MasteredSentenceEntity
import com.example.data.local.MasteredVocabEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavedDocumentEntity
import com.example.data.local.SiteEngBackupPayload
import com.example.data.local.SiteEngDao
import com.example.data.local.UserPreferences
import com.example.data.offline.CourseAssetLoader
import com.example.data.offline.IpcAuditLabBundle
import com.example.data.offline.OfflineDocsData
import com.example.data.offline.OfflinePhrasebookData
import com.example.data.offline.OfflineScenariosData
import com.example.data.offline.SupervisionLabAssetLoader
import com.example.model.ChecklistItemSpec
import com.example.model.CourseSentenceItem
import com.example.model.CourseVocabItem
import com.example.model.DocumentTemplate
import com.example.model.NegotiationScript
import com.example.model.NegotiationSimScenario
import com.example.model.QuickDrill
import com.example.model.RoleplayScenario
import com.example.model.SitePhrase
import com.example.model.SmartLetterTemplate
import com.example.model.WeeklyMom
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SiteEngRepository(
    private val appContext: Context,
    private val dao: SiteEngDao,
    private val prefsRepo: PreferencesRepository
) {
    // Offline Knowledge Base (Always available with zero network dependency)
    val phrases: List<SitePhrase> = OfflinePhrasebookData.phrases
    val scenarios: List<RoleplayScenario> = OfflineScenariosData.scenarios
    val quickDrills: List<QuickDrill> = OfflineScenariosData.quickDrills
    val checklists: List<ChecklistItemSpec> = OfflineDocsData.checklists
    val documentTemplates: List<DocumentTemplate> = OfflineDocsData.documentTemplates
    val negotiationScripts: List<NegotiationScript> = OfflineDocsData.negotiationScripts

    suspend fun loadCourseVocabulary(): List<CourseVocabItem> =
        CourseAssetLoader.loadVocabulary(appContext)

    suspend fun loadCourseSentences(): List<CourseSentenceItem> =
        CourseAssetLoader.loadSentences(appContext)

    suspend fun loadWeeklyMoms(): List<WeeklyMom> =
        CourseAssetLoader.loadWeeklyMoms(appContext)

    suspend fun loadOfflineDictionary(): Map<String, String> =
        CourseAssetLoader.loadOfflineDictionary(appContext)

    suspend fun loadNegotiationScenarios(): List<NegotiationSimScenario> =
        SupervisionLabAssetLoader.loadNegotiationScenarios(appContext)

    suspend fun loadIpcAuditLab(): IpcAuditLabBundle =
        SupervisionLabAssetLoader.loadIpcAuditLab(appContext)

    suspend fun loadSmartLetterTemplates(): List<SmartLetterTemplate> =
        SupervisionLabAssetLoader.loadSmartLetterTemplates(appContext)

    // Reactive Local Persistence Flows
    val userPreferences: Flow<UserPreferences> = prefsRepo.preferencesFlow
    val savedDocuments: Flow<List<SavedDocumentEntity>> = dao.observeSavedDocuments()
    val completedScenarios: Flow<Map<String, CompletedScenarioEntity>> =
        dao.observeCompletedScenarios().map { list -> list.associateBy { it.scenarioId } }
    val checklistStates: Flow<Map<String, Boolean>> =
        dao.observeChecklistProgress().map { list -> list.associate { it.itemKey to it.isChecked } }
    val bookmarkedPhraseIds: Flow<Set<String>> =
        dao.observeBookmarkedPhraseIds().map { it.toSet() }
    val completedDrillIds: Flow<Set<String>> =
        dao.observeCompletedDrillIds().map { it.toSet() }
    val masteredVocabIds: Flow<Set<String>> =
        dao.observeMasteredVocabIds().map { it.toSet() }
    val masteredSentenceIds: Flow<Set<String>> =
        dao.observeMasteredSentenceIds().map { it.toSet() }

    suspend fun toggleBookmark(phraseId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.removeBookmark(phraseId)
        } else {
            dao.addBookmark(BookmarkedPhraseEntity(phraseId = phraseId))
        }
    }

    suspend fun toggleVocabMastered(vocabId: String, currentlyMastered: Boolean) {
        if (currentlyMastered) {
            dao.unmarkVocabMastered(vocabId)
        } else {
            prefsRepo.recordPracticeActivity()
            dao.markVocabMastered(MasteredVocabEntity(vocabId = vocabId))
        }
    }

    suspend fun toggleSentenceMastered(sentenceId: String, currentlyMastered: Boolean) {
        if (currentlyMastered) {
            dao.unmarkSentenceMastered(sentenceId)
        } else {
            prefsRepo.recordPracticeActivity()
            dao.markSentenceMastered(MasteredSentenceEntity(sentenceId = sentenceId))
        }
    }

    suspend fun toggleChecklistItem(itemKey: String, isChecked: Boolean) {
        dao.upsertChecklistItem(ChecklistProgressEntity(itemKey = itemKey, isChecked = isChecked))
    }

    suspend fun resetChecklistGroup(prefix: String) {
        dao.resetChecklistGroup(prefix)
    }

    suspend fun saveDocument(title: String, docType: String, content: String, existingId: Long = 0L): Long {
        prefsRepo.recordPracticeActivity()
        return dao.upsertDocument(
            SavedDocumentEntity(
                id = existingId,
                title = title,
                docType = docType,
                content = content,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteDocument(id: Long) {
        dao.deleteDocument(id)
    }

    suspend fun markScenarioCompleted(scenarioId: String, score: Int, totalTurns: Int) {
        prefsRepo.recordPracticeActivity()
        dao.upsertCompletedScenario(
            CompletedScenarioEntity(
                scenarioId = scenarioId,
                bestScore = score,
                totalTurns = totalTurns
            )
        )
    }

    suspend fun markQuickDrillCompleted(drillId: String) {
        prefsRepo.recordPracticeActivity()
        dao.markDrillCompleted(CompletedDrillEntity(drillId = drillId))
    }

    suspend fun togglePersianNotes() = prefsRepo.togglePersianNotes()
    suspend fun toggleForceOfflineMode() = prefsRepo.toggleForceOfflineMode()
    suspend fun toggleDarkTheme() = prefsRepo.toggleDarkTheme()
    suspend fun setFontScale(scale: Float) = prefsRepo.setFontScale(scale)
    suspend fun setWelcomeGuideDismissed(dismissed: Boolean) = prefsRepo.setWelcomeGuideDismissed(dismissed)
    suspend fun advanceDailyDrill() = prefsRepo.advanceDailyDrill(quickDrills.size)

    suspend fun createBackupPayload(): SiteEngBackupPayload {
        return SiteEngBackupPayload(
            appVersion = BuildConfig.VERSION_NAME,
            exportedAt = System.currentTimeMillis(),
            preferences = prefsRepo.getPreferencesOnce(),
            savedDocuments = dao.getAllSavedDocumentsOnce(),
            completedScenarios = dao.getAllCompletedScenariosOnce(),
            checklistProgress = dao.getAllChecklistProgressOnce(),
            bookmarkedPhrases = dao.getAllBookmarkedPhrasesOnce(),
            completedDrills = dao.getAllCompletedDrillsOnce(),
            masteredVocab = dao.getAllMasteredVocabOnce(),
            masteredSentences = dao.getAllMasteredSentencesOnce()
        )
    }

    suspend fun restoreBackupPayload(payload: SiteEngBackupPayload) {
        dao.replaceAllUserData(
            savedDocuments = payload.savedDocuments,
            completedScenarios = payload.completedScenarios,
            checklistProgress = payload.checklistProgress,
            bookmarkedPhrases = payload.bookmarkedPhrases,
            completedDrills = payload.completedDrills,
            masteredVocab = payload.masteredVocab,
            masteredSentences = payload.masteredSentences
        )
        prefsRepo.restorePreferences(payload.preferences)
    }
}
