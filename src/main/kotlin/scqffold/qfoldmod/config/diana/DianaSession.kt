package scqffold.qfoldmod.config.diana

import scqffold.qfoldmod.config.ConfigFileUtils
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.data.DianaDefaults
import java.io.File

object DianaSession {
    private val dianaSubDir = File(ConfigManager.modSubDir, "diana").also { it.mkdirs() }
    private val dianaSessionFile = File(dianaSubDir, "session.json")

    var sessionConfig: SessionConfig = SessionConfig()
        private set

    data class SessionConfig(
        val elapsedMs: Long = 0L,
        val burrows: Long = 0L,
        val profit: Map<String, Long> = DianaDefaults.profitCounts,
        val mobs: Map<String, Long> = DianaDefaults.mobCounts
    )

    fun init() {
        sessionConfig = ConfigFileUtils.loadMerged(dianaSessionFile, SessionConfig(), SessionConfig::class.java)
        save(sessionConfig)
    }

    fun save(session: SessionConfig) {
        sessionConfig = session
        ConfigFileUtils.save(dianaSessionFile, session)
    }
}