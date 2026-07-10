package scqffold.qfoldmod.config.diana

import com.google.gson.JsonObject
import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.mechanics.DianaPartyCommands
import java.io.File

object DianaFeatures {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaConfigFile = File(dianaSubDir, "dianaconfig.json")
    private var dianaConfigJson: JsonObject = JsonObject()

    var currentConfig: DianaFeaturesConfig = DianaFeaturesConfig()
        private set

    data class DianaGuiItem(
        val x: Int = 0,
        val y: Int = 0,
        val scale: Float = 1.0f
    )

    data class DianaTrackerItem(
        val x: Int = 0,
        val y: Int = 0,
        val scale: Float = 1.0f,
        val hiddenLines: List<String> = emptyList()
    )

    data class DianaFeaturesConfig(
        val profitTracker: DianaTrackerItem = DianaTrackerItem(),
        val mobTracker: DianaTrackerItem = DianaTrackerItem(),
        val commandToggles: Map<String, Boolean> = DianaPartyCommands.commandNames.associateWith { true },
        val burrowSpeedTracker: DianaGuiItem = DianaGuiItem(),
        val mobKillToParty: Boolean = false
    )

    fun init() {
        dianaConfigJson = if (dianaConfigFile.exists()) {
            try {
                ConfigManager.gson.fromJson(dianaConfigFile.readText(), JsonObject::class.java)
            } catch (e: Exception) {
                e.printStackTrace()
                JsonObject()
            }
        } else {
            JsonObject()
        }

        currentConfig = ConfigFileUtils.loadMerged(dianaConfigFile, DianaFeaturesConfig(), DianaFeaturesConfig::class.java)
        save(currentConfig)
    }

    fun save(config: DianaFeaturesConfig) {
        currentConfig = config
        dianaConfigJson = ConfigManager.gson.toJsonTree(config).asJsonObject
        ConfigFileUtils.save(dianaConfigFile, config)
    }

    fun setConfigValue(path: String, value: Boolean) {
        ConfigFileUtils.setNestedValue(dianaConfigJson, path, value)
        ConfigFileUtils.save(dianaConfigFile, dianaConfigJson)
        currentConfig = ConfigManager.gson.fromJson(dianaConfigJson, DianaFeaturesConfig::class.java)
    }

    fun toggleLineVisibility(
        getTracker: (DianaFeaturesConfig) -> DianaTrackerItem,
        setTracker: (DianaFeaturesConfig, DianaTrackerItem) -> DianaFeaturesConfig,
        lineId: String,
        hidden: Boolean
    ) {
        val current = currentConfig
        val tracker = getTracker(current)
        val updatedHidden = if (hidden) {
            tracker.hiddenLines + lineId
        } else {
            tracker.hiddenLines - lineId
        }
        save(setTracker(current, tracker.copy(hiddenLines = updatedHidden)))
    }
}