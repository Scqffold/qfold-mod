package scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.helix

import net.minecraft.world.level.block.Blocks
import scqffold.qfoldmod.features.foraging.mechanics.render.Region
import scqffold.qfoldmod.features.foraging.mechanics.render.TreeType
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.MonochromeTerrain

object HelixTrees : TreeType(
    parentScope = MonochromeTerrain.scope,
    id = "helix",
    name = "Helix",
    blocks = setOf(
        Blocks.STRIPPED_BIRCH_WOOD,
        Blocks.STRIPPED_MANGROVE_WOOD,
        Blocks.OAK_LEAVES,
        Blocks.JUNGLE_LEAVES,
    ),
    honeyBlocks = setOf(
        Blocks.STRIPPED_BIRCH_WOOD,
        Blocks.STRIPPED_MANGROVE_WOOD,
        Blocks.JUNGLE_LEAVES,
        Blocks.BIRCH_FENCE,
        Blocks.HONEYCOMB_BLOCK,
        Blocks.HONEY_BLOCK,
        Blocks.BEE_NEST,
    ),
    honeyRegions = listOf(
        Region.of(-549, -505, 106, 133, 246, 310),
        Region.of(-558, -550, 109, 129, 294, 310),
        Region.of(-563, -506, 134, 178, 249, 303),
        Region.of(-624, -607, 97, 117, 220, 241),
        Region.of(-556, -550, 119, 133, 278, 292),
    ),
    terrainResource = "/assets/qfold-mod/helix_terrain.txt",
)
