package scqffold.qfoldmod.features.foraging

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.foraging.mechanics.HideTreeBlocks
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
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
            Contests.feature,
            Render.feature,
            MuteForagingSounds.feature,
            TreeGifts.feature,
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Foraging features...")

        Contests.init()
        Render.init()
        MuteForagingSounds.init()
        TreeGifts.init()

        isEnabled = true
    }
}