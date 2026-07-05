package scqffold.qfoldmod.features.diana

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.api.PriceSyncManager
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.DianaConfig
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.features.diana.mechanics.CrownTracker
import scqffold.qfoldmod.gui.BoolFeature
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.FEATURE_HEIGHT

object DianaFeatures {
    private val logger = LoggerFactory.getLogger("qfold-diana")
    private var isEnabled = false

    val category = Category(
        "Diana", listOf(
            BoolFeature(
                name = "Trackers",
                description = "Enable Diana trackers",
                contentHeight = FEATURE_HEIGHT,
                getter = { DianaConfig.currentConfig.trackers },
                configPath = "trackers",
                writer = { path, value -> DianaConfig.setConfigValue(path, value) }
            ),
            BoolFeature(
                name = "Show Profit Tracker",
                description = "Tracks Diana session profit",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.profitTracker },
                configPath = "runtimeToggles.diana.profitTracker"
            ),
            BoolFeature(
                name = "Show Mob Tracker",
                description = "Tracks mythological mob kills",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.mobTracker },
                configPath = "runtimeToggles.diana.mobTracker"
            ),
            BoolFeature(
                name = "Burrow Speed",
                description = "Shows last burrow to average time comparison",
                contentHeight = FEATURE_HEIGHT,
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