package scqffold.qfoldmod.config

import com.google.gson.JsonObject
import java.io.File

object DungeonsConfig {
    private val dungeonsSubDir = File(ConfigManager.modSubDir, "dungeons").also { it.mkdirs() }
    private val dungeonsConfigFile = File(dungeonsSubDir, "dungeonsconfig.json")

    data class DungeonFeaturesConfig(
        val rtcaDisplayAsRuns: Boolean = true,
        val classXpPerRun: Long = 420000L
    )

    @Volatile
    var currentConfig: DungeonFeaturesConfig = DungeonFeaturesConfig()
        private set

    fun init() {
        currentConfig = loadDungeonsConfig()
        saveDungeonsConfig(currentConfig)
    }

    fun loadDungeonsConfig(): DungeonFeaturesConfig {
        if (!dungeonsConfigFile.exists()) {
            return DungeonFeaturesConfig()
        }
        return try {
            val defaultJson = ConfigManager.gson.toJsonTree(DungeonFeaturesConfig()).asJsonObject
            val existingJson = ConfigManager.gson.fromJson(dungeonsConfigFile.readText(), JsonObject::class.java)
            ConfigManager.deepMergeJson(defaultJson, existingJson)
            val merged = ConfigManager.gson.fromJson(defaultJson, DungeonFeaturesConfig::class.java)
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(merged))
            merged
        } catch (e: Exception) {
            e.printStackTrace()
            val default = DungeonFeaturesConfig()
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(default))
            default
        }
    }

    fun saveDungeonsConfig(config: DungeonFeaturesConfig) {
        currentConfig = config
        try {
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(config))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}