package scqffold.qfoldmod.features.safari

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.core.utils.skyblock.SafariUtils
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.features.safari.mechanics.CooldownNotifier
import scqffold.qfoldmod.features.safari.mechanics.EnterPing
import scqffold.qfoldmod.gui.Category

object SafariFeatures : FeatureCategory(MasterFeatures.safariFeature) {
    val scope = ConfigManager.runtimeToggles.child("safari")

    override val utils = listOf(SafariUtils)
    override val features = listOf(CooldownNotifier, EnterPing)

    val category = Category(
        name = "Safari", features.map { it.setting }
    )
}
