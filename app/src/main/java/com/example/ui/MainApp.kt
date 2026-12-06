package com.example.ui

import android.app.Activity
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.AppTab
import com.example.ui.components.ConnectivityStatusPill
import com.example.ui.components.FloatingSelectionActionBar
import com.example.ui.components.HowItWorksGuideSheet
import com.example.ui.components.SelectionTranslationSheet
import com.example.ui.components.SelectionTranslationState
import com.example.ui.components.SiteClipboardManager
import com.example.ui.components.SiteTextToolbar
import com.example.ui.screens.DocsScreen
import com.example.ui.screens.FieldQuickScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnHubScreen
import com.example.ui.screens.RoleplayScreen
import com.example.ui.screens.SettingsScreen
import com.example.util.DeviceActions
import com.example.util.MaleVoiceAccent
import com.example.util.OfflineSpeechPlayer
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteEngApp(viewModel: SiteEngViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val appData by viewModel.appData.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedQuickDrillOptionId by viewModel.selectedQuickDrillOptionId.collectAsStateWithLifecycle()
    val roleplaySubMode by viewModel.roleplaySubMode.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val tutorFocusTopic by viewModel.tutorFocusTopic.collectAsStateWithLifecycle()
    val tutorSituation by viewModel.tutorSituation.collectAsStateWithLifecycle()
    val tutorDraft by viewModel.tutorDraft.collectAsStateWithLifecycle()
    val liveTutorState by viewModel.liveTutorState.collectAsStateWithLifecycle()
    val phraseSearch by viewModel.phraseSearch.collectAsStateWithLifecycle()
    val selectedPhraseCategory by viewModel.selectedPhraseCategory.collectAsStateWithLifecycle()
    val onlyBookmarks by viewModel.onlyBookmarksFilter.collectAsStateWithLifecycle()
    val onlyLetters by viewModel.onlyLettersFilter.collectAsStateWithLifecycle()
    val docsSubTab by viewModel.docsSubTab.collectAsStateWithLifecycle()
    val courseVocab by viewModel.courseVocab.collectAsStateWithLifecycle()
    val courseSentences by viewModel.courseSentences.collectAsStateWithLifecycle()
    val courseSubMode by viewModel.courseSubMode.collectAsStateWithLifecycle()
    val selectedCourseMonth by viewModel.selectedCourseMonth.collectAsStateWithLifecycle()
    val selectedCourseLesson by viewModel.selectedCourseLesson.collectAsStateWithLifecycle()
    val courseSearchQuery by viewModel.courseSearchQuery.collectAsStateWithLifecycle()
    val hideMasteredCourse by viewModel.hideMasteredCourse.collectAsStateWithLifecycle()
    val weeklyMoms by viewModel.weeklyMoms.collectAsStateWithLifecycle()
    val momSearchQuery by viewModel.momSearchQuery.collectAsStateWithLifecycle()
    val selectedMomPhase by viewModel.selectedMomPhase.collectAsStateWithLifecycle()
    val selectedMomWeek by viewModel.selectedMomWeek.collectAsStateWithLifecycle()
    val negotiationScenarios by viewModel.negotiationScenarios.collectAsStateWithLifecycle()
    val activeNegotiationSession by viewModel.activeNegotiationSession.collectAsStateWithLifecycle()
    val ipcAuditCases by viewModel.ipcAuditCases.collectAsStateWithLifecycle()
    val redPenPhrases by viewModel.redPenPhrases.collectAsStateWithLifecycle()
    val smartLetterTemplates by viewModel.smartLetterTemplates.collectAsStateWithLifecycle()
    val selectionTranslation by viewModel.selectionTranslation.collectAsStateWithLifecycle()
    val backupUiState by viewModel.backupUiState.collectAsStateWithLifecycle()
    val pendingRestorePayload by viewModel.pendingRestorePayload.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }
    var showHowItWorksSheet by remember { mutableStateOf(false) }

    // Global custom TextToolbar + ClipboardManager enabling Copy, Share & instant Offline Persian Translation anywhere in the app
    val siteTextToolbar = remember { SiteTextToolbar() }
    val systemClipboard = LocalClipboardManager.current
    val siteClipboard = remember(systemClipboard) { SiteClipboardManager(systemClipboard) }

    // Offline Natural Male Text-to-Speech lifecycle
    val speechPlayer = remember(context) { OfflineSpeechPlayer(context) }
    var voiceAccent by remember { mutableStateOf(MaleVoiceAccent.US) }
    DisposableEffect(speechPlayer) {
        onDispose { speechPlayer.shutdown() }
    }

    // Zero-permission system Speech Recognizer launcher
    var pendingSpeechCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = matches?.firstOrNull().orEmpty()
            if (spokenText.isNotBlank()) {
                pendingSpeechCallback?.invoke(spokenText)
            }
        }
        pendingSpeechCallback = null
    }

    fun launchVoiceInput(prompt: String, onResult: (String) -> Unit) {
        pendingSpeechCallback = onResult
        try {
            speechLauncher.launch(DeviceActions.createSpeechInputIntent(prompt))
        } catch (_: Exception) {
            pendingSpeechCallback = null
            scope.launch {
                snackbarHostState.showSnackbar("Voice dictation is not available on this device—type your reply instead.")
            }
        }
    }

    fun copyWithToast(label: String, text: String) {
        DeviceActions.copyToClipboard(context, label, text)
        scope.launch {
            snackbarHostState.showSnackbar("Copied $label to clipboard")
        }
    }

    fun openExternalUrl(url: String) {
        val opened = DeviceActions.openUrl(context, url)
        if (!opened) {
            DeviceActions.copyToClipboard(context, "GitHub Link", url)
            scope.launch {
                snackbarHostState.showSnackbar("No browser found — link copied to clipboard.")
            }
        }
    }

    fun extractSelectedTextViaCopy(): String {
        siteClipboard.clearCaptured()
        siteTextToolbar.menuState.onCopy?.invoke()
        siteTextToolbar.forceHide()
        val captured = siteClipboard.lastCopiedText.trim()
        return captured.ifBlank { DeviceActions.readClipboardText(context).trim() }
    }

    val todayDrill = remember(appData.preferences.dailyDrillIndex, viewModel.allQuickDrills) {
        val idx = appData.preferences.dailyDrillIndex % viewModel.allQuickDrills.size.coerceAtLeast(1)
        viewModel.allQuickDrills[idx]
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "SiteEng",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    actions = {
                        ConnectivityStatusPill(
                            isOnlineAiActive = appData.isOnlineAiActive,
                            isForcedOffline = appData.preferences.forceOfflineMode,
                            onClick = {
                                viewModel.toggleForceOfflineMode()
                                scope.launch {
                                    val nextForced = !appData.preferences.forceOfflineMode
                                    snackbarHostState.showSnackbar(
                                        if (nextForced) "Switched to Offline Mode (all core modules active)."
                                        else if (appData.isDeviceOnline) "Online AI Tutor enabled."
                                        else "Offline Mode (device currently has no internet)."
                                    )
                                }
                            }
                        )
                        IconButton(
                            onClick = {
                                viewModel.togglePersianNotes()
                                scope.launch {
                                    val nextState = !appData.preferences.showPersianNotes
                                    snackbarHostState.showSnackbar(
                                        if (nextState) "Persian usage notes shown" else "Persian usage notes hidden"
                                    )
                                }
                            },
                            modifier = Modifier.testTag("toggle_persian_notes_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = stringResource(R.string.cd_toggle_persian),
                                tint = if (appData.preferences.showPersianNotes) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(
                            onClick = { viewModel.toggleDarkTheme() },
                            modifier = Modifier.testTag("toggle_theme_btn")
                        ) {
                            Icon(
                                imageVector = if (appData.preferences.darkThemeEnabled) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = stringResource(R.string.cd_toggle_theme)
                            )
                        }
                        IconButton(
                            onClick = { showSettings = !showSettings },
                            modifier = Modifier.testTag("open_settings_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = if (showSettings) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                }
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useNavigationRail && !showSettings) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    siteTextToolbar.forceHide()
                                    showSettings = false
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        AppTab.entries.forEach { tab ->
                            val selected = !showSettings && selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    siteTextToolbar.forceHide()
                                    showSettings = false
                                    viewModel.selectTab(tab)
                                },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        // Provide global SiteTextToolbar & SiteClipboardManager so every per-card SelectableBlock across all screens
                        // triggers the Copy / Share / Instant Offline Persian Translate bar with zero LazyColumn conflicts.
                        CompositionLocalProvider(
                            LocalTextToolbar provides siteTextToolbar,
                            LocalClipboardManager provides siteClipboard
                        ) {
                            key(selectedTab, showSettings) {
                                if (showSettings) {
                                    SettingsScreen(
                                        appData = appData,
                                        selectedVoiceAccent = voiceAccent,
                                        backupUiState = backupUiState,
                                        pendingRestorePayload = pendingRestorePayload,
                                        suggestedBackupFilename = viewModel.buildSuggestedBackupFilename(),
                                        onSelectVoiceAccent = { accent ->
                                            voiceAccent = accent
                                            speechPlayer.setAccent(accent)
                                        },
                                        onTestVoice = {
                                            speechPlayer.speak(
                                                "Good morning team. Please ensure the pre-pour rebar inspection and cube testing are signed off prior to concrete placement."
                                            )
                                        },
                                        onBack = { showSettings = false },
                                        onSetFontScale = viewModel::setFontScale,
                                        onTogglePersianNotes = viewModel::togglePersianNotes,
                                        onToggleForceOffline = viewModel::toggleForceOfflineMode,
                                        onOpenHowItWorks = {
                                            showSettings = false
                                            showHowItWorksSheet = true
                                        },
                                        onExportBackupUri = viewModel::exportBackupToUri,
                                        onInspectBackupUri = viewModel::inspectBackupUri,
                                        onConfirmRestore = viewModel::confirmPendingRestore,
                                        onCancelRestore = viewModel::cancelPendingRestore,
                                        onClearBackupStatus = viewModel::clearBackupStatus,
                                        onOpenUrl = ::openExternalUrl,
                                        onCopyText = ::copyWithToast
                                    )
                                } else {
                                    when (selectedTab) {
                                        AppTab.HOME -> HomeScreen(
                                            appData = appData,
                                            todayDrill = todayDrill,
                                            allSitePhrases = viewModel.allPhrases,
                                            redPenPhrases = redPenPhrases,
                                            negotiationScenarios = negotiationScenarios,
                                            roleplayScenarios = viewModel.allScenarios,
                                            ipcAuditCases = ipcAuditCases,
                                            totalScenarios = viewModel.allScenarios.size + negotiationScenarios.size + ipcAuditCases.size,
                                            totalCourseVocab = courseVocab.size,
                                            totalCourseSentences = courseSentences.size,
                                            totalWeeklyMoms = weeklyMoms.size,
                                            selectedDrillOptionId = selectedQuickDrillOptionId,
                                            onSelectDrillOption = viewModel::selectQuickDrillOption,
                                            onNextDrill = viewModel::nextQuickDrill,
                                            onSpeakText = { speechPlayer.speak(it) },
                                            onCopyText = ::copyWithToast,
                                            onStartBeginnerScenario = viewModel::startGuidedBeginnerScenario,
                                            onOpenFieldQuick = { viewModel.selectTab(AppTab.FIELD_QUICK) },
                                            onOpenHowItWorks = { showHowItWorksSheet = true },
                                            onDismissWelcomeGuide = viewModel::dismissWelcomeGuide,
                                            onReplayNegotiation = { scenario ->
                                                viewModel.startNegotiationScenario(scenario)
                                                viewModel.openNegotiationSimTab()
                                            },
                                            onReplayRoleplay = { scenario ->
                                                viewModel.startScenario(scenario)
                                                viewModel.setRoleplaySubMode(1)
                                                viewModel.selectTab(AppTab.ROLEPLAY)
                                            },
                                            onNavigateTab = viewModel::selectTab,
                                            onOpenCourseTab = viewModel::openCourseTab,
                                            onOpenPhrasebook = viewModel::openPhrasebookTab,
                                            onOpenDocsSubTab = viewModel::openDocsSubTab,
                                            onOpenWeeklyMoms = viewModel::openWeeklyMomsTab,
                                            onOpenCheatSheet = viewModel::openCheatSheetTab,
                                            onOpenNegotiationSim = viewModel::openNegotiationSimTab,
                                            onOpenLiveTutor = viewModel::openLiveTutorTab
                                        )
                                        AppTab.FIELD_QUICK -> FieldQuickScreen(
                                            bookmarkedIds = appData.bookmarkedPhraseIds,
                                            onToggleBookmark = viewModel::togglePhraseBookmark,
                                            onSpeakText = { speechPlayer.speak(it) },
                                            onCopyText = ::copyWithToast,
                                            onShareText = { subject, text ->
                                                DeviceActions.sharePlainText(context, subject, text)
                                            },
                                            onSaveNote = { title, type, content ->
                                                viewModel.saveDocumentDraft(title, type, content)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Saved \"$title\" to My Site Cheat-Sheet")
                                                }
                                            },
                                            onOpenLetterBuilder = { viewModel.openDocsSubTab(1) },
                                            onOpenIpcLab = { viewModel.openDocsSubTab(0) }
                                        )
                                        AppTab.ROLEPLAY -> RoleplayScreen(
                                            subMode = roleplaySubMode,
                                            onSelectSubMode = viewModel::setRoleplaySubMode,
                                            negotiationScenarios = negotiationScenarios,
                                            activeNegotiationSession = activeNegotiationSession,
                                            scenarios = viewModel.allScenarios,
                                            completedScenarios = appData.completedScenarios,
                                            activeSession = activeSession,
                                            showPersianNotes = appData.preferences.showPersianNotes,
                                            isOnlineAiActive = appData.isOnlineAiActive,
                                            isForcedOffline = appData.preferences.forceOfflineMode,
                                            tutorFocusTopic = tutorFocusTopic,
                                            tutorSituation = tutorSituation,
                                            tutorDraft = tutorDraft,
                                            liveTutorState = liveTutorState,
                                            onStartNegotiation = viewModel::startNegotiationScenario,
                                            onCloseNegotiation = viewModel::closeNegotiationScenario,
                                            onSelectNegotiationChoice = viewModel::selectNegotiationChoice,
                                            onUpdateNegotiationDraft = viewModel::updateNegotiationCustomDraft,
                                            onToggleNegotiationRubric = viewModel::toggleNegotiationRubricItem,
                                            onRevealNegotiationModel = viewModel::revealNegotiationModelComparison,
                                            onEvaluateNegotiationDraftAi = viewModel::evaluateNegotiationDraftWithAi,
                                            onNextNegotiationTurn = viewModel::nextNegotiationTurn,
                                            onStartScenario = viewModel::startScenario,
                                            onCloseScenario = viewModel::closeScenario,
                                            onSelectRoleplayOption = viewModel::selectRoleplayOption,
                                            onUpdateRoleplayDraft = viewModel::updateRoleplayDraftNote,
                                            onRevealModelReply = viewModel::revealModelReply,
                                            onNextRoleplayTurn = viewModel::nextRoleplayTurn,
                                            onUpdateTutorFocus = viewModel::updateTutorFocusTopic,
                                            onUpdateTutorSituation = viewModel::updateTutorSituation,
                                            onUpdateTutorDraft = viewModel::updateTutorDraft,
                                            onEvaluateLiveAi = viewModel::evaluateWithLiveAi,
                                            onApplyFollowUp = viewModel::applyFollowUpAsNextSituation,
                                            onRequestVoiceInput = ::launchVoiceInput,
                                            onSpeakText = { speechPlayer.speak(it) },
                                            onCopyText = ::copyWithToast
                                        )
                                        AppTab.DOCS -> DocsScreen(
                                            subTab = docsSubTab,
                                            onSelectSubTab = viewModel::setDocsSubTab,
                                            ipcAuditCases = ipcAuditCases,
                                            redPenPhrases = redPenPhrases,
                                            smartLetterTemplates = smartLetterTemplates,
                                            completedCases = appData.completedScenarios,
                                            allSitePhrases = viewModel.allPhrases,
                                            bookmarkedIds = appData.bookmarkedPhraseIds,
                                            checklists = viewModel.allChecklists,
                                            checklistStates = appData.checklistStates,
                                            templates = viewModel.allDocumentTemplates,
                                            negotiationScripts = viewModel.allNegotiationScripts,
                                            savedDocuments = appData.savedDocuments,
                                            weeklyMoms = weeklyMoms,
                                            momSearchQuery = momSearchQuery,
                                            selectedMomPhase = selectedMomPhase,
                                            activeMom = selectedMomWeek,
                                            showPersianNotes = appData.preferences.showPersianNotes,
                                            onCompleteIpcCase = viewModel::markIpcAuditCaseCompleted,
                                            onToggleBookmark = viewModel::togglePhraseBookmark,
                                            onToggleChecklist = viewModel::toggleChecklist,
                                            onResetChecklist = viewModel::resetChecklist,
                                            onSaveDocument = { title, type, content ->
                                                viewModel.saveDocumentDraft(title, type, content)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Saved \"$title\" to My Site Cheat-Sheet")
                                                }
                                            },
                                            onDeleteDocument = { id ->
                                                viewModel.deleteSavedDocument(id)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Draft deleted")
                                                }
                                            },
                                            onMomSearchChange = viewModel::updateMomSearch,
                                            onSelectMomPhase = viewModel::selectMomPhase,
                                            onOpenMom = viewModel::openWeeklyMom,
                                            onCloseMom = viewModel::closeWeeklyMom,
                                            onCopyText = ::copyWithToast,
                                            onShareText = { subject, text ->
                                                DeviceActions.sharePlainText(context, subject, text)
                                            },
                                            onSpeakText = { speechPlayer.speak(it) },
                                            onTranslateText = viewModel::translateSelectedText
                                        )
                                        AppTab.LEARN -> LearnHubScreen(
                                            subMode = courseSubMode,
                                            onSelectSubMode = viewModel::setCourseSubMode,
                                            allVocab = courseVocab,
                                            allSentences = courseSentences,
                                            masteredVocabIds = appData.masteredVocabIds,
                                            masteredSentenceIds = appData.masteredSentenceIds,
                                            selectedMonth = selectedCourseMonth,
                                            selectedLesson = selectedCourseLesson,
                                            courseSearchQuery = courseSearchQuery,
                                            hideMastered = hideMasteredCourse,
                                            onSelectMonth = viewModel::selectCourseMonth,
                                            onSelectLesson = viewModel::selectCourseLesson,
                                            onCourseSearchChange = viewModel::updateCourseSearch,
                                            onToggleHideMastered = viewModel::toggleHideMasteredCourse,
                                            onToggleVocabMastered = viewModel::toggleVocabMastered,
                                            onToggleSentenceMastered = viewModel::toggleSentenceMastered,
                                            allPhrases = viewModel.allPhrases,
                                            phraseSearchQuery = phraseSearch,
                                            selectedPhraseCategory = selectedPhraseCategory,
                                            onlyBookmarks = onlyBookmarks,
                                            onlyLetters = onlyLetters,
                                            bookmarkedIds = appData.bookmarkedPhraseIds,
                                            showPersianNotes = appData.preferences.showPersianNotes,
                                            onPhraseSearchChange = viewModel::updatePhraseSearch,
                                            onSelectPhraseCategory = viewModel::selectPhraseCategory,
                                            onToggleOnlyBookmarks = viewModel::toggleOnlyBookmarksFilter,
                                            onToggleOnlyLetters = viewModel::toggleOnlyLettersFilter,
                                            onToggleBookmark = viewModel::togglePhraseBookmark,
                                            onSpeakText = { speechPlayer.speak(it) },
                                            onCopyText = ::copyWithToast,
                                            onShareText = { subject, text ->
                                                DeviceActions.sharePlainText(context, subject, text)
                                            },
                                            onTranslateText = viewModel::translateSelectedText
                                        )
                                    }
                                }
                            }
                        }

                        // Floating Copy / Share / Persian Translate Bar whenever user selects any word or sentence
                        FloatingSelectionActionBar(
                            menuState = siteTextToolbar.menuState,
                            onCopyClicked = {
                                val copied = extractSelectedTextViaCopy()
                                if (copied.isNotBlank()) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("متن انتخاب‌شده کپی شد")
                                    }
                                }
                            },
                            onShareClicked = {
                                val selected = extractSelectedTextViaCopy()
                                if (selected.isNotBlank()) {
                                    DeviceActions.sharePlainText(context, "SiteEng Excerpt", selected)
                                }
                            },
                            onTranslateClicked = {
                                val selected = extractSelectedTextViaCopy()
                                if (selected.isNotBlank()) {
                                    viewModel.translateSelectedText(selected)
                                }
                            },
                            onCutClicked = {
                                siteTextToolbar.menuState.onCut?.invoke()
                                siteTextToolbar.forceHide()
                            },
                            onPasteClicked = {
                                siteTextToolbar.menuState.onPaste?.invoke()
                                siteTextToolbar.forceHide()
                            },
                            onSelectAllClicked = {
                                siteTextToolbar.menuState.onSelectAll?.invoke()
                            },
                            onDismiss = { siteTextToolbar.forceHide() },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }
        }
    }

    // Reopenable Bilingual "How It Works & Service Guide" Bottom Sheet
    if (showHowItWorksSheet) {
        HowItWorksGuideSheet(
            isWelcomeCardHidden = appData.preferences.hasDismissedWelcomeGuide,
            onDismiss = { showHowItWorksSheet = false },
            onRestoreWelcomeCard = viewModel::showWelcomeGuideCard,
            onStartBeginnerScenario = viewModel::startGuidedBeginnerScenario,
            onOpenFieldQuick = { viewModel.selectTab(AppTab.FIELD_QUICK) },
            onOpenDocs = { viewModel.selectTab(AppTab.DOCS) },
            onOpenLearn = { viewModel.openCourseTab(0) }
        )
    }

    // Instant 100% Offline Persian Translation Bottom Sheet
    val currentTranslation = selectionTranslation
    if (currentTranslation is SelectionTranslationState.Showing) {
        SelectionTranslationSheet(
            state = currentTranslation,
            onSpeakText = { speechPlayer.speak(it) },
            onCopyText = ::copyWithToast,
            onShareText = { subject, text ->
                DeviceActions.sharePlainText(context, subject, text)
            },
            onDismiss = viewModel::dismissSelectionTranslation
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.FIELD_QUICK -> if (selected) Icons.Rounded.Bolt else Icons.Outlined.Bolt
    AppTab.ROLEPLAY -> if (selected) Icons.Rounded.RecordVoiceOver else Icons.Outlined.RecordVoiceOver
    AppTab.DOCS -> if (selected) Icons.Rounded.Description else Icons.Outlined.Description
    AppTab.LEARN -> if (selected) Icons.Rounded.School else Icons.Outlined.School
}
