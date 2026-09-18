package scqffold.qfoldmod.features.master

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.MainFeature

object MasterFeatures {
    val dianaScope = ConfigManager.masterToggles.child("diana")
    val dungeonsScope = ConfigManager.masterToggles.child("dungeons")
    val foragingScope = ConfigManager.masterToggles.child("foraging")
    val safariScope = ConfigManager.masterToggles.child("safari")

    val dianaFeature = MainFeature("Diana", "Enables all Diana features. Takes effect on next launch.", dianaScope, default = true)
    val dungeonsFeature = MainFeature("Dungeons", "Enables all Dungeons features. Takes effect on next launch.", dungeonsScope, default = true)
    val foragingFeature = MainFeature("Foraging", "Enables all Foraging features. Takes effect on next launch.", foragingScope, default = true)
    val safariFeature = MainFeature("Safari", "Enables all Safari features. Takes effect on next launch.", safariScope, default = true)

    val category = Category("Master", listOf(dianaFeature, dungeonsFeature, foragingFeature, safariFeature))
}