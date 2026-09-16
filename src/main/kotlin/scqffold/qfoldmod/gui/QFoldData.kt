package scqffold.qfoldmod.gui

import scqffold.qfoldmod.config.ConfigScope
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
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    val isSubFeature: Boolean = false,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature() {
    override val contentHeight: Int get() = if (isSubFeature) FEATURE_HEIGHT_SUB else FEATURE_HEIGHT

    val value: Boolean get() = scope.getBoolean(key, default)
    fun toggle(newValue: Boolean) = scope.setBoolean(key, newValue)
    fun ensureDefault() = scope.ensureBoolean(key, default)
}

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