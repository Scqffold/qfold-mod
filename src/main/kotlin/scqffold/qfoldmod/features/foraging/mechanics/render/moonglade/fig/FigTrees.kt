package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.fig

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import scqffold.qfoldmod.features.foraging.mechanics.render.Region
import scqffold.qfoldmod.features.foraging.mechanics.render.TreeType
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.HoneyTrees
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.MonochromeTerrain

private val FIG_BLOCKS: Set<Block> = setOf(
    Blocks.STRIPPED_SPRUCE_WOOD,
    Blocks.AZALEA_LEAVES,
)

object FigTrees : TreeType(
    parentScope = MonochromeTerrain.scope,
    id = "fig",
    name = "Fig",
    blocks = FIG_BLOCKS,
    honeyBlocks = FIG_BLOCKS + HoneyTrees.EXTRA_BLOCKS,
    honeyRegions = listOf(
        Region.of(-749, -720, 119, 138, 26, 54),
        Region.of(-622, -594, 113, 131, -3, 25),
        Region.of(-677, -649, 113, 132, -96, -68),
    ),
    terrainResource = "/assets/qfold-mod/fig_terrain.txt",
)
