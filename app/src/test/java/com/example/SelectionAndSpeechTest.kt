package com.example

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.text.AnnotatedString
import com.example.data.offline.OfflinePhrasebookData
import com.example.ui.components.SiteClipboardManager
import com.example.ui.components.SiteTextToolbar
import com.example.util.OfflineSpeechPlayer
import com.example.util.OfflineTranslator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SelectionAndSpeechTest {

    @Test
    fun scopedToolbarPreventsOldFocusLossFromHidingNewPopup() {
        val rootToolbar = SiteTextToolbar()
        val cardAToken = Any()
        val cardBToken = Any()
        val cardAToolbar = rootToolbar.createScopedToolbar(cardAToken)
        val cardBToolbar = rootToolbar.createScopedToolbar(cardBToken)

        // 1. User selects text in Card A
        cardAToolbar.showMenu(
            rect = Rect.Zero,
            onCopyRequested = {},
            onPasteRequested = null,
            onCutRequested = null,
            onSelectAllRequested = null
        )
        assertTrue(rootToolbar.menuState.visible)
        assertEquals(TextToolbarStatus.Shown, cardAToolbar.status)

        // 2. User now long-presses a word in Card B -> Card B opens menu
        var copiedB = false
        cardBToolbar.showMenu(
            rect = Rect.Zero,
            onCopyRequested = { copiedB = true },
            onPasteRequested = null,
            onCutRequested = null,
            onSelectAllRequested = null
        )

        // 3. Delayed focus-loss hide() fires from Search TextField (root) AND Card A
        rootToolbar.hide()
        cardAToolbar.hide()

        // Card B's popup MUST remain visible!
        assertTrue(
            "Old focus-loss hide() must NOT dismiss Card B's active selection bar",
            rootToolbar.menuState.visible
        )
        assertEquals(TextToolbarStatus.Shown, cardBToolbar.status)

        // Clicking copy invokes Card B's callback
        rootToolbar.menuState.onCopy?.invoke()
        assertTrue(copiedB)

        // Card B hiding itself or user dismissing via forceHide closes cleanly
        cardBToolbar.hide()
        assertFalse(rootToolbar.menuState.visible)
    }

    @Test
    fun siteClipboardManagerCapturesCopiedSelectionSynchronously() {
        val delegate = object : ClipboardManager {
            var stored: AnnotatedString? = null
            override fun setText(annotatedString: AnnotatedString) {
                stored = annotatedString
            }
            override fun getText(): AnnotatedString? = stored
        }
        val siteClipboard = SiteClipboardManager(delegate)
        siteClipboard.setText(AnnotatedString("concrete cover"))

        assertEquals("concrete cover", siteClipboard.lastCopiedText)
        assertEquals("concrete cover", delegate.stored?.text)

        siteClipboard.clearCaptured()
        assertEquals("", siteClipboard.lastCopiedText)
    }

    @Test
    fun offlineTranslatorUsesBundledDictionaryAsset() {
        val dictFile = File("src/main/assets/offline_dict_en_fa.json").takeIf { it.exists() }
            ?: File("app/src/main/assets/offline_dict_en_fa.json")
        assertTrue("offline_dict_en_fa.json should exist in assets", dictFile.exists())

        val jsonText = dictFile.readText(Charsets.UTF_8)
        val offlineDict = mutableMapOf<String, String>()
        Regex("\"([^\"]+)\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").findAll(jsonText).forEach { m ->
            offlineDict[m.groupValues[1].lowercase()] = m.groupValues[2]
        }
        assertTrue("Expected >2500 offline dictionary entries, got ${offlineDict.size}", offlineDict.size > 2500)

        val single = OfflineTranslator.lookup(
            rawQuery = "compaction",
            vocabList = emptyList(),
            sentenceList = emptyList(),
            phraseList = OfflinePhrasebookData.phrases,
            offlineDict = offlineDict
        )
        assertNotNull("Expected offline exact match for 'compaction'", single.exactMatch)

        val sentence = OfflineTranslator.lookup(
            rawQuery = "Please verify the concrete cover before concrete pour",
            vocabList = emptyList(),
            sentenceList = emptyList(),
            phraseList = OfflinePhrasebookData.phrases,
            offlineDict = offlineDict
        )
        assertTrue(
            "Expected word-by-word offline breakdown, got ${sentence.wordBreakdown.size}",
            sentence.wordBreakdown.size >= 5
        )
    }

    @Test
    fun speechNaturalizerExpandsEngineeringUnitsAndAbbreviations() {
        val raw = "\"Check 50 mm cover, 35 MPa strength, 120 m³ pour, w/c ratio — see MoM Ref: No. 12.\""
        val spoken = OfflineSpeechPlayer.naturalizeForSpeech(raw)

        assertTrue(spoken.contains("50 millimeters"))
        assertTrue(spoken.contains("35 megapascals"))
        assertTrue(spoken.contains("120 cubic meters"))
        assertTrue(spoken.contains("water cement"))
        assertTrue(spoken.contains("Minutes of Meeting"))
        assertTrue(spoken.contains("Reference,"))
        assertTrue(spoken.contains("Number 12"))
        assertFalse(spoken.contains("\""))
        assertFalse(spoken.contains("—"))
    }

    @Test
    fun offlineModulesJsonAssetsExistAndContainAllRequiredCases() {
        fun assetFile(name: String): File =
            File("src/main/assets/$name").takeIf { it.exists() }
                ?: File("app/src/main/assets/$name")

        val negJson = assetFile("negotiation_scenarios.json").readText(Charsets.UTF_8)
        for (i in 1..8) {
            assertTrue("Missing negotiation scenario neg_0$i", negJson.contains("\"id\": \"neg_0$i\""))
        }
        assertTrue(negJson.contains("WEAK_PASSIVE"))
        assertTrue(negJson.contains("TOO_AGGRESSIVE"))
        assertTrue(negJson.contains("FIRM_DIPLOMATIC"))

        val ipcJson = assetFile("ipc_audit_lab.json").readText(Charsets.UTF_8)
        for (i in 1..4) {
            assertTrue("Missing IPC audit case ipc_case_0$i", ipcJson.contains("\"id\": \"ipc_case_0$i\""))
        }
        assertTrue(ipcJson.contains("IPC_DEDUCTIONS"))
        assertTrue(ipcJson.contains("PROGRESS_REPORTS"))
        assertTrue(ipcJson.contains("MOM_ACTIONS"))

        val letterJson = assetFile("letter_builder_templates.json").readText(Charsets.UTF_8)
        val requiredTemplates = listOf(
            "smart_ncr_cover",
            "smart_site_instruction",
            "smart_delay_notice",
            "smart_material_reject",
            "smart_claim_reject",
            "smart_rfi_drawings"
        )
        requiredTemplates.forEach { id ->
            assertTrue("Missing smart letter template $id", letterJson.contains("\"id\": \"$id\""))
        }
        assertTrue(letterJson.contains("STANDARD_REMINDER"))
        assertTrue(letterJson.contains("FIRM_CONTRACTUAL"))
        assertTrue(letterJson.contains("FINAL_WARNING"))
    }

    @Test
    fun smartLetterRendererSwapsTonePhrasesAndFillsFields() {
        val template = com.example.model.SmartLetterTemplate(
            id = "test_tpl",
            code = "LTR-TEST",
            title = "Test Letter",
            badge = "TEST",
            subtitle = "Sub",
            defaultSubject = "Notice for {{location}}",
            fields = listOf(
                com.example.model.SmartLetterField("doc_ref", "Ref", "001"),
                com.example.model.SmartLetterField("contractor", "Contractor", "ABC Ltd"),
                com.example.model.SmartLetterField("location", "Location", "Tower A"),
                com.example.model.SmartLetterField("deadline", "Deadline", "48 hours")
            ),
            openingBlocks = listOf("Opening for {{location}}."),
            contractualRefBlocks = listOf("Under Sub-Clause 7.5."),
            observationBlocks = listOf("Observed defect at {{location}}."),
            actionDeadlineBlocks = listOf("rectify within {{deadline}}."),
            closingBlocks = listOf("All costs borne by Contractor."),
            toneVariants = mapOf(
                com.example.model.LetterToneLevel.STANDARD_REMINDER to com.example.model.LetterToneVariant(
                    openingVerbPhrase = "We kindly advise that",
                    actionDirectivePhrase = "You are kindly requested to",
                    closingClause = "Thank you for your prompt cooperation.",
                    persianLegalWeightNote = "یادآوری"
                ),
                com.example.model.LetterToneLevel.FIRM_CONTRACTUAL to com.example.model.LetterToneVariant(
                    openingVerbPhrase = "Please be formally advised that",
                    actionDirectivePhrase = "You are hereby instructed to",
                    closingClause = "Payment remains withheld under Sub-Clause 14.6.",
                    persianLegalWeightNote = "قاطع"
                ),
                com.example.model.LetterToneLevel.FINAL_WARNING to com.example.model.LetterToneVariant(
                    openingVerbPhrase = "TAKE FINAL WARNING that",
                    actionDirectivePhrase = "You are strictly ordered to",
                    closingClause = "Failure within {{deadline}} triggers Sub-Clause 7.6.",
                    persianLegalWeightNote = "نهایی"
                )
            )
        )

        val reminder = com.example.data.offline.SupervisionLabAssetLoader.renderSmartLetter(
            template, mapOf("location" to "Zone B"), com.example.model.LetterToneLevel.STANDARD_REMINDER, 0, 0, 0, 0, 0
        )
        val finalWarn = com.example.data.offline.SupervisionLabAssetLoader.renderSmartLetter(
            template, mapOf("location" to "Zone B"), com.example.model.LetterToneLevel.FINAL_WARNING, 0, 0, 0, 0, 0
        )

        assertTrue(reminder.contains("Notice for Zone B"))
        assertTrue(reminder.contains("You are kindly requested to rectify within 48 hours."))
        assertTrue(finalWarn.contains("TAKE FINAL WARNING"))
        assertTrue(finalWarn.contains("Failure within 48 hours triggers Sub-Clause 7.6."))
    }
}
