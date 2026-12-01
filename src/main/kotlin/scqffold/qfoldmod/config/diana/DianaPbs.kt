package scqffold.qfoldmod.config.diana

import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.data.DianaMobs
import java.io.File

object DianaPbs {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaPbsFile = File(dianaSubDir, "dianapbs.json")

    var pbData: PbData = PbData()
        private set

    data class PbData(
        val killTimes: Map<String, Long> = DianaMobs.rareMobs.associateWith { -1L },
        val runicKillTimes: Map<String, Long> = DianaMobs.rareMobs.associateWith { -1L }
    )

    fun init() {
        pbData = ConfigFileUtils.loadMerged(dianaPbsFile, PbData(), PbData::class.java)
        savePbs(pbData)
    }

    fun savePbs(data: PbData) {
        pbData = data
        ConfigFileUtils.save(dianaPbsFile, data)
    }
}
