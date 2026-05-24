package scqffold.qfoldmod.features.diana

import scqffold.qfoldmod.api.PriceSyncManager
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.mechanics.CrownTracker
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature

object DianaFeatures {
    private val logger = LoggerFactory.getLogger("qfold-diana")
    private var isEnabled = false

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