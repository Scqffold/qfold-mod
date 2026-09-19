package scqffold.qfoldmod.gui.textedit

import scqffold.qfoldmod.gui.Feature

data class TextFocusState(
    val feature: Feature? = null,
    val buffer: String = "",
    val cursorIndex: Int = 0,
    val selection: IntRange? = null,
    val scrollPx: Int = 0
)