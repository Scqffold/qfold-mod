package scqffold.qfoldmod.config

import com.google.gson.JsonObject
import scqffold.qfoldmod.features.diana.data.DianaDrops
import scqffold.qfoldmod.features.diana.data.DianaDefaults
import scqffold.qfoldmod.features.diana.mechanics.DianaPartyCommands
import java.io.File

object DianaConfig {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaConfigFile = File(dianaSubDir, "dianaconfig.json")
    private val dianaPricesFile = File(dianaSubDir, "prices.json")
    private val dianaSessionFile = File(dianaSubDir, "session.json")

    private var dianaConfigJson: JsonObject = JsonObject()

    var currentConfig: DianaFeaturesConfig = DianaFeaturesConfig()
        private set

    var sessionConfig: SessionConfig = SessionConfig()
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
        val hiddenLines: List<Int> = emptyList()
    )

    data class DianaFeaturesConfig(
        val profitTracker: DianaTrackerItem = DianaTrackerItem(),
        val mobTracker: DianaTrackerItem = DianaTrackerItem(),
        val commandToggles: Map<String, Boolean> = DianaPartyCommands.commandNames.associateWith { true },
        val burrowSpeedTracker: DianaGuiItem = DianaGuiItem(),
        val mobKillToParty: Boolean = false
    )

    data class SessionConfig(
        val elapsedMs: Long = 0L,
        val burrows: Long = 0L,
        val profit: Map<String, Long> = DianaDefaults.profitCounts,
        val mobs: Map<String, Long> = emptyMap()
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

        currentConfig = loadDianaConfig()
        saveDianaGuiConfig(currentConfig)

        sessionConfig = loadDianaSession()
        saveDianaSession(sessionConfig)
    }

    fun loadDianaConfig(): DianaFeaturesConfig {
        if (!dianaConfigFile.exists()) return DianaFeaturesConfig()
        return try {
            val defaultJson = ConfigManager.gson.toJsonTree(DianaFeaturesConfig()).asJsonObject
            val existingJson = ConfigManager.gson.fromJson(dianaConfigFile.readText(), JsonObject::class.java)
            ConfigManager.deepMergeJson(defaultJson, existingJson)
            val merged = ConfigManager.gson.fromJson(defaultJson, DianaFeaturesConfig::class.java)
            dianaConfigFile.writeText(ConfigManager.gson.toJson(merged))
            merged
        } catch (e: Exception) {
            e.printStackTrace()
            val default = DianaFeaturesConfig()
            dianaConfigFile.writeText(ConfigManager.gson.toJson(default))
            default
        }
    }

    fun saveDianaGuiConfig(config: DianaFeaturesConfig) {
        currentConfig = config
        dianaConfigJson = ConfigManager.gson.toJsonTree(config).asJsonObject
        dianaConfigFile.writeText(ConfigManager.gson.toJson(config))
    }

    fun setConfigValue(path: String, value: Boolean) {
        val parts = path.split(".")
        var node = dianaConfigJson
        for (part in parts.dropLast(1)) {
            if (!node.has(part) || !node.get(part).isJsonObject) {
                node.add(part, JsonObject())
            }
            node = node.getAsJsonObject(part)
        }
        node.addProperty(parts.last(), value)
        dianaConfigFile.writeText(ConfigManager.gson.toJson(dianaConfigJson))
        currentConfig = ConfigManager.gson.fromJson(dianaConfigJson, DianaFeaturesConfig::class.java)
    }

    fun loadDianaSession(): SessionConfig {
        if (!dianaSessionFile.exists()) {
            return SessionConfig(mobs = DianaDefaults.mobCounts)
        }
        return try {
            val defaultJson = ConfigManager.gson.toJsonTree(SessionConfig(mobs = DianaDefaults.mobCounts)).asJsonObject
            val existingJson = ConfigManager.gson.fromJson(dianaSessionFile.readText(), JsonObject::class.java)
            ConfigManager.deepMergeJson(defaultJson, existingJson)
            val merged = ConfigManager.gson.fromJson(defaultJson, SessionConfig::class.java)
            dianaSessionFile.writeText(ConfigManager.gson.toJson(merged))
            merged
        } catch (e: Exception) {
            e.printStackTrace()
            val default = SessionConfig(mobs = DianaDefaults.mobCounts)
            dianaSessionFile.writeText(ConfigManager.gson.toJson(default))
            default
        }
    }

    fun saveDianaSession(session: SessionConfig) {
        sessionConfig = session
        dianaSessionFile.writeText(ConfigManager.gson.toJson(session))
    }

    fun loadPrices(): Map<String, Double> {
        if (!dianaPricesFile.exists()) {
            dianaPricesFile.writeText(ConfigManager.gson.toJson(DianaDefaults.prices))
            return DianaDefaults.prices
        }
        return try {
            val defaultJson = ConfigManager.gson.toJsonTree(DianaDefaults.prices).asJsonObject
            val existingJson = ConfigManager.gson.fromJson(dianaPricesFile.readText(), JsonObject::class.java)
            ConfigManager.deepMergeJson(defaultJson, existingJson)
            val json = ConfigManager.gson.fromJson(defaultJson, JsonObject::class.java)
            val loaded = json.entrySet().associate { it.key to it.value.asDouble }
            DianaDrops.npcPrices + loaded
        } catch (e: Exception) {
            e.printStackTrace()
            DianaDefaults.prices
        }
    }

    fun savePrices(prices: Map<String, Double>) {
        dianaPricesFile.writeText(ConfigManager.gson.toJson(prices))
    }
}