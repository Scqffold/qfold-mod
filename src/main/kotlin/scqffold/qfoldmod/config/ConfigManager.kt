package scqffold.qfoldmod.config

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import net.fabricmc.loader.api.FabricLoader
import scqffold.qfoldmod.api.NpcPrices
import java.io.File

object ConfigManager {
    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val configDir = FabricLoader.getInstance().configDir.toFile()
    private val subDir = File(configDir, "qfoldmod").also { it.mkdirs() }
    private val guiConfigFile = File(configDir, "qfoldmod.json")
    private val pricesFile = File(subDir, "prices.json")
    private val sessionFile = File(subDir, "session.json")

    // GUI config
    data class TrackerConfig(val x: Int = 5, val y: Int = 5, val scale: Float = 1.0f, val enabled: Boolean = true)
    data class GuiConfig(
        val profitTracker: TrackerConfig = TrackerConfig(5, 5, 1.0f),
        val mobTracker: TrackerConfig = TrackerConfig(5, 100, 1.0f),
        val burrowSpeedTracker: TrackerConfig = TrackerConfig(300, 200, 1.0f, true)
    )

    data class SessionConfig(
        val elapsedMs: Long = 0L,
        val burrows: Long = 0L,
        val profit: Map<String, Long> = defaultProfitCounts,
        val mobs: Map<String, Long> = emptyMap()
    )

    fun loadGuiConfig(): GuiConfig {
        if (!guiConfigFile.exists()) saveGuiConfig(GuiConfig())
        return gson.fromJson(guiConfigFile.readText(), GuiConfig::class.java)
    }

    fun saveSession(session: SessionConfig) {
        sessionFile.writeText(gson.toJson(session))
    }

    fun saveGuiConfig(config: GuiConfig) {
        guiConfigFile.writeText(gson.toJson(config))
    }

    fun loadSession(): SessionConfig {
        if (!sessionFile.exists()) {
            val default = SessionConfig()
            saveSession(default)
            return default
        }
        val json = gson.fromJson(sessionFile.readText(), JsonObject::class.java)
        val elapsedMs = json.get("elapsedMs")?.asLong ?: 0L
        val burrows = json.get("burrows")?.asLong ?: 0L
        val profit = json.getAsJsonObject("profit")
            ?.entrySet()?.associate { it.key to it.value.asLong }
            ?: defaultProfitCounts
        val mobs = json.getAsJsonObject("mobs")
            ?.entrySet()?.associate { it.key to it.value.asLong }
            ?: defaultMobCounts
        return SessionConfig(elapsedMs, burrows, defaultProfitCounts + profit, mobs)
    }

    // Prices
    fun loadPrices(): Map<String, Double> {
        if (!pricesFile.exists()) {
            pricesFile.writeText(gson.toJson(defaultPrices))
            return defaultPrices
        }
        val json = gson.fromJson(pricesFile.readText(), JsonObject::class.java)
        val loaded = json.entrySet().associate { it.key to it.value.asDouble }
        return NpcPrices.prices + loaded
    }

    fun savePrices(prices: Map<String, Double>) {
        pricesFile.writeText(gson.toJson(prices))
    }

    // Defaults
    val defaultProfitCounts = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to 0L,
        "SHIMMERING_WOOL"                to 0L,
        "MANTI_CORE"                     to 0L,
        "MINOS_RELIC"                    to 0L,
        "FATEFUL_STINGER"                to 0L,
        "BRAIN_FOOD"                     to 0L,
        "DAEDALUS_STICK"                 to 0L,
        "BRAIDED_GRIFFIN_FEATHER"        to 0L,
        "GRIFFIN_FEATHER"                to 0L,
        "MYTHOS_FRAGMENT"                to 0L,
        "ANTIQUE_REMEDIES"               to 0L,
        "CRETAN_URN"                     to 0L,
        "CROCHET_TIGER_PLUSHIE"          to 0L,
        "DWARF_TURTLE_SHELMET"           to 0L,
        "WASHED_UP_SOUVENIR"             to 0L,
        "SHARD_CRETAN_BULL"              to 0L,
        "SHARD_HARPY"                    to 0L,
        "SHARD_KING_MINOS"               to 0L,
        "SHARD_MINOTAUR"                 to 0L,
        "SHARD_SPHINX"                   to 0L,
        "MYTH_THE_FISH"                  to 0L,
        "DYE_MYTHOLOGICAL"               to 0L,
        "ENCHANTED_GOLD"                 to 0L,
        "ANCIENT_CLAW"                   to 0L,
        "ENCHANTED_ANCIENT_CLAW"         to 0L,
        "CROWN_COINS"                    to 0L
    )

    private val defaultPrices = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to 0.0,
        "SHIMMERING_WOOL"                to 0.0,
        "MANTI_CORE"                     to 0.0,
        "MINOS_RELIC"                    to 0.0,
        "FATEFUL_STINGER"                to 0.0,
        "BRAIN_FOOD"                     to 0.0,
        "DAEDALUS_STICK"                 to 0.0,
        "BRAIDED_GRIFFIN_FEATHER"        to 0.0,
        "GRIFFIN_FEATHER"                to 0.0,
        "MYTHOS_FRAGMENT"                to 0.0,
        "ANTIQUE_REMEDIES"               to 0.0,
        "CROCHET_TIGER_PLUSHIE"          to 0.0,
        "CRETAN_URN"                     to 0.0,
        "DWARF_TURTLE_SHELMET"           to 0.0,
        "WASHED_UP_SOUVENIR"             to 0.0,
        "SHARD_CRETAN_BULL"              to 0.0,
        "SHARD_HARPY"                    to 0.0,
        "SHARD_KING_MINOS"               to 0.0,
        "SHARD_MINOTAUR"                 to 0.0,
        "SHARD_SPHINX"                   to 0.0,
        "MYTH_THE_FISH"                  to 0.0,
        "DYE_MYTHOLOGICAL"               to 0.0,
        "ENCHANTED_GOLD"                 to 0.0,
        "ANCIENT_CLAW"                   to 0.0,
        "ENCHANTED_ANCIENT_CLAW"         to 0.0,
        "CROWN_COINS"                    to 0.0
    )

    val defaultMobCounts = mapOf(
        "Minos Inquisitor" to 0L,
        "King Minos"       to 0L,
        "Manticore"        to 0L,
        "Sphinx"           to 0L,
        "Minos Champion"   to 0L,
        "Minotaur"         to 0L,
        "Gaia Construct"   to 0L,
        "Harpy"            to 0L,
        "Cretan Bull"      to 0L,
        "Stranded Nymph"   to 0L,
        "Siamese Lynxes"   to 0L,
        "Minos Hunter"     to 0L
    )
}