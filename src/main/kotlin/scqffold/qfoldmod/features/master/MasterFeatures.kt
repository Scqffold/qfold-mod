package scqffold.qfoldmod.features.master

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.addons.AddonRegistry
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.MainSetting

object MasterFeatures {
    private const val NAME = "Master"

    val dianaScope = ConfigManager.masterToggles.child("diana")
    val dungeonsScope = ConfigManager.masterToggles.child("dungeons")
    val foragingScope = ConfigManager.masterToggles.child("foraging")
    val safariScope = ConfigManager.masterToggles.child("safari")

    val dianaFeature = MainSetting("Diana", "Enables all Diana features.", dianaScope, default = true)
    val dungeonsFeature = MainSetting("Dungeons", "Enables all Dungeons features.", dungeonsScope, default = true)
    val foragingFeature = MainSetting("Foraging", "Enables all Foraging features.", foragingScope, default = true)
    val safariFeature = MainSetting("Safari", "Enables all Safari features.", safariScope, default = true)

    private val coreMasters = listOf(dianaFeature, dungeonsFeature, foragingFeature, safariFeature)

    val category: Category
        get() = Category(
            NAME,
            coreMasters + AddonRegistry.categories
                .sortedBy { it.first.name.lowercase() }
                .mapNotNull { it.second.master }
        )

    fun isMaster(category: Category) = category.name == NAME
}
