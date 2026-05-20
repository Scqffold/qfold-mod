package scqffold.qfoldmod.features

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.trackers.profit.ProfitTracker

object TrackerFeature {

    fun init() {
        ProfitTracker.init()
    }

    fun register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "tracker")) { graphics, _ ->
            ProfitTracker.tracker.draw(graphics)
        }
    }
}