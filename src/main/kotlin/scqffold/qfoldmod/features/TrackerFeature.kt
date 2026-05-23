package scqffold.qfoldmod.features

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.trackers.mob.MobTracker
import scqffold.qfoldmod.trackers.profit.ProfitTracker

object TrackerFeature {

    var profitTrackerEnabled = false
    var mobTrackerEnabled = false

    fun init() {
        ProfitTracker.init()
        MobTracker.init()
        BurrowSpeedFeature.init()

        val config = ConfigManager.loadGuiConfig()
        profitTrackerEnabled = config.profitTracker.enabled
        mobTrackerEnabled = config.mobTracker.enabled
    }

    fun register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "tracker")) { graphics, _ ->
            if (profitTrackerEnabled) ProfitTracker.tracker.draw(graphics)
        }
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "mob_tracker")) { graphics, _ ->
            if (mobTrackerEnabled) MobTracker.tracker.draw(graphics)
        }
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "burrow_speed_tracker")) { graphics, _ ->
            BurrowSpeedFeature.draw(graphics)
        }
    }
}