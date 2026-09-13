package scqffold.qfoldmod.features.diana.mechanics

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.diana.DianaFeatures
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.core.utils.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.features.diana.data.DianaBurrowEvent
import scqffold.qfoldmod.hud.HudAnchor
import scqffold.qfoldmod.hud.HudRegistry

object BurrowSpeedFeature {

    private var hasDugSinceStart = false
    private var lastBurrowSessionTime = 0L
    private var displayExpiryTime = 0L
    private var displayString = ""

    private val dx get() = DianaFeatures.currentConfig.burrowSpeedTracker.x
    private val dy get() = DianaFeatures.currentConfig.burrowSpeedTracker.y
    private val scale get() = DianaFeatures.currentConfig.burrowSpeedTracker.scale

    private fun screenX() = HudTextRendererUtils.screenWidth() / 2 + dx
    private fun screenY() = HudTextRendererUtils.screenHeight() / 2 + dy

    fun init() {
        HudRegistry.register(HudRegistry.HudEntry(
            id = "burrow_speed_tracker",
            name = "Burrow Speed",
            anchor = HudAnchor.CENTER,
            isEnabled = { ConfigManager.mainConfig.runtimeToggles.diana.burrowSpeed },
            getX = { screenX() },
            getY = { screenY() },
            getScale = { scale },
            setPosition = { x, y, s ->
                val newDx = x - HudTextRendererUtils.screenWidth() / 2
                val newDy = y - HudTextRendererUtils.screenHeight() / 2
                DianaFeatures.save(
                    DianaFeatures.currentConfig.copy(
                        burrowSpeedTracker = DianaFeatures.currentConfig.burrowSpeedTracker.copy(
                            x = newDx, y = newDy, scale = s
                        )
                    )
                )
            },
            getWidth = {
                val text = displayString.ifEmpty { "§f0.00" }
                (HudTextRendererUtils.textRenderer.width(text) * scale).toInt()
            },
            getHeight = { (HudTextRendererUtils.textRenderer.lineHeight * scale).toInt() }
        ))

        onEvent<DianaBurrowEvent> { event ->
            onBurrowDug(event.activeTimeMs)
        }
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

    fun draw(graphics: GuiGraphicsExtractor) {
        val text = displayString.ifEmpty { "§f0.00" }

        if (HudRegistry.isEditing) {
            drawText(graphics, text)
            return
        }
        if (!hasDugSinceStart) return
        if (System.currentTimeMillis() > displayExpiryTime) return
        drawText(graphics, text)
    }

    private fun drawText(graphics: GuiGraphicsExtractor, text: String) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.scale(scale, scale)
        val drawX = (screenX() / scale).toInt() - HudTextRendererUtils.textRenderer.width(text) / 2
        val drawY = (screenY() / scale).toInt() - HudTextRendererUtils.textRenderer.lineHeight / 2
        HudTextRendererUtils.drawText(graphics, text, drawX, drawY)
        pose.popMatrix()
    }
}