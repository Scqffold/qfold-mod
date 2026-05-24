package scqffold.qfoldmod.config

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
    }

    fun loadDungeonsConfig(): DungeonFeaturesConfig {
        if (!dungeonsConfigFile.exists()) {
            val default = DungeonFeaturesConfig()
            saveDungeonsConfig(default)
            return default
        }
        return try {
            ConfigManager.gson.fromJson(dungeonsConfigFile.readText(), DungeonFeaturesConfig::class.java) ?: DungeonFeaturesConfig()
        } catch (_: Exception) {
            val default = DungeonFeaturesConfig()
            saveDungeonsConfig(default)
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