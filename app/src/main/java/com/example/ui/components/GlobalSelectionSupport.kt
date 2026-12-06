package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.VibrantEmerald
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.VibrantSky
import com.example.util.DeviceActions
import com.example.util.OfflineTranslationResult

data class SelectionMenuState(
    val visible: Boolean = false,
    val onCopy: (() -> Unit)? = null,
    val onPaste: (() -> Unit)? = null,
    val onCut: (() -> Unit)? = null,
    val onSelectAll: (() -> Unit)? = null
)

/**
 * Wraps the system Compose ClipboardManager so that whenever SelectionManager invokes
 * copy(), we synchronously capture the exact selected text in memory while still copying
 * it to Android's clipboard. Prevents empty reads or stale clipboard races on Android 13+.
 */
class SiteClipboardManager(
    private val delegate: ClipboardManager
) : ClipboardManager {
    var lastCopiedText: String = ""
        private set

    fun clearCaptured() {
        lastCopiedText = ""
    }

    override fun setText(annotatedString: AnnotatedString) {
        lastCopiedText = annotatedString.text
        delegate.setText(annotatedString)
    }

    override fun getText(): AnnotatedString? = delegate.getText()

    override fun hasText(): Boolean = delegate.hasText()
}

/**
 * Isolated per-card / per-block SelectionContainer wrapper with its own owner-scoped
 * TextToolbar proxy.
 *
 * Why owner scoping matters:
 * When the user moves selection from a search field (OutlinedTextField) or Card A to Card B,
 * Compose fires focus-loss hide() on the old widget around the same frame Card B calls showMenu().
 * Owner scoping ensures an old widget's hide() NEVER dismisses the newly opened selection bar.
 */
@Composable
fun SelectableBlock(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val parentToolbar = LocalTextToolbar.current
    val ownerToken = remember { Any() }
    val scopedToolbar = remember(parentToolbar, ownerToken) {
        if (parentToolbar is SiteTextToolbar) {
            parentToolbar.createScopedToolbar(ownerToken)
        } else {
            parentToolbar
        }
    }

    CompositionLocalProvider(LocalTextToolbar provides scopedToolbar) {
        SelectionContainer(modifier = modifier) {
            content()
        }
    }
}

/**
 * Provides full Copy / Share / Offline Persian Translation selection support INSIDE ModalBottomSheets
 * and Dialogs (which render in separate Android windows outside MainApp's root Scaffold overlay).
 */
@Composable
fun SelectionAwareSheetContent(
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val sheetToolbar = remember { SiteTextToolbar() }
    val systemClipboard = LocalClipboardManager.current
    val sheetClipboard = remember(systemClipboard) { SiteClipboardManager(systemClipboard) }

    fun extractSelection(): String {
        sheetClipboard.clearCaptured()
        sheetToolbar.menuState.onCopy?.invoke()
        sheetToolbar.forceHide()
        val captured = sheetClipboard.lastCopiedText.trim()
        return captured.ifBlank { DeviceActions.readClipboardText(context).trim() }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        CompositionLocalProvider(
            LocalTextToolbar provides sheetToolbar,
            LocalClipboardManager provides sheetClipboard
        ) {
            content()
        }

        FloatingSelectionActionBar(
            menuState = sheetToolbar.menuState,
            onCopyClicked = {
                val copied = extractSelection()
                if (copied.isNotBlank()) onCopyText("selection", copied)
            },
            onShareClicked = {
                val selected = extractSelection()
                if (selected.isNotBlank()) onShareText("SiteEng Excerpt", selected)
            },
            onTranslateClicked = {
                val selected = extractSelection()
                if (selected.isNotBlank()) onTranslateText(selected)
            },
            onCutClicked = {
                sheetToolbar.menuState.onCut?.invoke()
                sheetToolbar.forceHide()
            },
            onPasteClicked = {
                sheetToolbar.menuState.onPaste?.invoke()
                sheetToolbar.forceHide()
            },
            onSelectAllClicked = {
                sheetToolbar.menuState.onSelectAll?.invoke()
            },
            onDismiss = { sheetToolbar.forceHide() },
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

/**
 * Custom Compose TextToolbar that intercepts long-press word & sentence selection globally
 * across the app to provide Copy, Share, and instant 100% Offline Persian Translation.
 */
class SiteTextToolbar : TextToolbar {
    private val rootOwner = Any()
    private var activeOwner: Any? = null

    var menuState by mutableStateOf(SelectionMenuState())
        private set

    override val status: TextToolbarStatus
        get() = if (menuState.visible) TextToolbarStatus.Shown else TextToolbarStatus.Hidden

    fun createScopedToolbar(ownerToken: Any): TextToolbar = object : TextToolbar {
        override val status: TextToolbarStatus
            get() = if (menuState.visible && activeOwner === ownerToken) {
                TextToolbarStatus.Shown
            } else {
                TextToolbarStatus.Hidden
            }

        override fun showMenu(
            rect: Rect,
            onCopyRequested: (() -> Unit)?,
            onPasteRequested: (() -> Unit)?,
            onCutRequested: (() -> Unit)?,
            onSelectAllRequested: (() -> Unit)?
        ) {
            showMenuFor(
                owner = ownerToken,
                onCopyRequested = onCopyRequested,
                onPasteRequested = onPasteRequested,
                onCutRequested = onCutRequested,
                onSelectAllRequested = onSelectAllRequested
            )
        }

        override fun hide() {
            hideFor(ownerToken)
        }
    }

    fun showMenuFor(
        owner: Any,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {
        activeOwner = owner
        menuState = SelectionMenuState(
            visible = true,
            onCopy = onCopyRequested,
            onPaste = onPasteRequested,
            onCut = onCutRequested,
            onSelectAll = onSelectAllRequested
        )
    }

    fun hideFor(owner: Any) {
        if (menuState.visible && activeOwner === owner) {
            activeOwner = null
            menuState = SelectionMenuState(visible = false)
        }
    }

    fun forceHide() {
        activeOwner = null
        if (menuState.visible) {
            menuState = SelectionMenuState(visible = false)
        }
    }

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) {
        showMenuFor(
            owner = rootOwner,
            onCopyRequested = onCopyRequested,
            onPasteRequested = onPasteRequested,
            onCutRequested = onCutRequested,
            onSelectAllRequested = onSelectAllRequested
        )
    }

    override fun hide() {
        hideFor(rootOwner)
    }
}

@Composable
fun FloatingSelectionActionBar(
    menuState: SelectionMenuState,
    onCopyClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onTranslateClicked: () -> Unit,
    onCutClicked: () -> Unit,
    onPasteClicked: () -> Unit,
    onSelectAllClicked: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = menuState.visible,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier.zIndex(100f)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("global_selection_action_bar")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "متن انتخاب شد · کپی / اشتراک / ترجمه آفلاین",
                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                        color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.85f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close selection bar",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (menuState.onCopy != null) {
                        FilledTonalButton(
                            onClick = onCopyClicked,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = VibrantSky,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("selection_copy_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("کپی", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onShareClicked,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = VibrantOrange,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("selection_share_btn")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("اشتراک", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onTranslateClicked,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = VibrantEmerald,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .testTag("selection_translate_btn")
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ترجمه", maxLines = 1)
                        }
                    }

                    if (menuState.onCut != null) {
                        IconButton(onClick = onCutClicked, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.ContentCut, contentDescription = "Cut", modifier = Modifier.size(18.dp))
                        }
                    }
                    if (menuState.onPaste != null) {
                        IconButton(onClick = onPasteClicked, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste", modifier = Modifier.size(18.dp))
                        }
                    }
                    if (menuState.onSelectAll != null) {
                        IconButton(
                            onClick = onSelectAllClicked,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("selection_select_all_btn")
                        ) {
                            Icon(Icons.Rounded.SelectAll, contentDescription = "Select all", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

sealed interface SelectionTranslationState {
    data object Idle : SelectionTranslationState
    data class Showing(
        val selectedText: String,
        val offlineResult: OfflineTranslationResult
    ) : SelectionTranslationState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTranslationSheet(
    state: SelectionTranslationState.Showing,
    onSpeakText: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareText: (String, String) -> Unit,
    onTranslateText: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("selection_translation_sheet")
    ) {
        SelectionAwareSheetContent(
            onCopyText = onCopyText,
            onShareText = onShareText,
            onTranslateText = onTranslateText
        ) {
            SelectableBlock {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header with 100% Offline Badge + TTS button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "ترجمه فوری فارسی",
                                    style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl),
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.OfflineBolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "۱۰۰٪ آفلاین · بدون نیاز به اینترنت",
                                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onSpeakText(state.selectedText) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen to selected text",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Original selected English text
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.selectedText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

            // 1. Offline Exact Match (Word, Term, Collocation, or Full Sentence)
            state.offlineResult.exactMatch?.let { match ->
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "معنی دقیق آفلاین (${match.sourceLabel}):",
                            style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Rtl),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = match.persian,
                            style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // 2. Multi-word Engineering Terms & Collocations Detected inside Selected Text
            if (state.offlineResult.relatedMatches.isNotEmpty()) {
                Text(
                    text = "اصطلاحات و عبارات تخصصی شناسایی‌شده (آفلاین):",
                    style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Rtl),
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.offlineResult.relatedMatches.forEach { m ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = m.english,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = m.persian,
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 3. Complete Ordered Word-by-Word Offline Translation (for multi-word / sentence selections)
            if (state.offlineResult.wordBreakdown.isNotEmpty()) {
                HorizontalDivider()
                Text(
                    text = "ترجمه واژه‌به‌واژه متن انتخاب‌شده (آفلاین):",
                    style = MaterialTheme.typography.labelMedium.copy(textDirection = TextDirection.Rtl),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.offlineResult.wordBreakdown.forEach { wb ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = wb.english,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                                Text(
                                    text = wb.persian,
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Friendly fallback if nothing matched (e.g., pure numbers or custom proper name)
            if (state.offlineResult.exactMatch == null &&
                state.offlineResult.relatedMatches.isEmpty() &&
                state.offlineResult.wordBreakdown.isEmpty()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "این عبارت (مانند عدد یا کد اختصاصی) معادل مستقیم فارسی ندارد. می‌توانید متن را کپی یا با صدای انگلیسی گوش دهید.",
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            // Bottom Copy & Share actions
            Spacer(modifier = Modifier.height(4.dp))
            val combinedShare = buildString {
                append(state.selectedText)
                val exactFa = state.offlineResult.exactMatch?.persian
                if (!exactFa.isNullOrBlank()) {
                    append("\n\nترجمه فارسی:\n")
                    append(exactFa)
                } else if (state.offlineResult.wordBreakdown.isNotEmpty()) {
                    append("\n\nترجمه واژه‌ها:\n")
                    state.offlineResult.wordBreakdown.forEach { wb ->
                        append("• ${wb.english}: ${wb.persian}\n")
                    }
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = { onCopyText("translation", combinedShare) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("کپی متن و ترجمه", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { onShareText("SiteEng Translation", combinedShare) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("اشتراک‌گذاری", maxLines = 1)
                }
            }
        }
            }
        }
    }
}
