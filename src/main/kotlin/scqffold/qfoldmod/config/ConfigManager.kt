package scqffold.qfoldmod.config

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import scqffold.qfoldmod.config.diana.DianaData
import scqffold.qfoldmod.config.diana.DianaFeatures
import scqffold.qfoldmod.config.diana.DianaPrices
import scqffold.qfoldmod.config.diana.DianaSession
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.config.dungeons.DungeonsPbs
import java.io.File

object ConfigManager {
    val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val configDir = FabricLoader.getInstance().configDir.toFile()

    val modSubDir: File = File(configDir, "qfoldmod").also { it.mkdirs() }
    private val mainConfigFile = File(modSubDir, "qfoldmod.json")

    var mainConfig: MainConfig = MainConfig()
        private set
    private var mainConfigJson: JsonObject = JsonObject()

    data class MainConfig(
        val masterToggles: MasterToggles = MasterToggles(),
        val runtimeToggles: RuntimeToggles = RuntimeToggles()
    )
    data class MasterToggles(
        val diana: Boolean = true,
        val dungeons: Boolean = true,
        val foraging: Boolean = true
    )
    data class RuntimeToggles(
        val diana: DianaToggles = DianaToggles(),
        val dungeons: DungeonsToggles = DungeonsToggles(),
        val foraging: ForagingToggles = ForagingToggles()
    )
    data class DianaToggles(
        val trackers: Boolean = false,
        val profitTracker: Boolean = false,
        val mobTracker: Boolean = false,
        val dianaPartyCommands: Boolean = false,
        val burrowSpeed: Boolean = false,
        val mobKillTime: Boolean = false
    )
    data class DungeonsToggles(
        val lastBreathTracker: Boolean = false,
        val rtcaDisplay: Boolean = false,
        val ssTimer: Boolean = false,
        val i4Timer: Boolean = false,
        val i4Warning: Boolean = false,
        val terminalTitleFilter: Boolean = false,
        val announceExploShot: Boolean = false
    )
    data class ForagingToggles(
        val miriaContest: Boolean = false
    )

    fun init() {
        mainConfigJson = if (mainConfigFile.exists()) {
            try {
                gson.fromJson(mainConfigFile.readText(), JsonObject::class.java)
            } catch (e: Exception) {
                e.printStackTrace()
                JsonObject()
            }
        } else {
            JsonObject()
        }

        mainConfig = ConfigFileUtils.loadMerged(mainConfigFile, MainConfig(), MainConfig::class.java)

        // Diana
        DianaFeatures.init()
        DianaSession.init()
        DianaPrices.init()
        DianaData.init()
        // Dungeons
        DungeonsConfig.init()
        DungeonsPbs.init()
    }

    fun saveMainConfig(config: MainConfig) {
        mainConfig = config
        mainConfigJson = gson.toJsonTree(config).asJsonObject
        ConfigFileUtils.save(mainConfigFile, config)
    }

    fun setConfigValue(path: String, value: Boolean) {
        ConfigFileUtils.setNestedValue(mainConfigJson, path, value)
        ConfigFileUtils.save(mainConfigFile, mainConfigJson)
        mainConfig = gson.fromJson(mainConfigJson, MainConfig::class.java)
    }

    fun deepMergeJson(target: JsonObject, source: JsonObject?) {
        if (source == null) return
        for ((key, sourceElement) in source.entrySet()) {
            if (target.has(key)) {
                val targetElement = target.get(key)
                if (targetElement.isJsonObject && sourceElement.isJsonObject) {
                    deepMergeJson(targetElement.asJsonObject, sourceElement.asJsonObject)
                } else {
                    target.add(key, sourceElement)
                }
            } else {
                target.add(key, sourceElement)
            }
        }
    }
}