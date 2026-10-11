package scqffold.qfoldmod.features.misc.data.resourcepack

import net.fabricmc.loader.api.FabricLoader
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArraySet

object ItemWhitelist {
    private val file: Path = FabricLoader.getInstance().configDir
        .resolve("qfoldmod").resolve("resources").resolve("item_whitelist.txt")

    private val ids: MutableSet<String> = CopyOnWriteArraySet(load())

    operator fun contains(skyblockId: String): Boolean = skyblockId in ids

    fun add(skyblockId: String): Boolean {
        if (skyblockId.isBlank()) return false
        val added = ids.add(skyblockId)
        if (added) save()
        return added
    }

    fun remove(skyblockId: String): Boolean {
        val removed = ids.remove(skyblockId)
        if (removed) save()
        return removed
    }

    private fun load(): Set<String> {
        if (!Files.exists(file)) return emptySet()
        return Files.readAllLines(file).map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    private fun save() {
        Files.createDirectories(file.parent)
        Files.write(file, ids.sorted())
    }
}