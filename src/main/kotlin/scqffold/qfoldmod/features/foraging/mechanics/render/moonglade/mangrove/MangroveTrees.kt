package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.mangrove

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import scqffold.qfoldmod.features.foraging.mechanics.render.Region
import scqffold.qfoldmod.features.foraging.mechanics.render.TreeType
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.HoneyTrees
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.MonochromeTerrain

private val MANGROVE_BLOCKS: Set<Block> = setOf(
    Blocks.MANGROVE_WOOD,
    Blocks.MANGROVE_LEAVES,
)

object MangroveTrees : TreeType(
    parentScope = MonochromeTerrain.scope,
    id = "mangrove",
    name = "Mangrove",
    blocks = MANGROVE_BLOCKS,
    honeyBlocks = MANGROVE_BLOCKS + HoneyTrees.EXTRA_BLOCKS,
    honeyRegions = listOf(
        Region.of(-625, -596, 93, 115, 82, 110),
        Region.of(-620, -601, 86, 102, 24, 39),
        Region.of(-731, -709, 92, 112, 26, 46),
    ),
    terrainResource = "/assets/qfold-mod/mangrove_terrain.txt",
)
