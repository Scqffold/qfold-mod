package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.fig

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.features.foraging.mechanics.render.Region
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.HoneyTrees
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.MonochromeTerrain
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.Subfeature

object FigTrees {
    private val scope = MonochromeTerrain.scope.child("fig")

    val showFigTrees = BoolSubfeature(
        name = "Show Fig Trees",
        description = "Keeps fig trees in their normal colors",
        scope = scope,
        key = "showFigTrees",
        default = true
    )

    val showHoneyTrees = BoolSubfeature(
        name = "Show Honey Trees",
        description = "Keeps the unbreakable fig honey trees in their normal colors",
        scope = scope,
        key = "showHoneyTrees",
        default = true
    )

    val feature = Subfeature(
        name = "Fig",
        description = "Fig tree options",
        dropdown = listOf(showFigTrees, showHoneyTrees)
    )

    @JvmField
    val BLOCKS: Set<Block> = setOf(
        Blocks.STRIPPED_SPRUCE_WOOD,
        Blocks.AZALEA_LEAVES,
    )

    private val HONEY_REGIONS: List<Region> = listOf(
        Region.of(-749, -720, 119, 138, 26, 54),
        Region.of(-622, -594, 113, 131, -3, 25),
        Region.of(-677, -649, 113, 132, -96, -68),
    )

    private val HONEY_BLOCKS: Set<Block> = BLOCKS + HoneyTrees.EXTRA_BLOCKS

    @JvmStatic
    fun inHoneyRegion(x: Int, y: Int, z: Int): Boolean = HONEY_REGIONS.any { it.contains(x, y, z) }

    @JvmStatic
    fun isHoneyBlock(state: BlockState, x: Int, y: Int, z: Int): Boolean =
        state.block in HONEY_BLOCKS && inHoneyRegion(x, y, z)
}
