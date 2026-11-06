package scqffold.qfoldmod.features.safari

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.safari.mechanics.CooldownNotifier
import scqffold.qfoldmod.features.safari.mechanics.EnterPing
import scqffold.qfoldmod.gui.Category

object SafariFeatures {
    private val logger = LoggerFactory.getLogger("qfold-safari")
    private var isEnabled = false

    val scope = ConfigManager.runtimeToggles.child("dungeons")

    val category = Category(
        name = "Safari", listOf(
            CooldownNotifier.feature,
            EnterPing.feature
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Safari features...")

        CooldownNotifier.init()
        EnterPing.init()

        isEnabled = true
    }
}