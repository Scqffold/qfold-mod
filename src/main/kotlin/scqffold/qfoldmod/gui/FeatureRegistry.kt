package scqffold.qfoldmod.gui

import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.impl.master.MasterFeatures

object FeatureRegistry {
    val categories = listOf(
        DianaFeatures.category,
        DungeonsFeatures.category,
        MasterFeatures.category
    )

    val masterSnapshot = mapOf(
        "Diana" to MasterFeatures.category.features
            .filterIsInstance<BoolFeature>()
            .first { it.name == "Diana" }.getter(),
        "Dungeons" to MasterFeatures.category.features
            .filterIsInstance<BoolFeature>()
            .first { it.name == "Dungeons" }.getter()
    )

    fun isCategoryEnabled(category: Category): Boolean {
        if (category.name == "Master") return true
        return masterSnapshot[category.name] ?: true
    }
}