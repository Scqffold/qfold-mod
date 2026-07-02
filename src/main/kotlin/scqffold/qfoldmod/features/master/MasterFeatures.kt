package scqffold.qfoldmod.features.master

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.gui.*

object MasterFeatures {
    val category = Category(
        "Master", listOf(
            BoolFeature(
                name = "Diana",
                description = "Enables all Diana features. Takes effect on next launch.",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.masterToggles.diana },
                configPath = "masterToggles.diana"
            ),
            BoolFeature(
                name = "Dungeons",
                description = "Enables all Dungeons features. Takes effect on next launch.",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.masterToggles.dungeons },
                configPath = "masterToggles.dungeons"
            )
        )
    )
}