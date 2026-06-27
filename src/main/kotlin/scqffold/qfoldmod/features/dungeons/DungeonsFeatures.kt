package scqffold.qfoldmod.features.dungeons

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.features.dungeons.mechanics.RTCADisplay

import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker

object DungeonsFeatures {
    private val logger = LoggerFactory.getLogger("qfold-dungeons")
    private var isEnabled = false

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Dungeons features...")

        DungeonUtils.init()

        LastBreathTracker.init()
        RTCADisplay.register()

        isEnabled = true
    }

    fun disable() {
        if (!isEnabled) return
        logger.info("Disabling Dungeons features...")
        isEnabled = false
    }
}