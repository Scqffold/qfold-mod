package scqffold.qfoldmod.gui

data class QFoldLayout(
    val splitX: Int,
    val splitY: Int,
    val width: Int,
    val height: Int
) {
    fun featuresTop(bannerOffset: Int) = splitY + 1 + bannerOffset
}
