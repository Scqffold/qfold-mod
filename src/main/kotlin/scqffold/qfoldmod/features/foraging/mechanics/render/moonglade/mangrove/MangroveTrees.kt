package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.mangrove

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.features.foraging.mechanics.render.Region
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.HoneyTrees
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.MonochromeTerrain
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.Subfeature

object MangroveTrees {
    private val scope = MonochromeTerrain.scope.child("mangrove")

    val showMangroveTrees = BoolSubfeature(
        name = "Show Mangrove Trees",
        description = "Keeps mangrove trees in their normal colors",
        scope = scope,
        key = "showMangroveTrees",
        default = true
    )

    val showHoneyTrees = BoolSubfeature(
        name = "Show Honey Trees",
        description = "Keeps the unbreakable mangrove honey trees in their normal colors",
        scope = scope,
        key = "showHoneyTrees",
        default = true
    )

    val feature = Subfeature(
        name = "Mangrove",
        description = "Mangrove tree options",
        dropdown = listOf(showMangroveTrees, showHoneyTrees)
    )

    @JvmField
    val BLOCKS: Set<Block> = setOf(
        Blocks.MANGROVE_WOOD,
        Blocks.MANGROVE_LEAVES,
    )

    private val HONEY_REGIONS: List<Region> = listOf(
        Region.of(-625, -596, 93, 115, 82, 110),
        Region.of(-620, -601, 86, 102, 24, 39),
        Region.of(-731, -709, 92, 112, 26, 46),
    )

    private val HONEY_BLOCKS: Set<Block> = BLOCKS + HoneyTrees.EXTRA_BLOCKS

    @JvmStatic
    fun inHoneyRegion(x: Int, y: Int, z: Int): Boolean = HONEY_REGIONS.any { it.contains(x, y, z) }

    @JvmStatic
    fun isHoneyBlock(state: BlockState, x: Int, y: Int, z: Int): Boolean =
        state.block in HONEY_BLOCKS && inHoneyRegion(x, y, z)
}
