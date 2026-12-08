package com.onlyflows.ui.overlays

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Test

class ContinueListTest {

    /** Types a newline at the end of [before]. */
    private fun enter(before: String): String {
        val old = TextFieldValue(before, TextRange(before.length))
        val typed = TextFieldValue(before + "\n", TextRange(before.length + 1))
        return continueList(old, typed).text
    }

    @Test fun continuesBullets() = assertEquals("- milk\n- ", enter("- milk"))
    @Test fun continuesTasksUnticked() = assertEquals("- [x] done\n- [ ] ", enter("- [x] done"))
    @Test fun numbersNextItem() = assertEquals("1. one\n2. ", enter("1. one"))
    @Test fun keepsIndent() = assertEquals("  - a\n  - ", enter("  - a"))
    @Test fun emptyItemEndsList() = assertEquals("- a\n", enter("- a\n- "))
    @Test fun plainLineUntouched() = assertEquals("hello\n", enter("hello"))
}
