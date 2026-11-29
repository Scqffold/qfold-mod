package scqffold.qfoldmod.features.dungeons

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.mechanics.CrystalSpawnTimer
import scqffold.qfoldmod.features.dungeons.mechanics.ExplosiveShot
import scqffold.qfoldmod.features.dungeons.mechanics.I4IncompleteWarning
import scqffold.qfoldmod.features.dungeons.mechanics.I4Timer
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker
import scqffold.qfoldmod.features.dungeons.mechanics.RTCADisplay
import scqffold.qfoldmod.features.dungeons.mechanics.SSTimer
import scqffold.qfoldmod.features.dungeons.mechanics.ShowExtraStats
import scqffold.qfoldmod.features.dungeons.mechanics.TerminalTitleFilter
import scqffold.qfoldmod.gui.Category

object DungeonsFeatures {
    private val logger = LoggerFactory.getLogger("qfold-dungeons")
    private var isEnabled = false

    val scope = ConfigManager.runtimeToggles.child("dungeons")

    val category: Category by lazy {
        Category(
            "Dungeons", listOf(
                CrystalSpawnTimer.feature,
                LastBreathTracker.feature,
                RTCADisplay.feature,
                TerminalTitleFilter.feature,
                SSTimer.feature,
                I4Timer.feature,
                I4IncompleteWarning.feature,
                ExplosiveShot.feature,
                ShowExtraStats.feature
            )
        )
    }

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Dungeons features...")

        DungeonUtils.init()
        Phase3Utils.init()
        CrystalSpawnTimer.init()
        ExplosiveShot.init()
        I4IncompleteWarning.init()
        I4Timer.init()
        LastBreathTracker.init()
        RTCADisplay.init()
        RTCADisplay.register()
        SSTimer.init()
        ShowExtraStats.init()

        isEnabled = true
    }
}