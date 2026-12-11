package scqffold.qfoldmod.features.master

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.MainSetting

object MasterFeatures {
    val dianaScope = ConfigManager.masterToggles.child("diana")
    val dungeonsScope = ConfigManager.masterToggles.child("dungeons")
    val foragingScope = ConfigManager.masterToggles.child("foraging")
    val safariScope = ConfigManager.masterToggles.child("safari")

    val dianaFeature = MainSetting("Diana", "Enables all Diana features.", dianaScope, default = true)
    val dungeonsFeature = MainSetting("Dungeons", "Enables all Dungeons features.", dungeonsScope, default = true)
    val foragingFeature = MainSetting("Foraging", "Enables all Foraging features.", foragingScope, default = true)
    val safariFeature = MainSetting("Safari", "Enables all Safari features.", safariScope, default = true)

    val category = Category("Master", listOf(dianaFeature, dungeonsFeature, foragingFeature, safariFeature))
}