package scqffold.qfoldmod.gui

import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.features.safari.SafariFeatures

object FeatureRegistry {
    val categories = listOf(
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

    private fun ensureFeatureDefaults(features: List<Feature>) {
        features.forEach { feature ->
            if (feature is Toggleable) feature.ensureDefault()
            if (feature.dropdown.isNotEmpty()) ensureFeatureDefaults(feature.dropdown)
        }
    }

    val masterSnapshot = mapOf(
        "Diana" to MasterFeatures.category.features
            .filterIsInstance<MainFeature>()
            .first { it.name == "Diana" }.value,
        "Dungeons" to MasterFeatures.category.features
            .filterIsInstance<MainFeature>()
            .first { it.name == "Dungeons" }.value,
        "Foraging" to MasterFeatures.category.features
            .filterIsInstance<MainFeature>()
            .first { it.name == "Foraging" }.value,
        "Safari" to MasterFeatures.category.features
            .filterIsInstance<MainFeature>()
            .first { it.name == "Safari" }.value
    )

    fun isCategoryEnabled(category: Category): Boolean {
        if (category.name == "Master") return true
        return masterSnapshot[category.name] ?: true
    }
}