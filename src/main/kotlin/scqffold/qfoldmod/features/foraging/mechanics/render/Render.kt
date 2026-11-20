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
        dropdown = listOf(MoongladeMonochromeTerrain.feature, MoongladeHideCollisionless.feature)
    )

    val torrhusCanyon = Subfeature(
        name = "Torrhus Canyon",
        dropdown = listOf(TorrhusMonochromeTerrain.feature, TorrhusHideCollisionless.feature)
    )

    val feature = MainFeature(
        name = "Render",
        description = "Rendering tweaks on the foraging islands",
        scope = scope,
        dropdown = listOf(moongladeMarsh, torrhusCanyon)
    )

    private val monochromeTerrains = listOf(MoongladeMonochromeTerrain, TorrhusMonochromeTerrain)
    private val hideCollisionless = listOf(MoongladeHideCollisionless, TorrhusHideCollisionless)

    fun init() {
        monochromeTerrains.forEach { it.init() }
        hideCollisionless.forEach { it.init() }
    }

    @JvmStatic
    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (hideCollisionless.any { it.shouldHide(state) }) return HiddenModel(model)
        for (terrain in monochromeTerrains) {
            val wrapped = terrain.wrapModel(state, x, y, z, model)
            if (wrapped !== model) return wrapped
        }
        return model
    }

    @JvmStatic
    fun blockEntityColor(pos: BlockPos): Int {
        for (terrain in monochromeTerrains) {
            val color = terrain.blockEntityColor(pos)
            if (color != 0) return color
        }
        return 0
    }

    @JvmStatic
    fun flatEntityRenderType(): RenderType = Monochrome.flatEntityRenderType
}
