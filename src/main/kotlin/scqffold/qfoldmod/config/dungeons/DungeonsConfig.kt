package scqffold.qfoldmod.config.dungeons

import com.google.gson.JsonObject
import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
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
        val ssTimeToParty: Boolean = false,
        val i4TimeToParty: Boolean = false,
        val i4WarningToParty: Boolean = false,
        val exploShotInBoss: Boolean = false,
        val classXpPerRun: Long = 420000L,
        val rtcaDisplay: DungeonsGuiItem = DungeonsGuiItem()
    )

    @Volatile
    var currentConfig: DungeonFeaturesConfig = DungeonFeaturesConfig()
        private set

    fun init() {
        dungeonsConfigJson = if (dungeonsConfigFile.exists()) {
            try {
                ConfigManager.gson.fromJson(dungeonsConfigFile.readText(), JsonObject::class.java)
            } catch (e: Exception) {
                e.printStackTrace()
                JsonObject()
            }
        } else {
            JsonObject()
        }

        currentConfig = ConfigFileUtils.loadMerged(dungeonsConfigFile, DungeonFeaturesConfig(), DungeonFeaturesConfig::class.java)
        save(currentConfig)
    }

    fun save(config: DungeonFeaturesConfig) {
        currentConfig = config
        dungeonsConfigJson = ConfigManager.gson.toJsonTree(config).asJsonObject
        try {
            ConfigFileUtils.save(dungeonsConfigFile, config)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setConfigValue(path: String, value: Boolean) {
        ConfigFileUtils.setNestedValue(dungeonsConfigJson, path, value)
        ConfigFileUtils.save(dungeonsConfigFile, dungeonsConfigJson)
        currentConfig = ConfigManager.gson.fromJson(dungeonsConfigJson, DungeonFeaturesConfig::class.java)
    }

    fun saveGuiPosition(x: Int, y: Int, scale: Float) {
        save(currentConfig.copy(rtcaDisplay = DungeonsGuiItem(x, y, scale)))
    }
}