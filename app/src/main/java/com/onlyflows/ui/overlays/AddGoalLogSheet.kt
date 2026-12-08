package com.onlyflows.ui.overlays

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalLogSheet(
    onConfirm: (label: String, note: String, tags: List<String>, amount: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var label    by remember { mutableStateOf("") }
    var note     by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("") }
    var amount   by remember { mutableStateOf(1) }

    ModalBottomSheet(sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true), onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Log entry", style = MaterialTheme.typography.titleLarge)

            // How much this entry moves the goal forward (books read, km run…)
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Amount", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = { if (amount > 0) amount-- }) { Text("−", style = MaterialTheme.typography.titleLarge) }
                Text("$amount", style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                TextButton(onClick = { amount++ }) { Text("+", style = MaterialTheme.typography.titleLarge) }
            }

            OutlinedTextField(
                value         = label,
                onValueChange = { label = it },
                label         = { Text("Title") },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier      = Modifier.fillMaxWidth().focusRequester(com.onlyflows.ui.components.rememberAutoFocus()),
            )

            OutlinedTextField(
                value         = note,
                onValueChange = { note = it },
                label         = { Text("Note (optional)") },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value         = tagsText,
                onValueChange = { tagsText = it },
                label         = { Text("Tags (comma-separated)") },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    if (label.isNotBlank()) {
                        val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        onConfirm(label.trim(), note.trim(), tags, amount)
                    }
                },
                enabled  = label.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Add")
            }
        }
    }
}
