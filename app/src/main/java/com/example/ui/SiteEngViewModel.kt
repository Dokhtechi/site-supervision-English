package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.LiveTutorService
import com.example.data.SiteEngRepository
import com.example.data.local.BackupSerializer
import com.example.data.local.CompletedScenarioEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavedDocumentEntity
import com.example.data.local.SiteEngBackupPayload
import com.example.data.local.SiteEngDatabase
import com.example.data.local.UserPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.model.AiTutorEvaluation
import com.example.model.AppTab
import com.example.model.ChecklistGroup
import com.example.model.ChecklistItemSpec
import com.example.model.CourseSentenceItem
import com.example.model.CourseVocabItem
import com.example.model.DocumentTemplate
import com.example.model.IpcAuditCase
import com.example.model.NegotiationScript
import com.example.model.NegotiationSimScenario
import com.example.model.PhraseCategory
import com.example.model.QuickDrill
import com.example.model.RedPenPhrase
import com.example.model.RoleplayScenario
import com.example.model.SitePhrase
import com.example.model.SmartLetterTemplate
import com.example.model.WeeklyMom
import com.example.ui.components.SelectionTranslationState
import com.example.util.NetworkMonitor
import com.example.util.OfflineTranslator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "SiteEngViewModel"

sealed interface LiveTutorUiState {
    data object Idle : LiveTutorUiState
    data object Loading : LiveTutorUiState
    data class Success(val evaluation: AiTutorEvaluation) : LiveTutorUiState
    data class Error(val message: String) : LiveTutorUiState
}

sealed interface BackupUiState {
    data object Idle : BackupUiState
    data class Busy(val message: String) : BackupUiState
    data class Success(val message: String) : BackupUiState
    data class Error(val message: String) : BackupUiState
}

data class ActiveRoleplaySession(
    val scenario: RoleplayScenario,
    val currentTurnIndex: Int = 0,
    val selectedOptionId: String? = null,
    val userDraftNote: String = "",
    val showModelReply: Boolean = false,
    val optimalCount: Int = 0,
    val isFinished: Boolean = false
)

data class ActiveNegotiationSession(
    val scenario: NegotiationSimScenario,
    val currentTurnIndex: Int = 0,
    val selectedChoiceId: String? = null,
    val customDraft: String = "",
    val checkedRubricIndices: Set<Int> = emptySet(),
    val showModelComparison: Boolean = false,
    val aiDraftState: LiveTutorUiState = LiveTutorUiState.Idle,
    val idealCount: Int = 0,
    val isFinished: Boolean = false
)

data class AppDataState(
    val preferences: UserPreferences = UserPreferences(),
    val isDeviceOnline: Boolean = false,
    val savedDocuments: List<SavedDocumentEntity> = emptyList(),
    val completedScenarios: Map<String, CompletedScenarioEntity> = emptyMap(),
    val checklistStates: Map<String, Boolean> = emptyMap(),
    val bookmarkedPhraseIds: Set<String> = emptySet(),
    val completedDrillIds: Set<String> = emptySet(),
    val masteredVocabIds: Set<String> = emptySet(),
    val masteredSentenceIds: Set<String> = emptySet()
) {
    val isOnlineAiActive: Boolean
        get() = isDeviceOnline && !preferences.forceOfflineMode
}

class SiteEngViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SiteEngDatabase.getInstance(application)
    private val prefsRepo = PreferencesRepository(application)
    private val repository = SiteEngRepository(application, database.siteEngDao(), prefsRepo)
    private val networkMonitor = NetworkMonitor(application)
    private val liveTutorService = LiveTutorService()

    // Static Offline Knowledge Base exposed cleanly
    val allPhrases: List<SitePhrase> = repository.phrases
    val allScenarios: List<RoleplayScenario> = repository.scenarios
    val allQuickDrills: List<QuickDrill> = repository.quickDrills
    val allChecklists: List<ChecklistItemSpec> = repository.checklists
    val allDocumentTemplates: List<DocumentTemplate> = repository.documentTemplates
    val allNegotiationScripts: List<NegotiationScript> = repository.negotiationScripts

    // 1-Year Offline Curriculum loaded asynchronously from bundled JSON assets
    private val _courseVocab = MutableStateFlow<List<CourseVocabItem>>(emptyList())
    val courseVocab: StateFlow<List<CourseVocabItem>> = _courseVocab.asStateFlow()

    private val _courseSentences = MutableStateFlow<List<CourseSentenceItem>>(emptyList())
    val courseSentences: StateFlow<List<CourseSentenceItem>> = _courseSentences.asStateFlow()

    private val _weeklyMoms = MutableStateFlow<List<WeeklyMom>>(emptyList())
    val weeklyMoms: StateFlow<List<WeeklyMom>> = _weeklyMoms.asStateFlow()

    private val _offlineDict = MutableStateFlow<Map<String, String>>(emptyMap())

    // Modules A, B, C Offline Knowledge Bases loaded from local JSON assets
    private val _negotiationScenarios = MutableStateFlow<List<NegotiationSimScenario>>(emptyList())
    val negotiationScenarios: StateFlow<List<NegotiationSimScenario>> = _negotiationScenarios.asStateFlow()

    private val _ipcAuditCases = MutableStateFlow<List<IpcAuditCase>>(emptyList())
    val ipcAuditCases: StateFlow<List<IpcAuditCase>> = _ipcAuditCases.asStateFlow()

    private val _redPenPhrases = MutableStateFlow<List<RedPenPhrase>>(emptyList())
    val redPenPhrases: StateFlow<List<RedPenPhrase>> = _redPenPhrases.asStateFlow()

    private val _smartLetterTemplates = MutableStateFlow<List<SmartLetterTemplate>>(emptyList())
    val smartLetterTemplates: StateFlow<List<SmartLetterTemplate>> = _smartLetterTemplates.asStateFlow()

    private var translationJob: Job? = null

    init {
        viewModelScope.launch {
            val dictDeferred = async {
                runCatching { repository.loadOfflineDictionary() }
                    .onFailure { Log.e(TAG, "Failed to load offline English-Persian dictionary", it) }
                    .getOrDefault(emptyMap())
            }
            val vocabDeferred = async {
                runCatching { repository.loadCourseVocabulary() }
                    .onFailure { Log.e(TAG, "Failed to load offline course vocabulary assets", it) }
                    .getOrDefault(emptyList())
            }
            val sentencesDeferred = async {
                runCatching { repository.loadCourseSentences() }
                    .onFailure { Log.e(TAG, "Failed to load offline course sentence assets", it) }
                    .getOrDefault(emptyList())
            }
            val momsDeferred = async {
                runCatching { repository.loadWeeklyMoms() }
                    .onFailure { Log.e(TAG, "Failed to load offline 54 weekly MoM assets", it) }
                    .getOrDefault(emptyList())
            }
            val negotiationDeferred = async {
                runCatching { repository.loadNegotiationScenarios() }
                    .onFailure { Log.e(TAG, "Failed to load offline negotiation simulator scenarios", it) }
                    .getOrDefault(emptyList())
            }
            val ipcLabDeferred = async {
                runCatching { repository.loadIpcAuditLab() }
                    .onFailure { Log.e(TAG, "Failed to load offline IPC audit lab assets", it) }
                    .getOrNull()
            }
            val smartLettersDeferred = async {
                runCatching { repository.loadSmartLetterTemplates() }
                    .onFailure { Log.e(TAG, "Failed to load offline smart letter templates", it) }
                    .getOrDefault(emptyList())
            }

            _offlineDict.value = dictDeferred.await()
            _courseVocab.value = vocabDeferred.await()
            _courseSentences.value = sentencesDeferred.await()
            _weeklyMoms.value = momsDeferred.await()
            _negotiationScenarios.value = negotiationDeferred.await()
            ipcLabDeferred.await()?.let { ipcLab ->
                _ipcAuditCases.value = ipcLab.cases
                _redPenPhrases.value = ipcLab.redPenPhrases
            }
            _smartLetterTemplates.value = smartLettersDeferred.await()
        }
    }

    // Combined persisted + connectivity state
    private val corePersistFlow = combine(
        repository.userPreferences,
        networkMonitor.isOnline,
        repository.savedDocuments,
        repository.completedScenarios,
        repository.checklistStates
    ) { prefs, online, docs, scenarios, checklists ->
        AppDataState(
            preferences = prefs,
            isDeviceOnline = online,
            savedDocuments = docs,
            completedScenarios = scenarios,
            checklistStates = checklists
        )
    }

    val appData: StateFlow<AppDataState> = combine(
        corePersistFlow,
        repository.bookmarkedPhraseIds,
        repository.completedDrillIds,
        repository.masteredVocabIds,
        repository.masteredSentenceIds
    ) { base, bookmarks, drills, masteredVocab, masteredSentences ->
        base.copy(
            bookmarkedPhraseIds = bookmarks,
            completedDrillIds = drills,
            masteredVocabIds = masteredVocab,
            masteredSentenceIds = masteredSentences
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppDataState()
    )

    // Navigation & Tab State
    private val _selectedTab = MutableStateFlow(AppTab.HOME)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    // Home Quick Drill choice state
    private val _selectedQuickDrillOptionId = MutableStateFlow<String?>(null)
    val selectedQuickDrillOptionId: StateFlow<String?> = _selectedQuickDrillOptionId.asStateFlow()

    // Roleplay Tab State (0 = Negotiation Sim, 1 = Offline Site Drills, 2 = Live AI Tutor)
    private val _roleplaySubMode = MutableStateFlow(0)
    val roleplaySubMode: StateFlow<Int> = _roleplaySubMode.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveRoleplaySession?>(null)
    val activeSession: StateFlow<ActiveRoleplaySession?> = _activeSession.asStateFlow()

    private val _activeNegotiationSession = MutableStateFlow<ActiveNegotiationSession?>(null)
    val activeNegotiationSession: StateFlow<ActiveNegotiationSession?> = _activeNegotiationSession.asStateFlow()

    // Live AI Tutor Inputs & State
    private val _tutorFocusTopic = MutableStateFlow("Contractor Pushback & QA/QC")
    val tutorFocusTopic: StateFlow<String> = _tutorFocusTopic.asStateFlow()

    private val _tutorSituation = MutableStateFlow(
        "The Contractor's Site Manager says: \"Engineer, the concrete slump is 175 mm instead of the max 150 mm, can we still pour this column so we don't lose the whole batch?\""
    )
    val tutorSituation: StateFlow<String> = _tutorSituation.asStateFlow()

    private val _tutorDraft = MutableStateFlow("")
    val tutorDraft: StateFlow<String> = _tutorDraft.asStateFlow()

    private val _liveTutorState = MutableStateFlow<LiveTutorUiState>(LiveTutorUiState.Idle)
    val liveTutorState: StateFlow<LiveTutorUiState> = _liveTutorState.asStateFlow()

    // Phrasebook search & filter state
    private val _phraseSearch = MutableStateFlow("")
    val phraseSearch: StateFlow<String> = _phraseSearch.asStateFlow()

    private val _selectedPhraseCategory = MutableStateFlow<PhraseCategory?>(null)
    val selectedPhraseCategory: StateFlow<PhraseCategory?> = _selectedPhraseCategory.asStateFlow()

    private val _onlyBookmarksFilter = MutableStateFlow(false)
    val onlyBookmarksFilter: StateFlow<Boolean> = _onlyBookmarksFilter.asStateFlow()

    private val _onlyLettersFilter = MutableStateFlow(false)
    val onlyLettersFilter: StateFlow<Boolean> = _onlyLettersFilter.asStateFlow()

    // Docs sub-tab (0 = Checklists, 1 = Builders, 2 = Negotiation, 3 = Saved)
    private val _docsSubTab = MutableStateFlow(0)
    val docsSubTab: StateFlow<Int> = _docsSubTab.asStateFlow()

    // 1-Year Course Vocab & Key Sentences Tab State
    private val _courseSubMode = MutableStateFlow(0) // 0 = Course Vocab, 1 = Key Site Sentences
    val courseSubMode: StateFlow<Int> = _courseSubMode.asStateFlow()

    private val _selectedCourseMonth = MutableStateFlow<Int?>(1) // Default Month 1 so learner sees Lesson 1..4 right away
    val selectedCourseMonth: StateFlow<Int?> = _selectedCourseMonth.asStateFlow()

    private val _selectedCourseLesson = MutableStateFlow<Int?>(null)
    val selectedCourseLesson: StateFlow<Int?> = _selectedCourseLesson.asStateFlow()

    private val _courseSearchQuery = MutableStateFlow("")
    val courseSearchQuery: StateFlow<String> = _courseSearchQuery.asStateFlow()

    private val _hideMasteredCourse = MutableStateFlow(false)
    val hideMasteredCourse: StateFlow<Boolean> = _hideMasteredCourse.asStateFlow()

    // 54 Weekly Site MoMs Tab State
    private val _momSearchQuery = MutableStateFlow("")
    val momSearchQuery: StateFlow<String> = _momSearchQuery.asStateFlow()

    private val _selectedMomPhase = MutableStateFlow<String?>(null)
    val selectedMomPhase: StateFlow<String?> = _selectedMomPhase.asStateFlow()

    private val _selectedMomWeek = MutableStateFlow<WeeklyMom?>(null)
    val selectedMomWeek: StateFlow<WeeklyMom?> = _selectedMomWeek.asStateFlow()

    // Global Selection Translation Bottom Sheet State
    private val _selectionTranslation = MutableStateFlow<SelectionTranslationState>(SelectionTranslationState.Idle)
    val selectionTranslation: StateFlow<SelectionTranslationState> = _selectionTranslation.asStateFlow()

    // Offline Progress Backup & Restore State
    private val _backupUiState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupUiState: StateFlow<BackupUiState> = _backupUiState.asStateFlow()

    private val _pendingRestorePayload = MutableStateFlow<SiteEngBackupPayload?>(null)
    val pendingRestorePayload: StateFlow<SiteEngBackupPayload?> = _pendingRestorePayload.asStateFlow()

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun openDocsSubTab(index: Int) {
        _docsSubTab.value = index
        _selectedTab.value = AppTab.DOCS
    }

    fun openWeeklyMomsTab() {
        _docsSubTab.value = 2
        _selectedTab.value = AppTab.DOCS
    }

    fun openCheatSheetTab() {
        _docsSubTab.value = 3
        _selectedTab.value = AppTab.DOCS
    }

    fun openLiveTutorTab() {
        _roleplaySubMode.value = 2
        _selectedTab.value = AppTab.ROLEPLAY
    }

    fun openNegotiationSimTab() {
        _roleplaySubMode.value = 0
        _selectedTab.value = AppTab.ROLEPLAY
    }

    fun startGuidedBeginnerScenario() {
        val firstNegotiation = _negotiationScenarios.value.firstOrNull()
        if (firstNegotiation != null) {
            _activeNegotiationSession.value = ActiveNegotiationSession(scenario = firstNegotiation)
            _roleplaySubMode.value = 0
            _selectedTab.value = AppTab.ROLEPLAY
        } else {
            val firstRoleplay = allScenarios.firstOrNull()
            if (firstRoleplay != null) {
                _activeSession.value = ActiveRoleplaySession(scenario = firstRoleplay)
                _roleplaySubMode.value = 1
                _selectedTab.value = AppTab.ROLEPLAY
            } else {
                _selectedTab.value = AppTab.ROLEPLAY
            }
        }
    }

    fun setRoleplaySubMode(mode: Int) {
        _roleplaySubMode.value = mode
    }

    fun setDocsSubTab(index: Int) {
        _docsSubTab.value = index
    }

    // Preferences Actions
    fun togglePersianNotes() = viewModelScope.launch { repository.togglePersianNotes() }
    fun toggleForceOfflineMode() = viewModelScope.launch { repository.toggleForceOfflineMode() }
    fun toggleDarkTheme() = viewModelScope.launch { repository.toggleDarkTheme() }
    fun setFontScale(scale: Float) = viewModelScope.launch { repository.setFontScale(scale) }
    fun dismissWelcomeGuide() = viewModelScope.launch { repository.setWelcomeGuideDismissed(true) }
    fun showWelcomeGuideCard() = viewModelScope.launch { repository.setWelcomeGuideDismissed(false) }

    // Offline JSON Backup & Restore Actions (Zero-Permission Android SAF)
    fun buildSuggestedBackupFilename(): String {
        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "siteeng-backup-$stamp.json"
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Busy("Preparing offline backup file...")
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val payload = repository.createBackupPayload()
                    val json = BackupSerializer.toJson(payload)
                    val resolver = getApplication<Application>().contentResolver
                    val stream = resolver.openOutputStream(uri, "wt")
                        ?: resolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Could not open selected location for writing.")
                    stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                        writer.write(json)
                        writer.flush()
                    }
                    payload
                }
            }
            result.onSuccess { payload ->
                _backupUiState.value = BackupUiState.Success(
                    "پشتیبان با موفقیت ذخیره شد (${payload.completedScenarios.size} سناریو، ${payload.totalMasteredCount} لغت و جمله، ${payload.bookmarkedPhrases.size} نشان‌شده، ${payload.savedDocuments.size} سند)."
                )
            }.onFailure { err ->
                Log.e(TAG, "Backup export failed", err)
                _backupUiState.value = BackupUiState.Error(
                    "خطا در ذخیره فایل پشتیبان: ${err.localizedMessage ?: "مسیر انتخاب‌شده در دسترس نیست."}"
                )
            }
        }
    }

    fun inspectBackupUri(uri: Uri) {
        viewModelScope.launch {
            _backupUiState.value = BackupUiState.Busy("Reading & validating backup file...")
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = getApplication<Application>().contentResolver
                    val stream = resolver.openInputStream(uri)
                        ?: throw IllegalStateException("Could not open selected backup file.")
                    val rawJson = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    BackupSerializer.fromJson(rawJson).getOrThrow()
                }
            }
            result.onSuccess { payload ->
                _backupUiState.value = BackupUiState.Idle
                _pendingRestorePayload.value = payload
            }.onFailure { err ->
                Log.e(TAG, "Backup file validation failed", err)
                _pendingRestorePayload.value = null
                _backupUiState.value = BackupUiState.Error(
                    "فایل پشتیبان معتبر نیست: ${err.localizedMessage ?: "فرمت JSON نادرست است."}"
                )
            }
        }
    }

    fun confirmPendingRestore() {
        val payload = _pendingRestorePayload.value ?: return
        viewModelScope.launch {
            _pendingRestorePayload.value = null
            _backupUiState.value = BackupUiState.Busy("Restoring your learning progress...")
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    repository.restoreBackupPayload(payload)
                }
            }
            result.onSuccess {
                _backupUiState.value = BackupUiState.Success(
                    "بازیابی با موفقیت انجام شد! ${payload.completedScenarios.size} سناریو، ${payload.totalMasteredCount} لغت/جمله، ${payload.bookmarkedPhrases.size} نشان‌شده و ${payload.savedDocuments.size} سند بازگردانی شدند."
                )
            }.onFailure { err ->
                Log.e(TAG, "Backup restore failed", err)
                _backupUiState.value = BackupUiState.Error(
                    "خطا هنگام بازیابی اطلاعات: ${err.localizedMessage ?: "لطفاً دوباره تلاش کنید."}"
                )
            }
        }
    }

    fun cancelPendingRestore() {
        _pendingRestorePayload.value = null
    }

    fun clearBackupStatus() {
        _backupUiState.value = BackupUiState.Idle
    }

    // Home Quick Drill Actions
    fun selectQuickDrillOption(drillId: String, optionId: String) {
        _selectedQuickDrillOptionId.value = optionId
        viewModelScope.launch {
            repository.markQuickDrillCompleted(drillId)
        }
    }

    fun nextQuickDrill() {
        _selectedQuickDrillOptionId.value = null
        viewModelScope.launch {
            repository.advanceDailyDrill()
        }
    }

    // Offline Multi-Turn Roleplay Actions
    fun startScenario(scenario: RoleplayScenario) {
        _activeSession.value = ActiveRoleplaySession(scenario = scenario)
    }

    fun closeScenario() {
        _activeSession.value = null
    }

    fun selectRoleplayOption(optionId: String) {
        val session = _activeSession.value ?: return
        if (session.selectedOptionId != null) return
        val currentTurn = session.scenario.turns.getOrNull(session.currentTurnIndex) ?: return
        val chosen = currentTurn.options.find { it.id == optionId } ?: return
        val newScore = if (chosen.isOptimal) session.optimalCount + 1 else session.optimalCount
        _activeSession.value = session.copy(
            selectedOptionId = optionId,
            showModelReply = true,
            optimalCount = newScore
        )
    }

    fun updateRoleplayDraftNote(text: String) {
        val session = _activeSession.value ?: return
        _activeSession.value = session.copy(userDraftNote = text)
    }

    fun revealModelReply() {
        val session = _activeSession.value ?: return
        _activeSession.value = session.copy(showModelReply = true)
    }

    fun nextRoleplayTurn() {
        val session = _activeSession.value ?: return
        val nextIndex = session.currentTurnIndex + 1
        if (nextIndex >= session.scenario.turns.size) {
            _activeSession.value = session.copy(isFinished = true)
            viewModelScope.launch {
                repository.markScenarioCompleted(
                    scenarioId = session.scenario.id,
                    score = session.optimalCount,
                    totalTurns = session.scenario.turns.size
                )
            }
        } else {
            _activeSession.value = session.copy(
                currentTurnIndex = nextIndex,
                selectedOptionId = null,
                userDraftNote = "",
                showModelReply = false
            )
        }
    }

    // Module A: Interactive Contractor Negotiation Simulator Actions
    fun startNegotiationScenario(scenario: NegotiationSimScenario) {
        _activeNegotiationSession.value = ActiveNegotiationSession(scenario = scenario)
    }

    fun closeNegotiationScenario() {
        _activeNegotiationSession.value = null
    }

    fun selectNegotiationChoice(choiceId: String) {
        val session = _activeNegotiationSession.value ?: return
        if (session.selectedChoiceId != null) return
        val currentTurn = session.scenario.turns.getOrNull(session.currentTurnIndex) ?: return
        val chosen = currentTurn.choices.find { it.id == choiceId } ?: return
        val newIdeal = if (chosen.isIdeal) session.idealCount + 1 else session.idealCount
        _activeNegotiationSession.value = session.copy(
            selectedChoiceId = choiceId,
            idealCount = newIdeal
        )
    }

    fun updateNegotiationCustomDraft(text: String) {
        val session = _activeNegotiationSession.value ?: return
        _activeNegotiationSession.value = session.copy(customDraft = text)
    }

    fun toggleNegotiationRubricItem(index: Int) {
        val session = _activeNegotiationSession.value ?: return
        val updated = if (session.checkedRubricIndices.contains(index)) {
            session.checkedRubricIndices - index
        } else {
            session.checkedRubricIndices + index
        }
        _activeNegotiationSession.value = session.copy(checkedRubricIndices = updated)
    }

    fun revealNegotiationModelComparison() {
        val session = _activeNegotiationSession.value ?: return
        _activeNegotiationSession.value = session.copy(showModelComparison = true)
    }

    fun evaluateNegotiationDraftWithAi() {
        val session = _activeNegotiationSession.value ?: return
        val turn = session.scenario.turns.getOrNull(session.currentTurnIndex) ?: return
        val draft = session.customDraft.trim()
        if (draft.isBlank()) {
            _activeNegotiationSession.value = session.copy(
                aiDraftState = LiveTutorUiState.Error("Write or speak your draft response first.")
            )
            return
        }
        if (!appData.value.isOnlineAiActive) {
            _activeNegotiationSession.value = session.copy(
                showModelComparison = true,
                aiDraftState = LiveTutorUiState.Error(
                    "Offline Mode active — use the structured 4-point Self-Check Rubric and Model Intermediate Reply below."
                )
            )
            return
        }
        viewModelScope.launch {
            _activeNegotiationSession.value = _activeNegotiationSession.value?.copy(
                aiDraftState = LiveTutorUiState.Loading
            )
            try {
                val evaluation = liveTutorService.evaluateResponse(
                    siteSituation = "${session.scenario.title}. ${session.scenario.contractorRole} says: \"${turn.contractorStatement}\"",
                    engineerDraft = draft,
                    focusTopic = session.scenario.categoryTag
                )
                _activeNegotiationSession.value = _activeNegotiationSession.value?.copy(
                    showModelComparison = true,
                    aiDraftState = LiveTutorUiState.Success(evaluation)
                )
                prefsRepo.recordPracticeActivity()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Negotiation draft AI coaching failed", e)
                _activeNegotiationSession.value = _activeNegotiationSession.value?.copy(
                    showModelComparison = true,
                    aiDraftState = LiveTutorUiState.Error(
                        "AI coaching unavailable right now — use the Offline Self-Check Rubric and Model Reply below."
                    )
                )
            }
        }
    }

    fun nextNegotiationTurn() {
        val session = _activeNegotiationSession.value ?: return
        val nextIndex = session.currentTurnIndex + 1
        if (nextIndex >= session.scenario.turns.size) {
            _activeNegotiationSession.value = session.copy(isFinished = true)
            viewModelScope.launch {
                repository.markScenarioCompleted(
                    scenarioId = session.scenario.id,
                    score = session.idealCount,
                    totalTurns = session.scenario.turns.size
                )
            }
        } else {
            _activeNegotiationSession.value = session.copy(
                currentTurnIndex = nextIndex,
                selectedChoiceId = null,
                customDraft = "",
                checkedRubricIndices = emptySet(),
                showModelComparison = false,
                aiDraftState = LiveTutorUiState.Idle
            )
        }
    }

    // Module B: IPC Audit Case Completion Persistence
    fun markIpcAuditCaseCompleted(caseId: String, passed: Boolean) {
        viewModelScope.launch {
            repository.markScenarioCompleted(
                scenarioId = caseId,
                score = if (passed) 1 else 0,
                totalTurns = 1
            )
        }
    }

    // Live AI Tutor Actions
    fun updateTutorFocusTopic(topic: String) {
        _tutorFocusTopic.value = topic
    }

    fun updateTutorSituation(text: String) {
        _tutorSituation.value = text
    }

    fun updateTutorDraft(text: String) {
        _tutorDraft.value = text
    }

    fun applyFollowUpAsNextSituation(followUp: String) {
        _tutorSituation.value = "Contractor replies: \"$followUp\""
        _tutorDraft.value = ""
        _liveTutorState.value = LiveTutorUiState.Idle
    }

    fun evaluateWithLiveAi() {
        val situation = _tutorSituation.value.trim()
        val draft = _tutorDraft.value.trim()
        if (situation.isBlank() || draft.isBlank()) {
            _liveTutorState.value = LiveTutorUiState.Error(
                "Enter both the site situation and your draft response first."
            )
            return
        }
        if (!appData.value.isOnlineAiActive) {
            _liveTutorState.value = LiveTutorUiState.Error(
                if (appData.value.preferences.forceOfflineMode) {
                    "Offline Mode override is enabled. Tap the status badge at the top to switch back to Online AI."
                } else {
                    "No internet connection detected. Use the Offline Scenarios tab until connectivity returns."
                }
            )
            return
        }

        viewModelScope.launch {
            _liveTutorState.value = LiveTutorUiState.Loading
            try {
                val evaluation = liveTutorService.evaluateResponse(
                    siteSituation = situation,
                    engineerDraft = draft,
                    focusTopic = _tutorFocusTopic.value
                )
                _liveTutorState.value = LiveTutorUiState.Success(evaluation)
                prefsRepo.recordPracticeActivity()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor evaluation timed out after fallback", e)
                _liveTutorState.value = LiveTutorUiState.Error(
                    "Evaluation timed out on slow connection. Please try again or switch to Offline Scenarios."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Live AI Tutor evaluation failed", e)
                _liveTutorState.value = LiveTutorUiState.Error(
                    e.localizedMessage ?: "Live AI Tutor failed. Check connection and try again."
                )
            }
        }
    }

    // Docs & Checklists Actions
    fun toggleChecklist(itemKey: String, checked: Boolean) {
        viewModelScope.launch {
            repository.toggleChecklistItem(itemKey, checked)
        }
    }

    fun resetChecklist(group: ChecklistGroup) {
        val prefix = when (group) {
            ChecklistGroup.IPC_REVIEW -> "ipc_"
            ChecklistGroup.REPORT_REVIEW -> "rep_"
        }
        viewModelScope.launch {
            repository.resetChecklistGroup(prefix)
        }
    }

    fun saveDocumentDraft(title: String, docType: String, content: String, existingId: Long = 0L) {
        viewModelScope.launch {
            repository.saveDocument(title, docType, content, existingId)
        }
    }

    fun deleteSavedDocument(id: Long) {
        viewModelScope.launch {
            repository.deleteDocument(id)
        }
    }

    // Phrasebook Actions
    fun updatePhraseSearch(query: String) {
        _phraseSearch.value = query
    }

    fun selectPhraseCategory(category: PhraseCategory?) {
        _selectedPhraseCategory.value = category
    }

    fun toggleOnlyBookmarksFilter() {
        _onlyBookmarksFilter.value = !_onlyBookmarksFilter.value
        if (_onlyBookmarksFilter.value) _onlyLettersFilter.value = false
    }

    fun toggleOnlyLettersFilter() {
        _onlyLettersFilter.value = !_onlyLettersFilter.value
        if (_onlyLettersFilter.value) _onlyBookmarksFilter.value = false
    }

    fun togglePhraseBookmark(phraseId: String) {
        val isBookmarked = appData.value.bookmarkedPhraseIds.contains(phraseId)
        viewModelScope.launch {
            repository.toggleBookmark(phraseId, isBookmarked)
        }
    }

    // 1-Year Course Vocab, Key Sentences & Site Phrasebook (Learn Tab) Actions
    fun setCourseSubMode(mode: Int) {
        _courseSubMode.value = mode.coerceIn(0, 2)
    }

    fun openCourseTab(mode: Int = 0) {
        _courseSubMode.value = mode.coerceIn(0, 2)
        _selectedTab.value = AppTab.LEARN
    }

    fun openPhrasebookTab() {
        _courseSubMode.value = 2
        _selectedTab.value = AppTab.LEARN
    }

    fun selectCourseMonth(month: Int?) {
        _selectedCourseMonth.value = month
        _selectedCourseLesson.value = null
    }

    fun selectCourseLesson(lesson: Int?) {
        _selectedCourseLesson.value = lesson
    }

    fun updateCourseSearch(query: String) {
        _courseSearchQuery.value = query
    }

    fun toggleHideMasteredCourse() {
        _hideMasteredCourse.value = !_hideMasteredCourse.value
    }

    fun toggleVocabMastered(vocabId: String) {
        val mastered = appData.value.masteredVocabIds.contains(vocabId)
        viewModelScope.launch {
            repository.toggleVocabMastered(vocabId, mastered)
        }
    }

    fun toggleSentenceMastered(sentenceId: String) {
        val mastered = appData.value.masteredSentenceIds.contains(sentenceId)
        viewModelScope.launch {
            repository.toggleSentenceMastered(sentenceId, mastered)
        }
    }

    // 54 Weekly Site MoMs Actions
    fun updateMomSearch(query: String) {
        _momSearchQuery.value = query
    }

    fun selectMomPhase(phase: String?) {
        _selectedMomPhase.value = phase
    }

    fun openWeeklyMom(mom: WeeklyMom) {
        _selectedMomWeek.value = mom
    }

    fun closeWeeklyMom() {
        _selectedMomWeek.value = null
    }

    // Global Selection Instant 100% Offline Persian Translation (zero network required, off main thread)
    fun translateSelectedText(selectedText: String) {
        val trimmed = selectedText.trim()
        if (trimmed.isBlank()) return

        translationJob?.cancel()
        translationJob = viewModelScope.launch {
            val dict = _offlineDict.value.ifEmpty {
                runCatching { repository.loadOfflineDictionary() }
                    .onFailure { Log.e(TAG, "Lazy offline dictionary load failed", it) }
                    .getOrDefault(emptyMap())
                    .also { loaded -> if (loaded.isNotEmpty()) _offlineDict.value = loaded }
            }
            val vocabSnapshot = _courseVocab.value
            val sentenceSnapshot = _courseSentences.value
            val offlineResult = withContext(Dispatchers.Default) {
                OfflineTranslator.lookup(
                    rawQuery = trimmed,
                    vocabList = vocabSnapshot,
                    sentenceList = sentenceSnapshot,
                    phraseList = allPhrases,
                    offlineDict = dict
                )
            }
            _selectionTranslation.value = SelectionTranslationState.Showing(
                selectedText = trimmed,
                offlineResult = offlineResult
            )
        }
    }

    fun dismissSelectionTranslation() {
        translationJob?.cancel()
        _selectionTranslation.value = SelectionTranslationState.Idle
    }

    override fun onCleared() {
        networkMonitor.unregister()
        super.onCleared()
    }
}
