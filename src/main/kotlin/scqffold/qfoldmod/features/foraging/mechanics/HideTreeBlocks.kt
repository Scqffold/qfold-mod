package scqffold.qfoldmod.features.foraging.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.EntityRenderHooks
import net.minecraft.world.entity.Display
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.MainSetting

object HideTreeBlocks : Feature() {
    private val scope = ForagingFeatures.scope.child("hideTreeBlocks")

    override val setting = MainSetting(
        name = "Hide Floating Tree Blocks",
        description = "Hide the floating tree blocks that spawn while cutting trees",
        scope = scope
    )

    private val FIG_BLOCKS: Set<Block> = setOf(
        Blocks.STRIPPED_SPRUCE_WOOD,
        Blocks.AZALEA_LEAVES,
    )
    private val MANGROVE_BLOCKS: Set<Block> = setOf(
        Blocks.MANGROVE_WOOD,
        Blocks.MANGROVE_LEAVES,
    )
    private val HELIX_BLOCKS: Set<Block> = setOf(
        Blocks.STRIPPED_BIRCH_WOOD,
        Blocks.STRIPPED_MANGROVE_WOOD,
        Blocks.OAK_LEAVES,
    )

    private val BLOCKS_BY_MODE: Map<String, Set<Block>> = mapOf(
        "foraging_2" to FIG_BLOCKS + MANGROVE_BLOCKS,
        "foraging_3" to HELIX_BLOCKS,
    )

    override fun onStart() {
        track(EntityRenderHooks.hideEntity.add(::shouldHide))
    }

    private fun shouldHide(entity: Entity): Boolean {
        if (entity !is Display.BlockDisplay) return false
        if (!active) return false
        val blocks = BLOCKS_BY_MODE[LocationUtils.mode] ?: return false
        return entity.blockState.block in blocks
    }
}