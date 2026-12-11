package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.core.BlockPos
import scqffold.qfoldmod.core.events.ListenerList

object BlockEntityRenderHooks {
    class FlatColor(val argb: Int, val renderType: RenderType)

    // Chests and heads: draw with this flat color/render type instead of their texture.
    val flatColor = ListenerList<(BlockPos) -> FlatColor?>()

    @JvmStatic
    fun flatColor(pos: BlockPos): FlatColor? = flatColor.firstNotNullOrNull { it(pos) }
}
