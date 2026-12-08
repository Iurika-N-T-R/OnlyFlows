package com.onlyflows.ui.overlays

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import com.onlyflows.data.smartadd.ClipboardImport
import com.onlyflows.data.smartadd.ContentWriter
import com.onlyflows.data.smartadd.importFromText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Offers to import an OnlyFlows JSON found in the clipboard each time the app gets focus back. */
@Composable
fun ClipboardImportPrompt() {
    val context    = LocalContext.current
    val windowInfo = LocalWindowInfo.current
    val scope      = rememberCoroutineScope()
    var offer      by remember { mutableStateOf<ClipboardImport.Offer?>(null) }
    var importing  by remember { mutableStateOf(false) }
    var summary    by remember { mutableStateOf<ContentWriter.Summary?>(null) }

    // Android 10+ only lets the focused window read the clipboard: check on each focus gain.
    val prefs = remember { (context.applicationContext as com.onlyflows.OnlyFlowsApp).container.appPreferences }
    LaunchedEffect(windowInfo) {
        snapshotFlow { windowInfo.isWindowFocused }.filter { it }.collect {
            if (offer == null && prefs.smartClipboard.first()) offer = withContext(Dispatchers.IO) { runCatching { ClipboardImport.check(context) }.getOrNull() }
        }
    }

    val current = offer ?: return
    val close = { offer = null; summary = null }
    AlertDialog(
        onDismissRequest = { if (!importing) close() },
        icon  = { Icon(Icons.Outlined.ContentPaste, null) },
        title = { Text(if (summary == null) "Import from clipboard?" else "Import done") },
        text  = {
            Column {
                summary?.let { ImportSummaryCard(it) }
                    ?: Text("You copied an OnlyFlows import: ${current.description}. What already exists is completed, without duplicates.")
            }
        },
        confirmButton = {
            if (summary != null) TextButton(onClick = close) { Text("OK") }
            else TextButton(
                enabled = !importing,
                onClick = {
                    importing = true
                    scope.launch { summary = importFromText(context, current.text); importing = false }
                },
            ) { Text(if (importing) "Importing…" else "Import") }
        },
        dismissButton = {
            if (summary == null) TextButton(onClick = close, enabled = !importing) { Text("Ignore") }
        },
    )
}
