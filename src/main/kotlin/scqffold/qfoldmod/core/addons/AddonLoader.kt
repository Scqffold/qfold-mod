package scqffold.qfoldmod.core.addons

import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.api.AddonContext
import scqffold.qfoldmod.api.QFoldAddon
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.gui.FeatureRegistry
import java.io.File

internal object AddonLoader {
    private const val ENTRYPOINT = "qfoldmod:addon"
    private val logger = LoggerFactory.getLogger("qfold-addons")

    fun load() {
        val containers = try {
            FabricLoader.getInstance().getEntrypointContainers(ENTRYPOINT, QFoldAddon::class.java)
        } catch (e: Throwable) {
            if (e is VirtualMachineError) throw e
            logger.error("Could not list addons", e)
            return
        }
        val managers = mutableMapOf<String, ConfigManager>()
        val addonsDir = File(ConfigManager.modSubDir, "addons")
        for (container in containers) {
            val modId = container.provider.metadata.id
            try {
                val configDir = File(addonsDir, modId).also { it.mkdirs() }
                val manager = managers.getOrPut(modId) {
                    ConfigManager(File(configDir, "config.json")).also { it.load() }
                }
                val dataDir = File(configDir, "data").also { it.mkdirs() }
                val context = AddonContext(modId, configDir, dataDir, manager)
                container.entrypoint.onInitialize(context)
                for ((category, featureCategory) in context.categories) {
                    if (AddonRegistry.register(category, featureCategory)) FeatureRegistry.ensureDefaults(category, featureCategory)
                }
                logger.info("Loaded addon from $modId (${context.categories.size} categories)")
            } catch (e: Throwable) {
                if (e is VirtualMachineError) throw e
                logger.error("Addon from $modId failed to initialize; skipped", e)
            }
        }
    }
}
