package scqffold.qfoldmod.config.dungeons

import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.dungeons.data.DungeonsClass
import java.io.File

object DungeonsClassXp {
    private val dungeonsSubDir = File(ConfigManager.modSubDir, "dungeons").also { it.mkdirs() }
    private val classXpFile = File(dungeonsSubDir, "classxp.json")

    @Volatile
    var data: ClassXpData = ClassXpData()
        private set

    data class ClassXpData(
        val totalXp: Map<DungeonsClass, Double> = emptyMap()
    )

    fun init() {
        data = ConfigFileUtils.loadMerged(classXpFile, ClassXpData(), ClassXpData::class.java)
    }

    fun save(newData: ClassXpData) {
        data = newData
        ConfigFileUtils.save(classXpFile, newData)
    }
}
