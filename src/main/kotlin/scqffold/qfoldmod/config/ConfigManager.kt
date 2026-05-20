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
    private val profitFile = File(subDir, "profit.json")

    // GUI config
    data class TrackerPosition(val x: Int = 5, val y: Int = 5, val scale: Float = 1.0f)
    data class GuiConfig(
        val profitTracker: TrackerPosition = TrackerPosition(5, 5, 1.0f),
        val mobTracker: TrackerPosition = TrackerPosition(5, 100, 1.0f)
    )

    fun loadGuiConfig(): GuiConfig {
        if (!guiConfigFile.exists()) saveGuiConfig(GuiConfig())
        return gson.fromJson(guiConfigFile.readText(), GuiConfig::class.java)
    }

    fun saveGuiConfig(config: GuiConfig) {
        guiConfigFile.writeText(gson.toJson(config))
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

    // Profit (item counts)
    fun loadProfitCounts(): Map<String, Long> {
        if (!profitFile.exists()) {
            profitFile.writeText(gson.toJson(defaultProfitCounts))
            return defaultProfitCounts
        }
        val json = gson.fromJson(profitFile.readText(), JsonObject::class.java)
        return json.entrySet().associate { it.key to it.value.asLong }
    }

    fun saveProfitCounts(counts: Map<String, Long>) {
        profitFile.writeText(gson.toJson(counts))
    }

    fun resetProfitCounts() {
        val zeros = loadProfitCounts().keys.associateWith { 0L }
        profitFile.writeText(gson.toJson(zeros))
    }

    // Defaults
    private val defaultPrices = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to 0.0,
        "SHIMMERING_WOOL"               to 0.0,
        "MANTI_CORE"                    to 0.0,
        "MINOS_RELIC"                   to 0.0,
        "FATEFUL_STINGER"               to 0.0,
        "BRAIN_FOOD"                    to 0.0,
        "DAEDALUS_STICK"                to 0.0,
        "BRAIDED_GRIFFIN_FEATHER"       to 0.0,
        "GRIFFIN_FEATHER"               to 0.0,
        "MYTHOS_FRAGMENT"               to 0.0,
        "DWARF_TURTLE_SHELMET"          to 250_000.0,
        "ANTIQUE_REMEDIES"              to 250_000.0,
        "CROCHET_TIGER_PLUSHIE"         to 250_000.0,
        "WASHED_UP_SOUVENIR"            to 0.0,
        "MYTH_THE_FISH"                 to 0.0,
        "MYTHOLOGICAL_DYE"              to 0.0,
        "ENCHANTED_GOLD"                to 0.0,
        "ANCIENT_CLAW"                  to 0.0,
        "ENCHANTED_ANCIENT_CLAW"        to 0.0,
        "CROWN_COINS"              to 2.7
    )

    private val defaultProfitCounts = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to 0L,
        "SHIMMERING_WOOL"               to 0L,
        "MANTI_CORE"                    to 0L,
        "MINOS_RELIC"                   to 0L,
        "FATEFUL_STINGER"               to 0L,
        "BRAIN_FOOD"                    to 0L,
        "DAEDALUS_STICK"                to 0L,
        "BRAIDED_GRIFFIN_FEATHER"       to 0L,
        "GRIFFIN_FEATHER"               to 0L,
        "MYTHOS_FRAGMENT"               to 0L,
        "DWARF_TURTLE_SHELMET"          to 0L,
        "ANTIQUE_REMEDIES"              to 0L,
        "CROCHET_TIGER_PLUSHIE"         to 0L,
        "WASHED_UP_SOUVENIR"            to 0L,
        "MYTH_THE_FISH"                 to 0L,
        "MYTHOLOGICAL_DYE"              to 0L,
        "ENCHANTED_GOLD"                to 0L,
        "ANCIENT_CLAW"                  to 0L,
        "ENCHANTED_ANCIENT_CLAW"        to 0L,
        "BURROWS"                       to 0L,
        "CROWN_COINS"                   to 0L
    )
}