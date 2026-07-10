package scqffold.qfoldmod.hud

open class TrackerLine(
    val id: String,
    val label: String,
    val labelColor: String = "§f",
    val valueColor: String = "§f",
    val getValue: () -> String
) {
    open fun format(): String {
        if (label.isEmpty()) return "$valueColor${getValue()}"
        return "$labelColor$label§7: $valueColor${getValue()}"
    }
}