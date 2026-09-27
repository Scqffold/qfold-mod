package scqffold.qfoldmod.gui

data class FeatureHitbox(
    val feature: Feature,
    val rowX1: Int, val rowY1: Int, val rowX2: Int, val rowY2: Int,
    val toggleX: Int, val toggleY: Int, val toggleRadius: Int,
    val indentLevel: Int,
    val textBoxX1: Int? = null,
    val textBoxX2: Int? = null,
    val textBoxContentX1: Int? = null,
    val resetIconX1: Int? = null,
    val resetIconX2: Int? = null
)