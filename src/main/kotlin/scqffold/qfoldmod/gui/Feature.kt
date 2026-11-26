package scqffold.qfoldmod.gui

import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.hud.TrackerLine

sealed class Feature {
    abstract val name: String
    abstract val description: String
    abstract val contentHeight: Int
    abstract val dropdown: List<Feature>
    abstract var expanded: Boolean
}

interface Toggleable {
    val value: Boolean
    fun toggle(newValue: Boolean)
    fun ensureDefault()
}

data class MainFeature(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature(), Toggleable {
    override val contentHeight: Int get() = FEATURE_HEIGHT
    override val value: Boolean get() = scope.getValue(key, default)
    override fun toggle(newValue: Boolean) = scope.setValue(key, newValue)
    override fun ensureDefault() = scope.ensureValue(key, default)
}

open class Subfeature(
    override val name: String,
    override val description: String = "",
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Feature() {
    override val contentHeight: Int get() = FEATURE_HEIGHT_SUB
}

data class HeaderSubfeature(
    override val name: String,
    override val description: String = "",
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Subfeature(name, description, dropdown, expanded)

data class BoolSubfeature(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Subfeature(name, description, dropdown, expanded), Toggleable {
    override val value: Boolean get() = scope.getValue(key, default)
    override fun toggle(newValue: Boolean) = scope.setValue(key, newValue)
    override fun ensureDefault() = scope.ensureValue(key, default)
}

open class TextSubfeature(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "value",
    val default: String = "",
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Subfeature(name, description, dropdown, expanded) {
    open var value: String
        get() = scope.getValue(key, default)
        set(v) { scope.setValue(key, v) }

    fun ensureDefault() = scope.ensureValue(key, default)
    open fun resetToDefault() { value = default }

    open val charFilter: Regex = TEXT_CHAR_REGEX
    open fun isCharAllowed(s: String): Boolean = charFilter.matches(s)
}

class NumberSubfeature(
    name: String,
    description: String = "",
    scope: ConfigScope,
    key: String = "value",
    default: String = "",
    dropdown: List<Feature> = emptyList(),
    expanded: Boolean = false
) : TextSubfeature(name, description, scope, key, default, dropdown, expanded) {
    override val charFilter: Regex = NUMBER_CHAR_REGEX

    override var value: String
        get() = super.value
        set(v) { super.value = stripLeadingZeros(v) }
}

private fun stripLeadingZeros(raw: String): String {
    if (raw.isEmpty()) return raw
    val trimmed = raw.trimStart('0')
    return trimmed.ifEmpty { "0" }
}

private val TEXT_CHAR_REGEX = Regex("[A-Za-z0-9_ .,!?'-]")
private val NUMBER_CHAR_REGEX = Regex("[0-9]")

open class DropdownSubfeature(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "value",
    val options: List<String>,
    val default: String = options.first(),
    val boxWidth: Int? = null,
    val fitWidthToOptions: Boolean = false,
    override val dropdown: List<Feature> = emptyList(),
    override var expanded: Boolean = false
) : Subfeature(name, description, dropdown, expanded) {
    var optionsOpen: Boolean = false

    val width: Int
        get() = boxWidth ?: if (fitWidthToOptions) {
            options.maxOf { HudTextRendererUtils.textRenderer.width(it) } + TEXTBOX_TEXT_PADDING * 2
        } else TEXTBOX_WIDTH

    open var value: String
        get() = scope.getValue(key, default)
        set(v) { scope.setValue(key, v) }

    fun ensureDefault() = scope.ensureValue(key, default)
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