package scqffold.qfoldmod.features.diana

import scqffold.qfoldmod.api.PriceSyncManager
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.mechanics.CrownTracker
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.gui.BoolFeature
import scqffold.qfoldmod.gui.Category

object DianaFeatures {
    private val logger = LoggerFactory.getLogger("qfold-diana")
    private var isEnabled = false

    val category = Category(
        "Diana", listOf(
            BoolFeature(
                name = "Profit Tracker",
                description = "Tracks Diana session profit",
                contentHeight = 24,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.profitTracker },
                configPath = "runtimeToggles.diana.profitTracker"
            ),
            BoolFeature(
                name = "Mob Tracker",
                description = "Tracks mythological mob kills",
                contentHeight = 24,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.mobTracker },
                configPath = "runtimeToggles.diana.mobTracker"
            ),
            BoolFeature(
                name = "Burrow Speed",
                description = "Shows last burrow to average time comparison",
                contentHeight = 24,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.burrowSpeed },
                configPath = "runtimeToggles.diana.burrowSpeed"
            )
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Diana features...")

        ProfitData.load()
        MobData.load()
        CrownTracker.init()
        PriceSyncManager.startSyncLoop()

        BurrowSpeedFeature.init()
        BurrowSpeedFeature.register()

        isEnabled = true
    }

    fun disable() {
        if (!isEnabled) return
        logger.info("Disabling Diana features...")
        isEnabled = false
    }
}