package scqffold.qfoldmod.features.foraging

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.foraging.mechanics.HideTreeBlocks
import scqffold.qfoldmod.features.foraging.mechanics.miria.MiriaContest
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.features.foraging.mechanics.MuteForagingSounds
import scqffold.qfoldmod.features.foraging.mechanics.TreeGifts
import scqffold.qfoldmod.gui.Category

object ForagingFeatures {
    private val logger = LoggerFactory.getLogger("qfold-foraging")
    private var isEnabled = false

    val scope = ConfigManager.runtimeToggles.child("foraging")

    val category = Category(
        name = "Foraging", listOf(
            HideTreeBlocks.feature,
            MiriaContest.feature,
            Render.feature,
            MuteForagingSounds.feature,
            TreeGifts.feature,
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Foraging features...")

        MiriaContest.init()
        Render.init()
        TreeGifts.init()

        isEnabled = true
    }
}