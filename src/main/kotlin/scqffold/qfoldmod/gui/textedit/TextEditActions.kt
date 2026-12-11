package scqffold.qfoldmod.gui.textedit

import com.mojang.blaze3d.platform.InputConstants

object TextEditActions {

    private fun isWordChar(c: Char) = c.isLetterOrDigit() || c == '_'

    fun wordBoundaryLeft(text: String, from: Int): Int {
        var i = from
        while (i > 0 && !isWordChar(text[i - 1])) i--
        while (i > 0 && isWordChar(text[i - 1])) i--
        return i
    }

    fun wordBoundaryRight(text: String, from: Int): Int {
        var i = from
        while (i < text.length && !isWordChar(text[i])) i++
        while (i < text.length && isWordChar(text[i])) i++
        return i
    }

    fun insertChars(state: TextEditState, chars: String, maxLength: Int): TextEditState {
        val (start, end) = state.deletionRangeOrCursor()
        val replaced = state.text.substring(0, start) + chars + state.text.substring(end)
        if (replaced.length > maxLength) return state
        return TextEditState(text = replaced, cursor = start + chars.length, selectionAnchor = null)
    }

    private fun deleteRange(state: TextEditState, start: Int, end: Int): TextEditState {
        val newText = state.text.substring(0, start) + state.text.substring(end)
        return TextEditState(text = newText, cursor = start, selectionAnchor = null)
    }

    fun deleteSelectionOrBackspace(state: TextEditState): TextEditState {
        state.selectionRange?.let { return deleteRange(state, it.first, it.last + 1) }
        if (state.cursor == 0) return state
        return deleteRange(state, state.cursor - 1, state.cursor)
    }

    fun deleteSelectionOrForwardDelete(state: TextEditState): TextEditState {
        state.selectionRange?.let { return deleteRange(state, it.first, it.last + 1) }
        if (state.cursor >= state.text.length) return state
        return deleteRange(state, state.cursor, state.cursor + 1)
    }

    fun deleteWordLeft(state: TextEditState): TextEditState {
        state.selectionRange?.let { return deleteRange(state, it.first, it.last + 1) }
        return deleteRange(state, wordBoundaryLeft(state.text, state.cursor), state.cursor)
    }

    fun deleteWordRight(state: TextEditState): TextEditState {
        state.selectionRange?.let { return deleteRange(state, it.first, it.last + 1) }
        return deleteRange(state, state.cursor, wordBoundaryRight(state.text, state.cursor))
    }

    fun selectAll(state: TextEditState): TextEditState =
        state.copy(cursor = state.text.length, selectionAnchor = 0)

    /** Non-character key shortcuts. Returns null if [keyCode] isn't handled, so the caller can fall through. */
    fun handleKeyPress(state: TextEditState, keyCode: Int, ctrl: Boolean, shift: Boolean): TextEditState? = when (keyCode) {
        InputConstants.KEYCODE_LEFT -> state.withCursor(
            if (ctrl) wordBoundaryLeft(state.text, state.cursor) else state.cursor - 1, extendSelection = shift
        )
        InputConstants.KEYCODE_RIGHT -> state.withCursor(
            if (ctrl) wordBoundaryRight(state.text, state.cursor) else state.cursor + 1, extendSelection = shift
        )
        InputConstants.KEYCODE_HOME -> state.withCursor(0, extendSelection = shift)
        InputConstants.KEYCODE_END -> state.withCursor(state.text.length, extendSelection = shift)
        InputConstants.KEYCODE_BACKSPACE -> if (ctrl) deleteWordLeft(state) else deleteSelectionOrBackspace(state)
        InputConstants.KEYCODE_DELETE -> if (ctrl) deleteWordRight(state) else deleteSelectionOrForwardDelete(state)
        InputConstants.KEYCODE_A -> if (ctrl) selectAll(state) else null
        else -> null
    }
}