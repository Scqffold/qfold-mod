package scqffold.qfoldmod.gui

data class Feature(
    val name: String,
    val description: String,
    val contentHeight: Int,
    val dropdown: List<Feature> = emptyList(),
    var expanded: Boolean = false
) {
    fun totalHeight(padding: Int): Int {
        val childHeight = if (expanded) dropdown.sumOf { it.totalHeight(padding) } else 0
        return contentHeight + padding + childHeight
    }
}

data class Category(
    val name: String,
    val features: List<Feature>
)