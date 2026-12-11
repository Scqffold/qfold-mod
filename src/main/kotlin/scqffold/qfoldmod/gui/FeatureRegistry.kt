package scqffold.qfoldmod.gui

import scqffold.qfoldmod.core.addons.AddonRegistry
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.features.safari.SafariFeatures

object FeatureRegistry {
    private val coreCategories: List<Pair<Category, FeatureCategory>> = listOf(
        GeneralFeatures.category to GeneralFeatures,
        DianaFeatures.category to DianaFeatures,
        DungeonsFeatures.category to DungeonsFeatures,
        ForagingFeatures.category to ForagingFeatures,
        SafariFeatures.category to SafariFeatures,
        MiscFeatures.category to MiscFeatures
    )

    val featureCategories: List<Pair<Category, FeatureCategory>>
        get() = coreCategories + AddonRegistry.categories

    val categories: List<Category>
        get() = coreCategories.map { it.first } + MasterFeatures.category + AddonRegistry.categories.map { it.first }

    fun ensureAllDefaults() {
        categories.forEach { ensureFeatureDefaults(it.features) }
    }

    internal fun ensureDefaults(category: Category, featureCategory: FeatureCategory) {
        featureCategory.master?.ensureDefault()
        ensureFeatureDefaults(category.features)
    }

    private fun ensureFeatureDefaults(features: List<Setting>) {
        features.forEach { feature ->
            if (feature is Toggleable) feature.ensureDefault()
            if (feature.dropdown.isNotEmpty()) ensureFeatureDefaults(feature.dropdown)
        }
    }

    fun watchToggles() {
        for ((_, featureCategory) in featureCategories) {
            featureCategory.master?.onChange {
                if (featureCategory.masterOn) featureCategory.enable() else featureCategory.disable()
            }
            featureCategory.features.forEach { feature ->
                feature.setting.onChange { featureCategory.onFeatureToggled(feature) }
            }
        }
    }

    fun isCategoryEnabled(category: Category): Boolean {
        if (MasterFeatures.isMaster(category)) return true
        return featureCategories.firstOrNull { it.first === category }?.second?.masterOn ?: true
    }
}