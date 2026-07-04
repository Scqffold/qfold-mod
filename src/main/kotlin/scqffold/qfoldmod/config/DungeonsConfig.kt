package scqffold.qfoldmod.config

import com.google.gson.JsonObject
import java.io.File

object DungeonsConfig {
    private val dungeonsSubDir = File(ConfigManager.modSubDir, "dungeons").also { it.mkdirs() }
    private val dungeonsConfigFile = File(dungeonsSubDir, "dungeonsconfig.json")
    private var dungeonsConfigJson: JsonObject = JsonObject()

    data class DungeonsGuiItem(
        val x: Int = 0,
        val y: Int = 0,
        val scale: Float = 1.0f
    )

    data class DungeonFeaturesConfig(
        val rtcaDisplayAsRuns: Boolean = false,
        val classXpPerRun: Long = 420000L,
        val rtcaDisplay: DungeonsGuiItem = DungeonsGuiItem()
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
            val default = DungeonFeaturesConfig()
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(default))
            dungeonsConfigJson = ConfigManager.gson.toJsonTree(default).asJsonObject
            return default
        }
        return try {
            val defaultJson = ConfigManager.gson.toJsonTree(DungeonFeaturesConfig()).asJsonObject
            val existingJson = ConfigManager.gson.fromJson(dungeonsConfigFile.readText(), JsonObject::class.java)
            ConfigManager.deepMergeJson(defaultJson, existingJson)
            dungeonsConfigJson = defaultJson
            val merged = ConfigManager.gson.fromJson(defaultJson, DungeonFeaturesConfig::class.java)
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(merged))
            merged
        } catch (e: Exception) {
            e.printStackTrace()
            val default = DungeonFeaturesConfig()
            dungeonsConfigJson = ConfigManager.gson.toJsonTree(default).asJsonObject
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(default))
            default
        }
    }

    fun saveDungeonsConfig(config: DungeonFeaturesConfig) {
        currentConfig = config
        dungeonsConfigJson = ConfigManager.gson.toJsonTree(config).asJsonObject
        try {
            dungeonsConfigFile.writeText(ConfigManager.gson.toJson(config))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setConfigValue(path: String, value: Boolean) {
        val parts = path.split(".")
        var node = dungeonsConfigJson
        for (part in parts.dropLast(1)) {
            node = node.getAsJsonObject(part)
        }
        node.addProperty(parts.last(), value)
        dungeonsConfigFile.writeText(ConfigManager.gson.toJson(dungeonsConfigJson))
        currentConfig = ConfigManager.gson.fromJson(dungeonsConfigJson, DungeonFeaturesConfig::class.java)
    }

    fun saveGuiPosition(x: Int, y: Int, scale: Float) {
        saveDungeonsConfig(currentConfig.copy(rtcaDisplay = DungeonsGuiItem(x, y, scale)))
    }
}