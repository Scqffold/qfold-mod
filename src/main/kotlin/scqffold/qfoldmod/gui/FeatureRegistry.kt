package scqffold.qfoldmod.gui

import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.master.MasterFeatures

object FeatureRegistry {
    val categories = listOf(
        DianaFeatures.category,
        DungeonsFeatures.category,
        ForagingFeatures.category,
        MasterFeatures.category
    )

    fun ensureAllDefaults() {
        categories.forEach { ensureFeatureDefaults(it.features) }
    }

    private fun ensureFeatureDefaults(features: List<Feature>) {
        features.forEach { feature ->
            if (feature is BoolFeature) feature.ensureDefault()
            if (feature.dropdown.isNotEmpty()) ensureFeatureDefaults(feature.dropdown)
        }
    }

    val masterSnapshot = mapOf(
        "Diana" to MasterFeatures.category.features
            .filterIsInstance<BoolFeature>()
            .first { it.name == "Diana" }.value,
        "Dungeons" to MasterFeatures.category.features
            .filterIsInstance<BoolFeature>()
            .first { it.name == "Dungeons" }.value,
        "Foraging" to MasterFeatures.category.features
            .filterIsInstance<BoolFeature>()
            .first { it.name == "Foraging" }.value
    )

    fun isCategoryEnabled(category: Category): Boolean {
        if (category.name == "Master") return true
        return masterSnapshot[category.name] ?: true
    }
}