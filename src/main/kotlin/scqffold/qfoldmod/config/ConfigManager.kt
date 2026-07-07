package scqffold.qfoldmod.config

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import java.io.File

object ConfigManager {
    val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val configDir = FabricLoader.getInstance().configDir.toFile()

    // Core Root Directory: config/qfoldmod/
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
        val dungeons: Boolean = true
    )
    data class RuntimeToggles(
        val diana: DianaToggles = DianaToggles(),
        val dungeons: DungeonsToggles = DungeonsToggles()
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
        val terminalTitleFilter: Boolean = false
    )

    fun init() {
        mainConfig = loadMainConfig()
        DianaConfig.init()
        DungeonsConfig.init()
    }

    fun loadMainConfig(): MainConfig {
        if (!mainConfigFile.exists()) {
            val default = MainConfig()
            mainConfigFile.writeText(gson.toJson(default))
            mainConfigJson = gson.toJsonTree(default).asJsonObject
            return default
        }
        return try {
            val defaultJsonTree = gson.toJsonTree(MainConfig()).asJsonObject
            val existingJsonTree = gson.fromJson(mainConfigFile.readText(), JsonObject::class.java)
            deepMergeJson(defaultJsonTree, existingJsonTree)
            mainConfigJson = defaultJsonTree
            val merged = gson.fromJson(defaultJsonTree, MainConfig::class.java)
            mainConfigFile.writeText(gson.toJson(merged))
            merged
        } catch (e: Exception) {
            e.printStackTrace()
            val default = MainConfig()
            mainConfigJson = gson.toJsonTree(default).asJsonObject
            mainConfigFile.writeText(gson.toJson(default))
            default
        }
    }

    fun saveMainConfig(config: MainConfig) {
        mainConfigFile.writeText(gson.toJson(config))
    }

    fun setConfigValue(path: String, value: Boolean) {
        val parts = path.split(".")
        var node = mainConfigJson
        for (part in parts.dropLast(1)) {
            node = node.getAsJsonObject(part)
        }
        node.addProperty(parts.last(), value)
        mainConfigFile.writeText(gson.toJson(mainConfigJson))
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