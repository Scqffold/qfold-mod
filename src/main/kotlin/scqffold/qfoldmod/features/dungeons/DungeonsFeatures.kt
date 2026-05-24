package scqffold.qfoldmod.features.dungeons

import org.slf4j.LoggerFactory

object DungeonsFeatures {
    private val logger = LoggerFactory.getLogger("qfold-dungeons")
    private var isEnabled = false

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Dungeons features...")

        // Features TBD

        isEnabled = true
    }

    fun disable() {
        if (!isEnabled) return
        logger.info("Disabling Dungeons features...")
        isEnabled = false
    }
}