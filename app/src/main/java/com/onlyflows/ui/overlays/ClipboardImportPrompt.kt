package com.onlyflows.ui.overlays

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.animation.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import com.onlyflows.domain.model.ProjectType
import com.onlyflows.domain.model.TaskPriority
import com.onlyflows.domain.smartadd.TaskDraft
import java.time.format.DateTimeFormatter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.onlyflows.data.smartadd.ClipboardImport
import com.onlyflows.data.smartadd.ContentWriter
import com.onlyflows.data.smartadd.FileImporter
import com.onlyflows.data.smartadd.importFromText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Smart clipboard: an OnlyFlows import in the clipboard opens the preview once, then stays one tap away
 * on a floating "Import" button until imported or until something else is copied.
 * Checked on each focus gain and every 1.5 s while focused (only the clip's timestamp is read then:
 * the content is read once per new clip), so no need to leave and reopen the app.
 */
@Composable
fun ClipboardImportPrompt() {
    val context    = LocalContext.current
    val windowInfo = LocalWindowInfo.current
    var pending    by remember { mutableStateOf<String?>(null) }   // detected import, not yet imported
    var pendingAt  by remember { mutableStateOf(0L) }              // its clip timestamp
    var dialog     by remember { mutableStateOf(false) }

    val prefs = remember { (context.applicationContext as com.onlyflows.OnlyFlowsApp).container.appPreferences }
    LaunchedEffect(windowInfo) {
        snapshotFlow { windowInfo.isWindowFocused }.filter { it }.collect {
            // Android 10/11 refuse the read for a moment after focus gain: first tries come quick.
            var wait = 0L
            while (windowInfo.isWindowFocused && prefs.smartClipboard.first()) {
                delay(wait); wait = if (wait < 600) wait + 300 else 1500
                if (dialog) continue
                val stamp = withContext(Dispatchers.IO) { runCatching { ClipboardImport.stamp(context) }.getOrDefault(0L) }
                if (pending != null && stamp != 0L && stamp != pendingAt) pending = null   // something else copied
                val found = withContext(Dispatchers.IO) { runCatching { ClipboardImport.check(context) }.getOrNull() } ?: continue
                pending = found.text; pendingAt = stamp; dialog = true
            }
        }
    }

    val text = pending ?: return
    Box(Modifier.fillMaxSize().navigationBarsPadding().padding(end = 16.dp, bottom = 84.dp), contentAlignment = Alignment.BottomEnd) {
        AnimatedVisibility(!dialog, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
            // Same size and shape as the + button below it, inverted colours so it reads as secondary.
            FloatingActionButton(
                onClick = { dialog = true },
                containerColor = Color.White,
                contentColor = com.onlyflows.ui.theme.FabBlue,
            ) { Icon(Icons.Outlined.ContentPaste, "Import from clipboard") }
        }
    }
    if (dialog) ImportPreviewDialog(
        text,
        onImported = { pending = null },
        // Answered (import or cancel): never pops up again by itself; the button stays until imported.
        onDismiss = { ClipboardImport.markOffered(context, text); dialog = false },
    )
}

/** Shows what [initialText] would add, lets the text be edited, then imports it on confirmation. */
@Composable
fun ImportPreviewDialog(initialText: String, onDismiss: () -> Unit, onImported: () -> Unit = {}) {
    val context   = LocalContext.current
    val scope     = rememberCoroutineScope()
    var text      by remember { mutableStateOf(initialText) }
    var editing   by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var summary   by remember { mutableStateOf<ContentWriter.Summary?>(null) }
    // Lenient parse, like the import itself: JSON, CSV or plain lines all preview.
    val batch = remember(text) { runCatching { FileImporter.parse(text.trim()) }.getOrNull()?.takeUnless { it.isEmpty } }

    AlertDialog(
        onDismissRequest = { if (!importing) onDismiss() },
        icon  = { Icon(Icons.Outlined.ContentPaste, null) },
        title = { Text(if (summary == null) "Import from clipboard?" else "Import done") },
        text  = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                val done = summary
                when {
                    done != null -> ImportSummaryCard(done)
                    editing -> OutlinedTextField(
                        value = text, onValueChange = { text = it },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        supportingText = { Text(batch?.let { ClipboardImport.Offer(text, it).description } ?: "Nothing to import") },
                    )
                    batch == null -> Text("Nothing to import was found in the clipboard.")
                    else -> {
                        Text(ClipboardImport.Offer(text, batch).description, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        batch.containers.forEach { c ->
                            PreviewCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(when (c.type) { ProjectType.LIST -> Icons.Outlined.Checklist; ProjectType.NOTE -> Icons.AutoMirrored.Outlined.StickyNote2; else -> Icons.Outlined.Folder },
                                        null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(c.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                }
                                c.dueDate?.let { MetaLine("📅 ${it.format(DATE)}") }
                                c.tasks.forEach { TaskPreviewRow(it) }
                                c.notes.forEach { Text("✎ ${it.title}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp)) }
                            }
                        }
                        if (batch.tasks.isNotEmpty()) PreviewCard { batch.tasks.forEach { TaskPreviewRow(it) } }
                        Text("Existing items are completed, never duplicated.", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            if (summary != null) TextButton(onClick = onDismiss) { Text("OK") }
            else TextButton(
                enabled = !importing && batch != null,
                onClick = {
                    importing = true
                    scope.launch { summary = importFromText(context, text); importing = false; onImported() }
                },
            ) { Text(if (importing) "Importing…" else "Import") }
        },
        dismissButton = {
            if (summary == null) Row {
                TextButton(onClick = { editing = !editing }, enabled = !importing) { Text(if (editing) "Preview" else "Edit") }
                TextButton(onClick = onDismiss, enabled = !importing) { Text("Cancel") }
            }
        },
    )
}

private val DATE = DateTimeFormatter.ofPattern("EEE d MMM")

@Composable
private fun PreviewCard(content: @Composable ColumnScope.() -> Unit) = Surface(
    shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
) { Column(Modifier.padding(12.dp), content = content) }

@Composable
private fun MetaLine(text: String) =
    Text(text, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** Priority dot, title, then date · tags · checklist count when present. */
@Composable
private fun TaskPreviewRow(t: TaskDraft) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 6.dp).size(8.dp).background(
            when (t.priority) {
                TaskPriority.HIGH -> Color(0xFFDC3545); TaskPriority.MEDIUM -> Color(0xFFFF8800)
                TaskPriority.LOW -> Color(0xFF4A90D9); TaskPriority.NONE -> MaterialTheme.colorScheme.outline
            }, CircleShape))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(t.title, style = MaterialTheme.typography.bodyMedium)
            if (t.note.isNotBlank()) Text(t.note, style = MaterialTheme.typography.bodySmall, maxLines = 2,
                overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            val meta = listOfNotNull(
                t.dueDate?.let { "📅 ${it.format(DATE)}" + (t.dueTime?.let { tm -> " $tm" } ?: "") },
                t.tagNames.takeIf { it.isNotEmpty() }?.joinToString(" ") { "#$it" },
                t.checklist.size.takeIf { it > 0 }?.let { "☑ $it" },
                "🔁".takeIf { t.recurrence != null },
            )
            if (meta.isNotEmpty()) MetaLine(meta.joinToString("  ·  "))
        }
    }
}
