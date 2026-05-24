package scqffold.qfoldmod.features.general

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.features.diana.hud.MobTracker
import scqffold.qfoldmod.features.diana.hud.ProfitTracker

object TrackerFeature {

    private var isDianaMasterEnabled = false

    fun init() {
        isDianaMasterEnabled = ConfigManager.mainConfig.masterToggles.diana
        ProfitTracker.init()
        MobTracker.init()
    }

    fun register() {
        if (isDianaMasterEnabled) {
            HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "profit_tracker")) { graphics, _ ->
                if (!ConfigManager.mainConfig.runtimeToggles.diana.profitTracker) return@addLast
                ProfitTracker.tracker.draw(graphics)
            }
            HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "mob_tracker")) { graphics, _ ->
                if (!ConfigManager.mainConfig.runtimeToggles.diana.mobTracker) return@addLast
                MobTracker.tracker.draw(graphics)
            }
        }
    }
}