package scqffold.qfoldmod.features.foraging

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.core.utils.skyblock.ForagingContestUtils
import scqffold.qfoldmod.core.utils.skyblock.ForagingUtils
import scqffold.qfoldmod.features.foraging.mechanics.HideTreeBlocks
import scqffold.qfoldmod.features.foraging.mechanics.MuteForagingSounds
import scqffold.qfoldmod.features.foraging.mechanics.TreeGifts
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.gui.Category

object ForagingFeatures : FeatureCategory(MasterFeatures.foragingFeature) {
    val scope = ConfigManager.runtimeToggles.child("foraging")

    override val utils = listOf(ForagingUtils, ForagingContestUtils)
    override val features = listOf(
        HideTreeBlocks,
        Contests,
        Render,
        MuteForagingSounds,
        TreeGifts,
    )

    val category = Category(
        name = "Foraging", features.map { it.setting }
    )
}
