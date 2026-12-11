package scqffold.qfoldmod.gui

import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.hud.TrackerLine

sealed class Setting {
    abstract val name: String
    abstract val description: String
    abstract val contentHeight: Int
    abstract val dropdown: List<Setting>
    abstract var expanded: Boolean
}

interface Toggleable {
    val value: Boolean
    fun onChange(listener: () -> Unit): Subscription
    fun toggle(newValue: Boolean)
    fun ensureDefault()
}

data class MainSetting(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : Setting(), Toggleable {
    override val contentHeight: Int get() = FEATURE_HEIGHT
    override val value: Boolean get() = scope.get(key, default)
    override fun onChange(listener: () -> Unit): Subscription = scope.onChange { if (it == key) listener() }
    override fun toggle(newValue: Boolean) = scope.set(key, newValue)
    override fun ensureDefault() = scope.ensure(key, default)
}

open class SubSetting(
    override val name: String,
    override val description: String = "",
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : Setting() {
    override val contentHeight: Int get() = FEATURE_HEIGHT_SUB
}

data class BoolSetting(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "enabled",
    val default: Boolean = false,
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : SubSetting(name, description, dropdown, expanded), Toggleable {
    override val value: Boolean get() = scope.get(key, default)
    override fun onChange(listener: () -> Unit): Subscription = scope.onChange { if (it == key) listener() }
    override fun toggle(newValue: Boolean) = scope.set(key, newValue)
    override fun ensureDefault() = scope.ensure(key, default)
}

open class TextSetting(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "value",
    val default: String = "",
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : SubSetting(name, description, dropdown, expanded) {
    open var value: String
        get() = scope.get(key, default)
        internal set(v) { scope.set(key, v) }

    internal fun ensureDefault() = scope.ensure(key, default)
    internal open fun resetToDefault() { value = default }

    open val charFilter: Regex = TEXT_CHAR_REGEX
    open fun isCharAllowed(s: String): Boolean = charFilter.matches(s)

    internal open val maxLength: Int get() = 24
    internal open fun normalizeTyped(s: String): String = s
    internal open fun editText(): String = TextFormatUtils.sectionToAmpersand(value)
    internal open fun commitEdit(text: String) { value = TextFormatUtils.ampersandToSection(text) }
}

/** RGB color stored as an uppercase "RRGGBB" string. Invalid stored values read as [default]. */
class ColorSetting(
    name: String,
    description: String = "",
    scope: ConfigScope,
    key: String = "color",
    default: String,
    dropdown: List<Setting> = emptyList(),
    expanded: Boolean = false
) : TextSetting(name, description, scope, key, default, dropdown, expanded) {
    init {
        require(HEX_COLOR_REGEX.matches(default)) { "ColorSetting default must be uppercase RRGGBB: $default" }
    }

    var pickerOpen: Boolean = false

    /** Color shown while dragging in the picker; committed on mouse release. */
    internal var preview: String? = null
    /** Last picker position and the color it produced, so the cursor stays where it was clicked. */
    internal var pickU = 0.0
    internal var pickV = 0.0
    internal var pickHex: String? = null

    override val charFilter: Regex = HEX_CHAR_REGEX
    override val maxLength: Int get() = 6

    override var value: String
        get() = normalize(super.value) ?: default
        set(v) { normalize(v)?.let { super.value = it } }

    val rgb: Int get() = value.toInt(16)

    internal val displayHex: String get() = preview ?: value

    override fun normalizeTyped(s: String): String = s.uppercase()
    override fun editText(): String = value
    override fun commitEdit(text: String) { value = text }

    companion object {
        fun normalize(raw: String): String? =
            raw.trim().removePrefix("#").uppercase().takeIf { HEX_COLOR_REGEX.matches(it) }
    }
}

class NumberSetting(
    name: String,
    description: String = "",
    scope: ConfigScope,
    key: String = "value",
    default: String = "",
    dropdown: List<Setting> = emptyList(),
    expanded: Boolean = false
) : TextSetting(name, description, scope, key, default, dropdown, expanded) {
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
private val HEX_CHAR_REGEX = Regex("[0-9A-Fa-f]")
private val HEX_COLOR_REGEX = Regex("[0-9A-F]{6}")

open class DropdownSetting(
    override val name: String,
    override val description: String = "",
    val scope: ConfigScope,
    val key: String = "value",
    val options: List<String>,
    val default: String = options.first(),
    val boxWidth: Int? = null,
    val fitWidthToOptions: Boolean = false,
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : SubSetting(name, description, dropdown, expanded) {
    var optionsOpen: Boolean = false

    val width: Int
        get() = boxWidth ?: if (fitWidthToOptions) {
            options.maxOf { HudTextRendererUtils.textRenderer.width(it) } + TEXTBOX_TEXT_PADDING * 2
        } else TEXTBOX_WIDTH

    open var value: String
        get() = scope.get(key, default)
        internal set(v) { scope.set(key, v) }

    internal fun ensureDefault() = scope.ensure(key, default)
}

data class TrackerHeaderSetting(
    override val name: String,
    override val description: String = "",
    override val contentHeight: Int,
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : Setting()

data class TrackerLineSetting(
    val lineId: String,
    val trackerLine: TrackerLine,
    override val description: String = "",
    override val contentHeight: Int,
    val isHidden: () -> Boolean,
    val onToggle: () -> Unit,
    override val dropdown: List<Setting> = emptyList(),
    override var expanded: Boolean = false
) : Setting() {
    override val name: String get() = trackerLine.format()
}

data class Category(
    val name: String,
    val features: List<Setting>
)