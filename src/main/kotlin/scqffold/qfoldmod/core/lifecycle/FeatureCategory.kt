package scqffold.qfoldmod.core.lifecycle

import scqffold.qfoldmod.gui.MainSetting

abstract class FeatureCategory(val master: MainSetting?) {
    abstract val utils: List<Util>
    abstract val features: List<Feature>

    var enabled: Boolean = false
        private set

    val masterOn: Boolean get() = master?.value ?: true

    fun enable() {
        if (enabled) return
        enabled = true
        utils.forEach { it.start() }
        features.forEach { if (it.setting.value) it.start() }
    }

    fun disable() {
        if (!enabled) return
        enabled = false
        features.asReversed().forEach { it.stop() }
        utils.asReversed().forEach { it.stop() }
    }

    fun onFeatureToggled(feature: Feature) {
        if (!enabled || !masterOn) return
        if (feature.setting.value) feature.start() else feature.stop()
    }
}
