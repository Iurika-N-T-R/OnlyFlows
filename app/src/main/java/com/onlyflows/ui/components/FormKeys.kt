package com.onlyflows.ui.components

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import kotlinx.coroutines.delay

/** One-line name fields: sentence capitals and a ✓ key that confirms the form. */
val DoneKeyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done)

fun doneActions(onDone: () -> Unit) = KeyboardActions(onDone = { onDone() })

/** Focuses the field it is attached to (via Modifier.focusRequester) as soon as the form opens. */
@Composable
fun rememberAutoFocus(): FocusRequester {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(150) // let the sheet/dialog attach first
        runCatching { focus.requestFocus() }
    }
    return focus
}
