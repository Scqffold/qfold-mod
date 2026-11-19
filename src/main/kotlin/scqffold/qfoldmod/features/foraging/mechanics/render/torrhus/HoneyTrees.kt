package scqffold.qfoldmod.features.foraging.mechanics.render.torrhus

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState

object HoneyTrees {
    private class Region(
        val minX: Int, val maxX: Int,
        val minY: Int, val maxY: Int,
        val minZ: Int, val maxZ: Int,
    ) {
        fun contains(x: Int, y: Int, z: Int): Boolean =
            x in minX..maxX && y in minY..maxY && z in minZ..maxZ

        companion object {
            fun of(x1: Int, x2: Int, y1: Int, y2: Int, z1: Int, z2: Int) = Region(
                minOf(x1, x2), maxOf(x1, x2),
                minOf(y1, y2), maxOf(y1, y2),
                minOf(z1, z2), maxOf(z1, z2),
            )
        }
    }

    private val REGIONS: List<Region> = listOf(
        Region.of(-549, -505, 106, 133, 246, 310),
        Region.of(-558, -550, 109, 129, 294, 310),
        Region.of(-563, -506, 134, 178, 249, 303),
        Region.of(-624, -607, 97, 117, 220, 241),
        Region.of(-556, -550, 119, 133, 278, 292),
    )

    private val HONEY_BLOCKS: Set<Block> = setOf(
        Blocks.STRIPPED_BIRCH_WOOD,
        Blocks.STRIPPED_MANGROVE_WOOD,
        Blocks.JUNGLE_LEAVES,
        Blocks.BIRCH_FENCE,
        Blocks.HONEYCOMB_BLOCK,
        Blocks.HONEY_BLOCK,
        Blocks.BEE_NEST,
    )

    @JvmStatic
    fun inRegion(x: Int, y: Int, z: Int): Boolean = REGIONS.any { it.contains(x, y, z) }

    @JvmStatic
    fun isHoneyBlock(state: BlockState, x: Int, y: Int, z: Int): Boolean =
        state.block in HONEY_BLOCKS && inRegion(x, y, z)
}
