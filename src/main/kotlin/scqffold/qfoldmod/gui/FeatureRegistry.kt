package scqffold.qfoldmod.gui

import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.features.safari.SafariFeatures

object FeatureRegistry {
    val featureCategories: List<Pair<Category, FeatureCategory>> = listOf(
        GeneralFeatures.category to GeneralFeatures,
        DianaFeatures.category to DianaFeatures,
        DungeonsFeatures.category to DungeonsFeatures,
        ForagingFeatures.category to ForagingFeatures,
        SafariFeatures.category to SafariFeatures,
        MiscFeatures.category to MiscFeatures
    )

    val categories = featureCategories.map { it.first } + MasterFeatures.category

    fun ensureAllDefaults() {
        categories.forEach { ensureFeatureDefaults(it.features) }
    }

    private fun ensureFeatureDefaults(features: List<Setting>) {
        features.forEach { feature ->
            if (feature is Toggleable) feature.ensureDefault()
            if (feature.dropdown.isNotEmpty()) ensureFeatureDefaults(feature.dropdown)
        }
    }

    fun onToggled(setting: Toggleable) {
        for ((_, featureCategory) in featureCategories) {
            if (featureCategory.master === setting) {
                if (featureCategory.masterOn) featureCategory.enable() else featureCategory.disable()
                return
            }
            val feature = featureCategory.features.firstOrNull { it.setting === setting } ?: continue
            featureCategory.onFeatureToggled(feature)
            return
        }
    }

    fun isCategoryEnabled(category: Category): Boolean {
        if (category === MasterFeatures.category) return true
        return featureCategories.firstOrNull { it.first === category }?.second?.masterOn ?: true
    }
}