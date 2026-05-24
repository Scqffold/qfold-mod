package scqffold.qfoldmod.features.dungeons

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.features.dungeons.mechanics.RTCADisplay

object DungeonsFeatures {
    private val logger = LoggerFactory.getLogger("qfold-dungeons")
    private var isEnabled = false

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Dungeons features...")

        RTCADisplay.register()

        isEnabled = true
    }

    fun disable() {
        if (!isEnabled) return
        logger.info("Disabling Dungeons features...")
        isEnabled = false
    }
}