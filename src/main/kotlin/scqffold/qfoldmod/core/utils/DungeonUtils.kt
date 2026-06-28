package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker

object DungeonUtils {

    var phase2StartTick: Long = -1L
        private set

    fun init() {
        ServerTickEvent.register {
            if (phase2StartTick != -1L) {
                if (!LocationUtils.currentArea.contains("Catacombs", ignoreCase = true)) {
                    reset()
                }
            }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun triggerPhase2Start() {
        phase2StartTick = LastBreathTracker.currentServerWorldTick
    }

    fun triggerPhase2End() {
        ChatUtils.sendMessage("§Phase 2 completed in §e${NumberFormatUtils.formatTicks(LastBreathTracker.currentServerWorldTick - phase2StartTick)}s§a.")
        if (phase2StartTick != -1L) {
            reset()
        }
    }

    private fun reset() {
        phase2StartTick = -1L
    }
}