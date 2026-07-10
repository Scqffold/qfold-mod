package scqffold.qfoldmod.gui

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.hud.TrackerLine

sealed class Feature {
    abstract val name: String
    abstract val description: String
    abstract val contentHeight: Int
    abstract val dropdown: List<Feature>
    abstract var expanded: Boolean
}

data class BoolFeature(
    override val name: String,
    override val description: String,
    override val contentHeight: Int,
    val getter: () -> Boolean,
    val configPath: String,
    val writer: (String, Boolean) -> Unit = { path, value -> ConfigManager.setConfigValue(path, value) },
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature()

data class TrackerHeaderFeature(
    override val name: String,
    override val description: String = "",
    override val contentHeight: Int,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature()

data class TrackerLineFeature(
    val lineId: String,
    val trackerLine: TrackerLine,
    override val description: String = "",
    override val contentHeight: Int,
    val isHidden: () -> Boolean,
    val onToggle: () -> Unit,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature() {
    override val name: String get() = trackerLine.format()
}

data class Category(
    val name: String,
    val features: List<Feature>
)