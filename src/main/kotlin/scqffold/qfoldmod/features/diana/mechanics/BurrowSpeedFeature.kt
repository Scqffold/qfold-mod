package scqffold.qfoldmod.features.diana.mechanics

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.DianaConfig
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.core.utils.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.NumberFormatUtils

object BurrowSpeedFeature {

    private var hasDugSinceStart = false
    private var lastBurrowSessionTime = 0L
    private var displayExpiryTime = 0L
    private var displayString = ""
    private var configY: Int? = null

    fun init() {
        val dianaConfig = DianaConfig.loadDianaGuiConfig()
        configY = dianaConfig.burrowSpeedTracker.y
    }

    fun register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "burrow_speed_tracker")) { graphics, _ ->
            if (!ConfigManager.mainConfig.runtimeToggles.diana.burrowSpeed) return@addLast
            draw(graphics)
        }
    }

    fun onTrackerStart() {
        hasDugSinceStart = false
    }

    fun onBurrowDug(currentSessionMs: Long) {
        if (!ConfigManager.mainConfig.runtimeToggles.diana.burrowSpeed) return

        val realWorldTime = System.currentTimeMillis()
        val persistentBurrowCount = ProfitData.getBurrows()

        if (!hasDugSinceStart) {
            hasDugSinceStart = true
            displayString = "§f0.00"
        } else if (lastBurrowSessionTime != 0L && persistentBurrowCount > 0) {
            val currentBurrowSplit = currentSessionMs - lastBurrowSessionTime
            val avgMsPerBurrow = lastBurrowSessionTime / persistentBurrowCount
            val diffFromAvg = currentBurrowSplit - avgMsPerBurrow
            displayString = NumberFormatUtils.formatTimeSplit(diffFromAvg)
        }
        displayExpiryTime = realWorldTime + 1000L
        lastBurrowSessionTime = currentSessionMs
    }

    fun resetSession() {
        lastBurrowSessionTime = 0L
        displayString = ""
        displayExpiryTime = 0L
        hasDugSinceStart = false
    }

    fun draw(graphics: GuiGraphics) {
        if (!hasDugSinceStart) return
        if (System.currentTimeMillis() > displayExpiryTime) return

        val finalY = configY ?: (HudTextRendererUtils.screenHeight() / 2 + 20)
        HudTextRendererUtils.drawTextCenteredX(graphics, displayString, finalY)
    }
}