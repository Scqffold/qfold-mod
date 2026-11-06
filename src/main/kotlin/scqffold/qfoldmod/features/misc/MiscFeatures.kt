package scqffold.qfoldmod.features.misc

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack
import scqffold.qfoldmod.features.misc.mechanics.TempPartyCommands
import scqffold.qfoldmod.gui.Category

object MiscFeatures {
    private val logger = LoggerFactory.getLogger("qfold-misc")
    private var isEnabled = false

    val scope = ConfigManager.runtimeToggles.child("misc")

    val category = Category(
        name = "Misc", listOf(
            ResourcePack.feature
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Miscellaneous features...")

        HypixelPartyUtils.registerHandler(TempPartyCommands)

        isEnabled = true
    }
}