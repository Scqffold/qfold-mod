package scqffold.qfoldmod.features.foraging.mechanics.render

import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.QFoldMod
import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.Subfeature

abstract class TreeType(
    parentScope: ConfigScope,
    val id: String,
    name: String,
    val blocks: Set<Block>,
    private val honeyBlocks: Set<Block>,
    private val honeyRegions: List<Region>,
    terrainResource: String,
) {
    private val scope = parentScope.child(id)

    val showTrees = BoolSubfeature(
        name = "Show $name Trees",
        scope = scope,
        key = "show${name}Trees",
        default = true
    )

    val showHoneyTrees = BoolSubfeature(
        name = "Show Honey Trees",
        scope = scope,
        key = "showHoneyTrees",
        default = true
    )

    val feature = Subfeature(
        name = name,
        dropdown = listOf(showTrees, showHoneyTrees)
    )

    private val terrain: LongOpenHashSet = loadTerrain(terrainResource)

    fun isListed(x: Int, y: Int, z: Int): Boolean = terrain.contains(BlockPos.asLong(x, y, z))

    @Volatile var keepTrees = true
        private set
    @Volatile var keepHoney = true
        private set

    fun sync(): Boolean {
        val newKeepTrees = showTrees.value
        val newKeepHoney = showHoneyTrees.value
        val changed = newKeepTrees != keepTrees || newKeepHoney != keepHoney
        keepTrees = newKeepTrees
        keepHoney = newKeepHoney
        return changed
    }

    fun inHoneyRegion(x: Int, y: Int, z: Int): Boolean = honeyRegions.any { it.contains(x, y, z) }

    fun isHoneyBlock(state: BlockState, x: Int, y: Int, z: Int): Boolean =
        state.block in honeyBlocks && inHoneyRegion(x, y, z)

    private fun loadTerrain(resource: String): LongOpenHashSet {
        val set = LongOpenHashSet()
        val stream = TreeType::class.java.getResourceAsStream(resource)
        if (stream == null) {
            QFoldMod.logger.warn("Monochrome Terrain: missing $resource")
            return set
        }
        stream.bufferedReader().useLines { lines ->
            lines.forEachIndexed { i, line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty()) return@forEachIndexed
                val parts = trimmed.split(Regex("\\s+")).mapNotNull { it.toIntOrNull() }
                if (parts.size == 3) set.add(BlockPos.asLong(parts[0], parts[1], parts[2]))
                else QFoldMod.logger.warn("Monochrome Terrain: bad line ${i + 1} in $resource: '$line'")
            }
        }
        return set
    }
}
