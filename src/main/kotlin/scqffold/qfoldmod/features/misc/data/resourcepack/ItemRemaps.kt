package scqffold.qfoldmod.features.misc.data.resourcepack

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap

object ItemRemaps {
    private val LOGGER = LoggerFactory.getLogger("QFoldMod/ResourcePack/Remaps")

    class Entry(val item: String?)
    class Result(val newItem: String, val previousItem: String?)
    private class Resolved(val entry: Entry, val modelId: Identifier)

    private val gson = GsonBuilder().setPrettyPrinting().create()
    private val file: Path = FabricLoader.getInstance().configDir
        .resolve("qfoldmod").resolve("resources").resolve("item_remaps.json")
    private val remaps = ConcurrentHashMap<String, Resolved>()

    init { load() }

    fun isEmpty(): Boolean = remaps.isEmpty()
    fun modelFor(skyblockId: String): Identifier? = remaps[skyblockId]?.modelId

    fun set(skyblockId: String, rawItem: String): Result? {
        val id = parseItemId(rawItem) ?: return null
        val previous = remaps.put(skyblockId, Resolved(Entry(id.toString()), id))?.entry?.item
        save()
        return Result(id.toString(), previous)
    }

    fun remove(skyblockId: String): String? {
        val removed = remaps.remove(skyblockId) ?: return null
        save()
        return removed.entry.item
    }

    private fun parseItemId(raw: String?): Identifier? {
        if (raw.isNullOrBlank()) return null
        val id = Identifier.tryParse(if (':' in raw) raw else "minecraft:$raw") ?: return null
        return if (BuiltInRegistries.ITEM.containsKey(id) && id.path != "air") id else null
    }

    private fun load() {
        if (!Files.exists(file)) return
        try {
            val type = object : TypeToken<Map<String, Entry>>() {}.type
            val loaded: Map<String, Entry> =
                Files.newBufferedReader(file).use { gson.fromJson(it, type) } ?: return
            loaded.forEach { (sbId, entry) ->
                val id = parseItemId(entry.item)
                if (id == null) LOGGER.warn("Ignoring remap for {}: invalid item '{}'", sbId, entry.item)
                else remaps[sbId] = Resolved(Entry(id.toString()), id)
            }
        } catch (e: Exception) {
            LOGGER.error("Failed to read item remaps", e)
        }
    }

    private fun save() {
        Files.createDirectories(file.parent)
        Files.writeString(file, gson.toJson(remaps.toSortedMap().mapValues { it.value.entry }))
    }
}