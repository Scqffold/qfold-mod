package scqffold.qfoldmod.gui

data class FeatureHitbox(
    val feature: Setting,
    val row: Rect,
    val textBox: Rect? = null,
    val resetIcon: Rect? = null,
    val swatch: Rect? = null
) {
    fun textBoxContains(x: Int, y: Int) = textBox?.contains(x, y) == true
}
