package scqffold.qfoldmod.features.foraging.mechanics.render

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.core.events.ClientTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.BlockEntityRenderHooks
import scqffold.qfoldmod.core.mixinhelpers.ChunkMeshHooks
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.SubSetting
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.HideCollisionless as MoongladeHideCollisionless
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.MonochromeTerrain as MoongladeMonochromeTerrain
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.HideCollisionless as TorrhusHideCollisionless
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.MonochromeTerrain as TorrhusMonochromeTerrain

object Render : Feature() {
    private val scope = ForagingFeatures.scope.child("render")
    val moongladeMarshScope = scope.child("moongladeMarsh")
    val torrhusCanyonScope = scope.child("torrhusCanyon")

    const val MOONGLADE_MARSH_MODE = "foraging_2"
    const val TORRHUS_CANYON_MODE = "foraging_3"

    val moongladeMarsh = SubSetting(
        name = "Moonglade Marsh",
        dropdown = listOf(MoongladeMonochromeTerrain.feature, MoongladeHideCollisionless.feature)
    )

    val torrhusCanyon = SubSetting(
        name = "Torrhus Canyon",
        dropdown = listOf(TorrhusMonochromeTerrain.feature, TorrhusHideCollisionless.feature)
    )

    override val setting = MainSetting(
        name = "Render",
        description = "Rendering tweaks on the foraging islands",
        scope = scope,
        dropdown = listOf(moongladeMarsh, torrhusCanyon)
    )

    private val monochromeTerrains = listOf(MoongladeMonochromeTerrain, TorrhusMonochromeTerrain)
    private val hideCollisionless = listOf(MoongladeHideCollisionless, TorrhusHideCollisionless)

    override fun onStart() {
        track(onEvent<ClientTickEvent> {
            if (!active) return@onEvent
            val mc = Minecraft.getInstance()
            monochromeTerrains.forEach { it.sync(mc) }
            hideCollisionless.forEach { it.sync(mc) }
        })
        track(ChunkMeshHooks.modelWrappers.add(::wrapModel))
        track(BlockEntityRenderHooks.flatColor.add { pos ->
            blockEntityColor(pos).takeIf { it != 0 }?.let { BlockEntityRenderHooks.FlatColor(it, Monochrome.flatEntityRenderType) }
        })
    }

    override fun onStop() {
        var changed = false
        monochromeTerrains.forEach { if (it.deactivate()) changed = true }
        hideCollisionless.forEach { if (it.deactivate()) changed = true }
        if (changed) Minecraft.getInstance().levelExtractor.allChanged()
    }

    private fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (hideCollisionless.any { it.shouldHide(state) }) return HiddenModel(model)
        for (terrain in monochromeTerrains) {
            val wrapped = terrain.wrapModel(state, x, y, z, model)
            if (wrapped !== model) return wrapped
        }
        return model
    }

    private fun blockEntityColor(pos: BlockPos): Int {
        for (terrain in monochromeTerrains) {
            val color = terrain.blockEntityColor(pos)
            if (color != 0) return color
        }
        return 0
    }
}
