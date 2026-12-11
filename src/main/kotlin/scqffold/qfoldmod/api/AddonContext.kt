package scqffold.qfoldmod.api

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.core.lifecycle.FeatureCategory
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.Setting
import java.io.File

class AddonContext internal constructor(
    val modId: String,
    val configDir: File,
    val dataDir: File,
    private val manager: ConfigManager,
) {
    internal val categories = mutableListOf<Pair<Category, FeatureCategory>>()

    fun config(path: String = ""): ConfigScope = ConfigScope(path, manager)

    fun registerCategory(
        name: String,
        category: FeatureCategory,
        settings: List<Setting> = category.features.map { it.setting },
    ) {
        categories += Category(name, settings) to category
    }
}
