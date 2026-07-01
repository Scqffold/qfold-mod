package scqffold.qfoldmod.gui

data class Feature(
    val name: String,
    val description: String,
    val contentHeight: Int,
    val dropdown: List<Feature> = emptyList(),
    var expanded: Boolean = false,
    var enabled: Boolean = false
)

data class Category(
    val name: String,
    val features: List<Feature>
)