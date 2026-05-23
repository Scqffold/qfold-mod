package scqffold.qfoldmod.features

import net.minecraft.client.gui.GuiGraphics
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.trackers.profit.ProfitData
import scqffold.qfoldmod.utils.HudTextRendererUtils
import scqffold.qfoldmod.utils.NumberFormatUtils

object BurrowSpeedFeature {

    private var featureEnabled = false
    private var configY: Int? = null
    private var lastBurrowSessionTime = 0L
    private var displayString = ""
    private var displayExpiryTime = 0L
    private var hasDugSinceStart = false

    fun init() {
        val config = ConfigManager.loadGuiConfig()
        featureEnabled = config.burrowSpeedTracker.enabled
        configY = config.burrowSpeedTracker.y
        resetSession()
    }

    fun onTrackerStart() {
        hasDugSinceStart = false
    }

    fun onBurrowDug(currentSessionMs: Long) {
        if (!featureEnabled) return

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
        if (!featureEnabled || !TrackerState.isRunning || !hasDugSinceStart) return
        if (System.currentTimeMillis() > displayExpiryTime) return

        val finalY = configY ?: (HudTextRendererUtils.screenHeight() / 2 + 20)
        HudTextRendererUtils.drawTextCenteredX(graphics, displayString, finalY)
    }
}