package scqffold.qfoldmod.features.diana

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.features.diana.data.CrownTracker
import scqffold.qfoldmod.features.diana.data.DianaChatHandler
import scqffold.qfoldmod.features.diana.data.PriceSyncManager
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.features.diana.mechanics.DianaPartyCommands
import scqffold.qfoldmod.features.diana.mechanics.MobKillTime
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.gui.Category

object DianaFeatures : FeatureCategory(MasterFeatures.dianaFeature) {
    val logger = LoggerFactory.getLogger("qfold-diana")

    val scope = ConfigManager.runtimeToggles.child("diana")

    override val utils = listOf(DianaChatHandler, CrownTracker, PriceSyncManager)
    override val features = listOf(
        DianaTrackerState,
        DianaPartyCommands,
        BurrowSpeedFeature,
        MobKillTime
    )

    val category: Category by lazy {
        Category("Diana", features.map { it.setting })
    }
}
