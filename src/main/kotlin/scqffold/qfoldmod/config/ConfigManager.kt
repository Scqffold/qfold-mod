package scqffold.qfoldmod.config

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import net.fabricmc.loader.api.FabricLoader
import java.io.File

object ConfigManager {
    val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val configDir = FabricLoader.getInstance().configDir.toFile()

    // Core Root Directory: config/qfoldmod/
    val modSubDir: File = File(configDir, "qfoldmod").also { it.mkdirs() }
    private val mainConfigFile = File(modSubDir, "qfoldmod.json")

    var mainConfig: MainConfig = MainConfig()
        private set

    data class MainConfig(
        val masterToggles: BootToggles = BootToggles(),
        val runtimeToggles: RuntimeToggles = RuntimeToggles()
    )
    data class BootToggles(
        val diana: Boolean = true,
        val dungeons: Boolean = true
    )
    data class RuntimeToggles(
        val diana: DianaToggles = DianaToggles(),
        val dungeons: DungeonsToggles = DungeonsToggles()
    )

    data class DianaToggles(
        val profitTracker: Boolean = true,
        val mobTracker: Boolean = true,
        val burrowSpeed: Boolean = true
    )

    data class DungeonsToggles(
        val rtcaDisplay: Boolean = true
    )

    fun init() {
        mainConfig = loadMainConfig()
        DianaConfig.init()
        DungeonsConfig.init()
    }

    fun loadMainConfig(): MainConfig {
        if (!mainConfigFile.exists()) saveMainConfig(MainConfig())
        return gson.fromJson(mainConfigFile.readText(), MainConfig::class.java)
    }

    fun saveMainConfig(config: MainConfig) {
        mainConfigFile.writeText(gson.toJson(config))
    }
}