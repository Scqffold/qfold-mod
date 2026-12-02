package scqffold.qfoldmod.features.general

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.general.mechanics.MuteDuplexArrow
import scqffold.qfoldmod.gui.Category

object GeneralFeatures {
    private val logger = LoggerFactory.getLogger("qfold-general")
    private var isEnabled = false

    val scope = ConfigManager.runtimeToggles.child("general")

    val category = Category(
        name = "General", listOf(
            MuteDuplexArrow.feature
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing General features...")

        MuteDuplexArrow.init()

        isEnabled = true
    }
}
