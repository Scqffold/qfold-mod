package scqffold.qfoldmod.gui.textedit

import scqffold.qfoldmod.gui.Setting

data class TextFocusState(
    val feature: Setting? = null,
    val buffer: String = "",
    val cursorIndex: Int = 0,
    val selection: IntRange? = null,
    val scrollPx: Int = 0
)