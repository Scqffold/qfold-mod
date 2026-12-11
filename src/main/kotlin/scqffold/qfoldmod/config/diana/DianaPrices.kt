package scqffold.qfoldmod.config.diana

import com.google.gson.JsonObject
import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.data.DianaDefaults
import scqffold.qfoldmod.features.diana.data.DianaDrops
import java.io.File

object DianaPrices {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaPricesFile = File(dianaSubDir, "prices.json")

    fun init() {
        loadPrices()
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
            ConfigManager.backupUnreadable(dianaPricesFile, e)
            DianaDefaults.prices
        }
    }

    fun savePrices(prices: Map<String, Double>) {
        ConfigFileUtils.save(dianaPricesFile, prices)
    }
}