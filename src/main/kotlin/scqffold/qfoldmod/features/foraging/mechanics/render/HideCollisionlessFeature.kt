package scqffold.qfoldmod.features.foraging.mechanics.render

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.gui.BoolSubfeature

abstract class HideCollisionlessFeature(scope: ConfigScope, private val mode: String) {
    val feature = BoolSubfeature(
        name = "Hide Collisionless Blocks",
        description = "Hides blocks without collision boxes, like vines, torches and grass",
        scope = scope
    )

    @Volatile private var active = false

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { sync(it) }
    }

    private fun sync(mc: Minecraft) {
        val newActive = Render.feature.value && feature.value && LocationUtils.mode == mode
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
