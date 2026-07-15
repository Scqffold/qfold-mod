package scqffold.qfoldmod.config.dungeons

import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import java.io.File

object DungeonsPbs {
    private val dungeonsSubDir = File(ConfigManager.modSubDir, "dungeons").also { it.mkdirs() }
    private val dungeonsPbsFile = File(dungeonsSubDir, "dungeonspbs.json")

    var pbData: PbData = PbData()
        private set

    data class PbData(
        val ss: Long = -1L,
        val i4: Long = -1L
    )

    fun init() {
        pbData = ConfigFileUtils.loadMerged(dungeonsPbsFile, PbData(), PbData::class.java)
        savePbs(pbData)
    }

    fun savePbs(data: PbData) {
        pbData = data
        ConfigFileUtils.save(dungeonsPbsFile, data)
    }
}