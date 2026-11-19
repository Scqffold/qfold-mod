package scqffold.qfoldmod.features.foraging.mechanics.render

import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.HideCollisionless
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.MonochromeTerrain
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.Subfeature

object Render {
    private val scope = ForagingFeatures.scope.child("render")
    val torrhusCanyonScope = scope.child("torrhusCanyon")

    const val TORRHUS_CANYON_MODE = "foraging_3"

    val moongladeMarsh = Subfeature(
        name = "Moonglade Marsh",
        description = "Rendering tweaks for Moonglade Marsh"
    )

    val torrhusCanyon = Subfeature(
        name = "Torrhus Canyon",
        description = "Rendering tweaks for Torrhus Canyon",
        dropdown = listOf(MonochromeTerrain.feature, HideCollisionless.feature)
    )

    val feature = MainFeature(
        name = "Render",
        description = "Rendering tweaks on the foraging islands",
        scope = scope,
        dropdown = listOf(moongladeMarsh, torrhusCanyon)
    )

    fun init() {
        MonochromeTerrain.init()
        HideCollisionless.init()
    }

    @JvmStatic
    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (HideCollisionless.shouldHide(state)) return HiddenModel(model)
        return MonochromeTerrain.wrapModel(state, x, y, z, model)
    }
}
