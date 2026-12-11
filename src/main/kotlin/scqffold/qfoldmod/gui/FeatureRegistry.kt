package scqffold.qfoldmod.gui

import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.features.safari.SafariFeatures

object FeatureRegistry {
    val categories = listOf(
        GeneralFeatures.category,
        DianaFeatures.category,
        DungeonsFeatures.category,
        ForagingFeatures.category,
        SafariFeatures.category,
        MiscFeatures.category,
        MasterFeatures.category
    )

    fun ensureAllDefaults() {
        categories.forEach { ensureFeatureDefaults(it.features) }
    }

    private fun ensureFeatureDefaults(features: List<Setting>) {
        features.forEach { feature ->
            if (feature is Toggleable) feature.ensureDefault()
            if (feature.dropdown.isNotEmpty()) ensureFeatureDefaults(feature.dropdown)
        }
    }

    val masterSnapshot = MasterFeatures.category.features
        .filterIsInstance<MainSetting>()
        .associate { it.name to it.value }

    fun isCategoryEnabled(category: Category): Boolean {
        if (category === MasterFeatures.category) return true
        return masterSnapshot[category.name] ?: true
    }
}