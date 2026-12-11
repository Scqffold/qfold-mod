package scqffold.qfoldmod.core.addons

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.FeatureRegistry

internal object AddonRegistry {
    private val logger = LoggerFactory.getLogger("qfold-addons")
    private val registered = mutableListOf<Pair<Category, FeatureCategory>>()
    private var closed = false

    val categories: List<Pair<Category, FeatureCategory>> get() = registered

    fun register(category: Category, featureCategory: FeatureCategory): Boolean {
        if (closed) {
            logger.error("Category '${category.name}' registered after startup; ignored")
            return false
        }
        if (FeatureRegistry.featureCategories.any { it.first.name == category.name || it.second === featureCategory }) {
            logger.error("Category '${category.name}' is already registered; ignored")
            return false
        }
        registered += category to featureCategory
        return true
    }

    fun close() {
        closed = true
    }
}
