package scqffold.qfoldmod.features.master

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.gui.BoolFeature
import scqffold.qfoldmod.gui.Category

object MasterFeatures {
    val dianaScope = ConfigManager.masterToggles.child("diana")
    val dungeonsScope = ConfigManager.masterToggles.child("dungeons")
    val foragingScope = ConfigManager.masterToggles.child("foraging")

    val dianaFeature = BoolFeature("Diana", "Enables all Diana features. Takes effect on next launch.", dianaScope, default = true)
    val dungeonsFeature = BoolFeature("Dungeons", "Enables all Dungeons features. Takes effect on next launch.", dungeonsScope, default = true)
    val foragingFeature = BoolFeature("Foraging", "Enables all Foraging features. Takes effect on next launch.", foragingScope, default = true)

    val category = Category("Master", listOf(dianaFeature, dungeonsFeature, foragingFeature))
}