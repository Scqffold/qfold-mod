package scqffold.qfoldmod.features.general

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.features.general.mechanics.MuteDuplexArrow
import scqffold.qfoldmod.features.general.mechanics.SwordBlocking
import scqffold.qfoldmod.gui.Category

object GeneralFeatures : FeatureCategory(null) {
    val scope = ConfigManager.runtimeToggles.child("general")

    override val utils = emptyList<Util>()
    override val features = listOf(MuteDuplexArrow, SwordBlocking)

    val category = Category(
        name = "General", features.map { it.setting }
    )
}
