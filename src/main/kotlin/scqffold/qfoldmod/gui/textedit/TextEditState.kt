package scqffold.qfoldmod.gui.textedit

data class TextEditState(
    val text: String = "",
    val cursor: Int = 0,
    val selectionAnchor: Int? = null
) {
    val selectionRange: IntRange?
        get() {
            val anchor = selectionAnchor ?: return null
            if (anchor == cursor) return null
            return if (anchor < cursor) anchor until cursor else cursor until anchor
        }

    fun deletionRangeOrCursor(): Pair<Int, Int> {
        val range = selectionRange
        return if (range != null) range.first to (range.last + 1) else cursor to cursor
    }

    fun withCursor(newCursor: Int, extendSelection: Boolean): TextEditState {
        val clamped = newCursor.coerceIn(0, text.length)
        val anchor = if (extendSelection) (selectionAnchor ?: cursor) else null
        return copy(cursor = clamped, selectionAnchor = anchor)
    }
}