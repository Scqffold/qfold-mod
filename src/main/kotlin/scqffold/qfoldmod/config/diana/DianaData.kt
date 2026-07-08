package scqffold.qfoldmod.config.diana

import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.data.SinceDefaults
import java.io.File

object DianaData {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaDataFile = File(dianaSubDir, "dianaData.json")

    var sinceData: SinceData = SinceData()
        private set

    data class SinceData(
        val rareMobs: Map<String, Long> = SinceDefaults.rareMobCounts,
        val rareDrops: Map<String, Long> = SinceDefaults.rareDropCounts
    )

    fun init() {
        sinceData = ConfigFileUtils.loadMerged(dianaDataFile, SinceData(), SinceData::class.java)
        saveSinceData(sinceData)
    }

    fun saveSinceData(data: SinceData) {
        sinceData = data
        ConfigFileUtils.save(dianaDataFile, data)
    }
}