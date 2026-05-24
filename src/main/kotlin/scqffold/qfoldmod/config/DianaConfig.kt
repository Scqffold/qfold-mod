package scqffold.qfoldmod.config

import com.google.gson.JsonObject
import scqffold.qfoldmod.api.NpcPrices
import scqffold.qfoldmod.features.diana.data.DianaDefaults
import java.io.File

object DianaConfig {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaConfigFile = File(dianaSubDir, "dianaconfig.json")
    private val dianaPricesFile = File(dianaSubDir, "prices.json")
    private val dianaSessionFile = File(dianaSubDir, "session.json")

    data class GuiConfig(
        val profitTracker: TrackerConfig = TrackerConfig(5, 5, 1.0f),
        val mobTracker: TrackerConfig = TrackerConfig(5, 100, 1.0f),
        val burrowSpeedTracker: TrackerConfig = TrackerConfig(300, 200, 1.0f)
    )
    data class TrackerConfig(val x: Int = 5, val y: Int = 5, val scale: Float = 1.0f)

    data class SessionConfig(
        val elapsedMs: Long = 0L,
        val burrows: Long = 0L,
        val profit: Map<String, Long> = DianaDefaults.profitCounts,
        val mobs: Map<String, Long> = emptyMap()
    )

    fun init() {
        loadDianaGuiConfig()
        loadDianaSession()
    }

    fun loadDianaGuiConfig(): GuiConfig {
        if (!dianaConfigFile.exists()) saveDianaGuiConfig(GuiConfig())
        return ConfigManager.gson.fromJson(dianaConfigFile.readText(), GuiConfig::class.java)
    }

    fun saveDianaGuiConfig(config: GuiConfig) {
        dianaConfigFile.writeText(ConfigManager.gson.toJson(config))
    }

    fun loadDianaSession(): SessionConfig {
        if (!dianaSessionFile.exists()) {
            val default = SessionConfig()
            saveDianaSession(default)
            return default
        }
        val json = ConfigManager.gson.fromJson(dianaSessionFile.readText(), JsonObject::class.java)
        val elapsedMs = json.get("elapsedMs")?.asLong ?: 0L
        val burrows = json.get("burrows")?.asLong ?: 0L

        val profit = json.getAsJsonObject("profit")?.entrySet()?.associate { it.key to it.value.asLong } ?: emptyMap()
        val mobs = json.getAsJsonObject("mobs")?.entrySet()?.associate { it.key to it.value.asLong } ?: emptyMap()

        return SessionConfig(elapsedMs, burrows, DianaDefaults.profitCounts + profit, DianaDefaults.mobCounts + mobs)
    }

    fun saveDianaSession(session: SessionConfig) {
        dianaSessionFile.writeText(ConfigManager.gson.toJson(session))
    }

    fun loadPrices(): Map<String, Double> {
        if (!dianaPricesFile.exists()) {
            dianaPricesFile.writeText(ConfigManager.gson.toJson(DianaDefaults.prices))
            return DianaDefaults.prices
        }
        val json = ConfigManager.gson.fromJson(dianaPricesFile.readText(), JsonObject::class.java)
        val loaded = json.entrySet().associate { it.key to it.value.asDouble }
        return NpcPrices.prices + loaded
    }

    fun savePrices(prices: Map<String, Double>) {
        dianaPricesFile.writeText(ConfigManager.gson.toJson(prices))
    }
}