package scqffold.qfoldmod.features.diana

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.api.PriceSyncManager
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.features.diana.data.DianaChatHandler
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.mechanics.MobTracker
import scqffold.qfoldmod.features.diana.mechanics.ProfitTracker
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.features.diana.data.CrownTracker
import scqffold.qfoldmod.features.diana.data.MobDropTracker
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.mechanics.DianaPartyCommands
import scqffold.qfoldmod.features.diana.mechanics.MobKillTime
import scqffold.qfoldmod.gui.Category

object DianaFeatures {
    private val logger = LoggerFactory.getLogger("qfold-diana")
    private var isEnabled = false

    val scope = ConfigManager.runtimeToggles.child("diana")

    val category: Category by lazy {
        Category(
            "Diana", listOf(
                DianaTrackerState.feature,
                DianaPartyCommands.feature,
                BurrowSpeedFeature.feature,
                MobKillTime.feature
            )
        )
    }

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Diana features...")

        HypixelPartyUtils.registerHandler(DianaPartyCommands)

        DianaChatHandler.init()
        ProfitData.load()
        MobData.load()
        DianaPartyCommands.init()
        CrownTracker.init()
        MobDropTracker.init()
        MobKillTime.init()
        PriceSyncManager.startSyncLoop()

        BurrowSpeedFeature.init()

        ProfitTracker.init()
        MobTracker.init()

        isEnabled = true
    }

    fun disable() {
        if (!isEnabled) return
        logger.info("Disabling Diana features...")
        isEnabled = false
    }
}