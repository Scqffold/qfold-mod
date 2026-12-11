package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.core.events.ListenerList

// Runs on mesher worker threads (vanilla SectionCompiler and Sodium).
object ChunkMeshHooks {
    val modelWrappers = ListenerList<(BlockState, Int, Int, Int, BlockStateModel) -> BlockStateModel>()

    @JvmStatic
    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel =
        modelWrappers.fold(model) { acc, wrapper -> wrapper(state, x, y, z, acc) }
}
