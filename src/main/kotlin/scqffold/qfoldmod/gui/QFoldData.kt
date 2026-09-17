package scqffold.qfoldmod.gui

import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.hud.TrackerLine

interface Toggleable {
    val value: Boolean
    fun ensureDefault()
}

sealed class Feature {
    abstract val name: String
    abstract val description: String
    abstract val contentHeight: Int
    abstract val dropdown: List<Feature>
    abstract var expanded: Boolean
}

data class MainFeature(
    override val name: String,
    override val description: String,
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature(), Toggleable {
    override val contentHeight: Int get() = FEATURE_HEIGHT
    override val value: Boolean get() = scope.getBoolean(key, default)
    fun toggle(newValue: Boolean) = scope.setBoolean(key, newValue)
    override fun ensureDefault() = scope.ensureBoolean(key, default)

}

data class BoolSubfeature(
    override val name: String,
    override val description: String,
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature(), Toggleable {
    override val contentHeight: Int get() = FEATURE_HEIGHT_SUB
    override val value: Boolean get() = scope.getBoolean(key, default)
    fun toggle(newValue: Boolean) = scope.setBoolean(key, newValue)
    override fun ensureDefault() = scope.ensureBoolean(key, default)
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