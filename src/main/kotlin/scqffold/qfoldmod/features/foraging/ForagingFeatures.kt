package scqffold.qfoldmod.features.foraging

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.foraging.mechanics.MiriaContest
import scqffold.qfoldmod.gui.BoolFeature
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.FEATURE_HEIGHT

object ForagingFeatures {
    private val logger = LoggerFactory.getLogger("qfold-foraging")
    private var isEnabled = false

    val category = Category(
        "Foraging", listOf(
            BoolFeature(
                name = "Miria Contest",
                description = "Various features for Miria's contests",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.foraging.miriaContest },
                configPath = "runtimeToggles.foraging.miriaContest"
            )
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Foraging features...")

        MiriaContest.init()

        isEnabled = true
    }
}