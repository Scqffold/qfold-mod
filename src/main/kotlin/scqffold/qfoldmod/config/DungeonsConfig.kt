package scqffold.qfoldmod.config

import java.io.File

object DungeonsConfig {
    // Unique Subdirectory: config/qfoldmod/dungeons/
    private val dungeonsSubDir = File(ConfigManager.modSubDir, "dungeons")

    fun init() {
        // Creates the empty folder safely inside the file system if it isn't there
        if (!dungeonsSubDir.exists()) {
            dungeonsSubDir.mkdirs()
        }
    }

    // Your future loadDungeonsSession(), saveDungeonsGui() functions will live right here!
}