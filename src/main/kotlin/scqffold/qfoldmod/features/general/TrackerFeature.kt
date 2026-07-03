package scqffold.qfoldmod.features.general

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.DianaConfig
import scqffold.qfoldmod.features.diana.hud.MobTracker
import scqffold.qfoldmod.features.diana.hud.ProfitTracker
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.hud.HudRegistry

object TrackerFeature {

    private var isDianaMasterEnabled = false

    fun init() {
        isDianaMasterEnabled = ConfigManager.mainConfig.masterToggles.diana
        ProfitTracker.init()
        MobTracker.init()
        BurrowSpeedFeature.init()

        if (isDianaMasterEnabled) {
            HudRegistry.register(HudRegistry.HudEntry(
                id = "profit_tracker",
                name = "Profit Tracker",
                isEnabled = { ConfigManager.mainConfig.runtimeToggles.diana.profitTracker },
                getX = { DianaConfig.guiConfig.profitTracker.x },
                getY = { DianaConfig.guiConfig.profitTracker.y },
                getScale = { DianaConfig.guiConfig.profitTracker.scale },
                setPosition = { x, y, scale ->
                    ProfitTracker.tracker.x = x
                    ProfitTracker.tracker.y = y
                    ProfitTracker.tracker.scale = scale
                    DianaConfig.saveDianaGuiConfig(
                        DianaConfig.guiConfig.copy(
                            profitTracker = DianaConfig.guiConfig.profitTracker.copy(x = x, y = y, scale = scale)
                        )
                    )
                },
                getWidth = { ProfitTracker.tracker.width },
                getHeight = { ProfitTracker.tracker.height }
            ))

            HudRegistry.register(HudRegistry.HudEntry(
                id = "mob_tracker",
                name = "Mob Tracker",
                isEnabled = { ConfigManager.mainConfig.runtimeToggles.diana.mobTracker },
                getX = { DianaConfig.guiConfig.mobTracker.x },
                getY = { DianaConfig.guiConfig.mobTracker.y },
                getScale = { DianaConfig.guiConfig.mobTracker.scale },
                setPosition = { x, y, scale ->
                    DianaConfig.saveDianaGuiConfig(
                        DianaConfig.guiConfig.copy(
                            mobTracker = DianaConfig.guiConfig.mobTracker.copy(x = x, y = y, scale = scale)
                        )
                    )
                    MobTracker.tracker.x = x
                    MobTracker.tracker.y = y
                    MobTracker.tracker.scale = scale
                },
                getWidth = { MobTracker.tracker.width },
                getHeight = { MobTracker.tracker.height }
            ))
        }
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