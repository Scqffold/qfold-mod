package scqffold.qfoldmod.features.dungeons

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.mechanics.CrystalSpawnTimer
import scqffold.qfoldmod.features.dungeons.mechanics.ExplosiveShot
import scqffold.qfoldmod.features.dungeons.mechanics.HighlightItemDrops
import scqffold.qfoldmod.features.dungeons.mechanics.I4IncompleteWarning
import scqffold.qfoldmod.features.dungeons.mechanics.I4Timer
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker
import scqffold.qfoldmod.features.dungeons.mechanics.RTCADisplay
import scqffold.qfoldmod.features.dungeons.mechanics.SSTimer
import scqffold.qfoldmod.features.dungeons.mechanics.ShowExtraStats
import scqffold.qfoldmod.features.dungeons.mechanics.ShowLeverHitboxes
import scqffold.qfoldmod.features.dungeons.mechanics.ShowTerminalHitboxes
import scqffold.qfoldmod.features.dungeons.mechanics.TerminalTitleFilter
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.gui.Category

object DungeonsFeatures : FeatureCategory(MasterFeatures.dungeonsFeature) {
    val scope = ConfigManager.runtimeToggles.child("dungeons")

    override val utils = listOf(DungeonUtils, Phase3Utils)
    override val features = listOf(
        CrystalSpawnTimer,
        LastBreathTracker,
        RTCADisplay,
        TerminalTitleFilter,
        SSTimer,
        I4Timer,
        I4IncompleteWarning,
        ExplosiveShot,
        ShowExtraStats,
        HighlightItemDrops,
        ShowTerminalHitboxes,
        ShowLeverHitboxes
    )

    val category: Category by lazy {
        Category("Dungeons", features.map { it.setting })
    }
}
