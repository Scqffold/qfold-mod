package scqffold.qfoldmod.features.foraging.mechanics.render

import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.Subfeature
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.HideCollisionless as MoongladeHideCollisionless
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.MonochromeTerrain as MoongladeMonochromeTerrain
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.HideCollisionless as TorrhusHideCollisionless
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.MonochromeTerrain as TorrhusMonochromeTerrain

object Render {
    private val scope = ForagingFeatures.scope.child("render")
    val moongladeMarshScope = scope.child("moongladeMarsh")
    val torrhusCanyonScope = scope.child("torrhusCanyon")

    const val MOONGLADE_MARSH_MODE = "foraging_2"
    const val TORRHUS_CANYON_MODE = "foraging_3"

    val moongladeMarsh = Subfeature(
        name = "Moonglade Marsh",
        description = "Rendering tweaks for Moonglade Marsh",
        dropdown = listOf(MoongladeMonochromeTerrain.feature, MoongladeHideCollisionless.feature)
    )

    val torrhusCanyon = Subfeature(
        name = "Torrhus Canyon",
        description = "Rendering tweaks for Torrhus Canyon",
        dropdown = listOf(TorrhusMonochromeTerrain.feature, TorrhusHideCollisionless.feature)
    )

    val feature = MainFeature(
        name = "Render",
        description = "Rendering tweaks on the foraging islands",
        scope = scope,
        dropdown = listOf(moongladeMarsh, torrhusCanyon)
    )

    fun init() {
        MoongladeMonochromeTerrain.init()
        MoongladeHideCollisionless.init()
        TorrhusMonochromeTerrain.init()
        TorrhusHideCollisionless.init()
    }

    @JvmStatic
    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (MoongladeHideCollisionless.shouldHide(state) || TorrhusHideCollisionless.shouldHide(state)) {
            return HiddenModel(model)
        }
        val wrapped = MoongladeMonochromeTerrain.wrapModel(state, x, y, z, model)
        if (wrapped !== model) return wrapped
        return TorrhusMonochromeTerrain.wrapModel(state, x, y, z, model)
    }

    @JvmStatic
    fun blockEntityColor(pos: BlockPos): Int {
        val color = MoongladeMonochromeTerrain.blockEntityColor(pos)
        return if (color != 0) color else TorrhusMonochromeTerrain.blockEntityColor(pos)
    }

    @JvmStatic
    fun flatEntityRenderType(): RenderType = Monochrome.flatEntityRenderType
}
