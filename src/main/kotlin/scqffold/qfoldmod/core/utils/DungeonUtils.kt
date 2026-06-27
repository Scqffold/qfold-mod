package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker

object DungeonUtils {

    var phase2StartTick: Long = -1L
        private set

    private var tickCounter = 0

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { _ ->
            if (phase2StartTick != -1L && tickCounter++ % 20 == 0) {
                if (!LocationUtils.currentArea.contains("The Catacombs", ignoreCase = true)) {
                    println("[QFold-Dungeons] 🗺️ Player left Dungeon floor. Resetting phase 2 tracking.")
                    reset()
                }
            }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun triggerPhase2Start() {
        phase2StartTick = LastBreathTracker.currentServerWorldTick
        println("[QFold-Dungeons] ⚔️ Phase 2 Started at Server Tick: $phase2StartTick")
    }

    fun triggerPhase2End() {
        if (phase2StartTick != -1L) {
            reset()
        }
    }

    private fun reset() {
        phase2StartTick = -1L
    }
}