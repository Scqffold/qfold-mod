package scqffold.qfoldmod.config

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.diana.DianaData
import scqffold.qfoldmod.config.diana.DianaPbs
import scqffold.qfoldmod.config.diana.DianaPrices
import scqffold.qfoldmod.config.diana.DianaSession
import scqffold.qfoldmod.config.dungeons.DungeonsClassXp
import scqffold.qfoldmod.config.dungeons.DungeonsPbs
import scqffold.qfoldmod.core.events.ListenerList
import scqffold.qfoldmod.core.events.Subscription
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class ConfigManager(private val configFile: File) {
    @PublishedApi
    internal var rootJson: JsonObject = JsonObject()

    private val changeListeners = ListenerList<(String) -> Unit>()
    private val pendingJson = AtomicReference<String?>()

    internal fun load() {
        rootJson = if (configFile.exists()) {
            try {
                gson.fromJson(configFile.readText(), JsonObject::class.java) ?: JsonObject()
            } catch (e: Exception) {
                backupUnreadable(configFile, e)
                JsonObject()
            }
        } else {
            JsonObject()
        }
        configFile.writeText(gson.toJson(rootJson))
    }

    fun <T> getValue(path: String, default: T): T =
        ConfigFileUtils.getValue(rootJson, path, default)

    internal fun <T> setValue(path: String, value: T) {
        ConfigFileUtils.setValue(rootJson, path, value)
        changeListeners.forEach { it(path) }
        saveToDisk()
    }

    fun onChange(listener: (path: String) -> Unit): Subscription = changeListeners.add(listener)

    inline fun <reified T> hasValue(path: String): Boolean = ConfigFileUtils.hasValue<T>(rootJson, path)

    internal inline fun <reified T> ensureValue(path: String, default: T) {
        if (!hasValue<T>(path)) setValue(path, default)
    }

    internal fun <T> loadAt(path: String, default: T, type: Class<T>): T {
        val defaultJson = gson.toJsonTree(default).asJsonObject
        val existing = getNestedObject(path)
        deepMergeJson(defaultJson, existing)
        ConfigFileUtils.setNestedObject(rootJson, path, defaultJson)
        saveToDisk()
        return gson.fromJson(defaultJson, type)
    }

    internal fun <T> saveAt(path: String, value: T) {
        val newJson = gson.toJsonTree(value).asJsonObject
        val merged = (getNestedObject(path)?.deepCopy() ?: JsonObject())
        deepMergeJson(merged, newJson)
        ConfigFileUtils.setNestedObject(rootJson, path, merged)
        saveToDisk()
    }

    private fun getNestedObject(path: String): JsonObject? {
        if (path.isEmpty()) return rootJson
        var node: JsonObject = rootJson
        for (part in path.split(".")) {
            val child = node.get(part) ?: return null
            if (!child.isJsonObject) return null
            node = child.asJsonObject
        }
        return node
    }

    private fun saveToDisk() {
        if (pendingJson.getAndSet(gson.toJson(rootJson)) != null) return
        try {
            saveExecutor.execute(::writePending)
        } catch (_: RejectedExecutionException) {
            writePending()
        }
    }

    private fun writePending() {
        val json = pendingJson.getAndSet(null) ?: return
        try {
            configFile.writeText(json)
        } catch (e: Exception) {
            logger.error("Could not save ${configFile.path}", e)
        }
    }

    data class GuiItem(val x: Int = 0, val y: Int = 0, val scale: Float = 1.0f)
    data class TrackerItem(val x: Int = 0, val y: Int = 0, val scale: Float = 1.0f, val hiddenLines: List<String> = emptyList())

    companion object {
        private val logger = LoggerFactory.getLogger("qfold-config")

        val gson: Gson = GsonBuilder().setPrettyPrinting().create()
        private val configDir = FabricLoader.getInstance().configDir.toFile()
        val modSubDir: File = File(configDir, "qfoldmod").also { it.mkdirs() }

        private val saveExecutor = Executors.newSingleThreadExecutor { r ->
            Thread(r, "qfold-config-save").apply { isDaemon = true }
        }

        val main = ConfigManager(File(modSubDir, "qfoldmod.json"))

        val masterToggles = ConfigScope("masterToggles")
        val runtimeToggles = ConfigScope("runtimeToggles")

        internal fun init() {
            main.load()
            ClientLifecycleEvents.CLIENT_STOPPING.register {
                saveExecutor.shutdown()
                saveExecutor.awaitTermination(5, TimeUnit.SECONDS)
            }

            DianaSession.init()
            DianaPrices.init()
            DianaData.init()
            DianaPbs.init()
            DungeonsPbs.init()
            DungeonsClassXp.init()
        }

        fun backupUnreadable(file: File, error: Exception) {
            val backup = File(file.parentFile, "${file.name}.broken-${System.currentTimeMillis()}")
            runCatching { file.copyTo(backup, overwrite = true) }
            logger.error("Could not read ${file.path}; kept a copy as ${backup.name} and reset it to defaults", error)
        }

        fun deepMergeJson(target: JsonObject, source: JsonObject?) {
            if (source == null) return
            for ((key, sourceElement) in source.entrySet()) {
                if (target.has(key)) {
                    val targetElement = target.get(key)
                    if (targetElement.isJsonObject && sourceElement.isJsonObject) {
                        deepMergeJson(targetElement.asJsonObject, sourceElement.asJsonObject)
                    } else {
                        target.add(key, sourceElement)
                    }
                } else {
                    target.add(key, sourceElement)
                }
            }
        }
    }
}
