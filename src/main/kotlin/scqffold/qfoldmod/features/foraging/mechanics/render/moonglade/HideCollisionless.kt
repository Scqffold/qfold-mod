package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.foraging.mechanics.render.Monochrome
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.gui.BoolSubfeature

object HideCollisionless {
    private val scope = Render.moongladeMarshScope.child("hideCollisionless")

    val feature = BoolSubfeature(
        name = "Hide Collisionless Blocks",
        description = "Hides blocks without collision, like vines, torches and grass",
        scope = scope
    )

    @Volatile private var active = false

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { sync(it) }
    }

    private fun sync(mc: Minecraft) {
        val newActive = Render.feature.value && feature.value && LocationUtils.mode == Render.MOONGLADE_MARSH_MODE
        if (newActive == active) return
        active = newActive
        mc.levelExtractor.allChanged()
    }

    fun shouldHide(state: BlockState): Boolean {
        if (!active) return false
        val block = state.block
        if (block is LiquidBlock || Monochrome.isAlwaysColored(block)) return false
        return Monochrome.isCollisionless(state)
    }
}
