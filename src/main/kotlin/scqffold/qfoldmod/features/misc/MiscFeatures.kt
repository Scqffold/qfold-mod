package scqffold.qfoldmod.features.misc

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack
import scqffold.qfoldmod.gui.Category

object MiscFeatures : FeatureCategory(null) {
    val scope = ConfigManager.runtimeToggles.child("misc")

    override val utils = emptyList<Util>()
    override val features = listOf(ResourcePack)

    val category = Category(
        name = "Misc", features.map { it.setting }
    )
}
