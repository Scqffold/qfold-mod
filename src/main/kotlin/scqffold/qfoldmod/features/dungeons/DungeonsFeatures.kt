package scqffold.qfoldmod.features.dungeons

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.data.ClassXpTracker
import scqffold.qfoldmod.features.dungeons.mechanics.CrystalSpawnTimer
import scqffold.qfoldmod.features.dungeons.mechanics.EndOfRun
import scqffold.qfoldmod.features.dungeons.mechanics.ExplosiveShot
import scqffold.qfoldmod.features.dungeons.mechanics.HighlightItemDrops
import scqffold.qfoldmod.features.dungeons.mechanics.I4IncompleteWarning
import scqffold.qfoldmod.features.dungeons.mechanics.I4Timer
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker
import scqffold.qfoldmod.features.dungeons.mechanics.RTCADisplay
import scqffold.qfoldmod.features.dungeons.mechanics.SSTimer
import scqffold.qfoldmod.features.dungeons.mechanics.ShowBatHitboxes
import scqffold.qfoldmod.features.dungeons.mechanics.ShowLeverHitboxes
import scqffold.qfoldmod.features.dungeons.mechanics.ShowTerminalHitboxes
import scqffold.qfoldmod.features.dungeons.mechanics.TerminalTitleFilter
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.Setting
import scqffold.qfoldmod.gui.SubSetting

object DungeonsFeatures : FeatureCategory(MasterFeatures.dungeonsFeature) {
    val scope = ConfigManager.runtimeToggles.child("dungeons")

    override val utils = listOf(DungeonUtils, Phase3Utils, ClassXpTracker)
    override val features = listOf(
        RTCADisplay,
        CrystalSpawnTimer,
        ExplosiveShot,
        LastBreathTracker,
        ShowLeverHitboxes,
        ShowBatHitboxes,
        HighlightItemDrops,
        // Phase 3 ---------
        SSTimer,
        I4Timer,
        I4IncompleteWarning,
        TerminalTitleFilter,
        ShowTerminalHitboxes,
        // -----------------
        EndOfRun
    )

    private val phase3Features = listOf(SSTimer, I4Timer, I4IncompleteWarning, TerminalTitleFilter, ShowTerminalHitboxes)

    val category: Category by lazy {
        val phase3 = SubSetting(name = "Phase 3", dropdown = phase3Features.map { it.setting })
        val settings = mutableListOf<Setting>()
        for (feature in features) {
            when {
                feature !in phase3Features -> settings += feature.setting
                phase3 !in settings -> settings += phase3
            }
        }
        Category("Dungeons", settings)
    }
}
