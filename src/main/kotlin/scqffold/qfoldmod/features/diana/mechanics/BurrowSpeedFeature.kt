package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.minecraft.client.gui.GuiGraphicsExtractor
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.data.DianaBurrowEvent
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.hud.HudAnchor
import scqffold.qfoldmod.hud.HudRegistry

object BurrowSpeedFeature : Feature() {
    private val scope = DianaFeatures.scope.child("burrowSpeed")

    @Volatile
    var config: Config = Config()
        private set

    data class Config(
        val position: ConfigManager.GuiItem = ConfigManager.GuiItem()
    )

    override val setting = MainSetting(
        name = "Burrow Speed",
        description = "Shows last burrow to average time comparison",
        scope = scope
    )

    private var hasDugSinceStart = false
    private var lastBurrowSessionTime = 0L
    private var displayExpiryTime = 0L
    private var displayString = ""

    private val dx get() = config.position.x
    private val dy get() = config.position.y
    private val scale get() = config.position.scale

    private fun screenX() = HudTextRendererUtils.screenWidth() / 2 + dx
    private fun screenY() = HudTextRendererUtils.screenHeight() / 2 + dy

    fun saveGuiPosition(x: Int, y: Int, s: Float) {
        val current = scope.load(Config(), Config::class.java)
        val updated = current.copy(position = ConfigManager.GuiItem(x, y, s))
        scope.save(updated)
        config = updated
    }

    override fun onStart() {
        config = scope.load(Config(), Config::class.java)

        track(HudRegistry.registerElement(
            id = "burrow_speed_tracker",
            name = "Burrow Speed",
            anchor = HudAnchor.CENTER,
            feature = setting,
            getX = { screenX() },
            getY = { screenY() },
            getScale = { scale },
            setPosition = { x, y, s ->
                saveGuiPosition(
                    x - HudTextRendererUtils.screenWidth() / 2,
                    y - HudTextRendererUtils.screenHeight() / 2,
                    s
                )
            },
            getWidth = {
                val text = displayString.ifEmpty { "§f0.00" }
                (HudTextRendererUtils.textRenderer.width(text) * scale).toInt()
            },
            getHeight = { (HudTextRendererUtils.textRenderer.lineHeight * scale).toInt() },
            draw = { graphics -> draw(graphics) }
        ))

        track(onEvent<DianaBurrowEvent> { event ->
            onBurrowDug(event.activeTimeMs)
        })
    }

    override fun onStop() {
        resetSession()
    }

    fun onTrackerStart() {
        hasDugSinceStart = false
    }

    fun onBurrowDug(currentSessionMs: Long) {
        if (!active) return
        if (DianaTrackerState.isStopped) return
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