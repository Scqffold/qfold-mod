package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import scqffold.qfoldmod.core.events.ServerTickEvent

object DungeonUtils {
    var phase2: Boolean = false
        private set
    var phase2Tick: Long = 0L
        private set

    fun init() {
        ServerTickEvent.register {
            if (phase2) {
                phase2Tick++
                if (!LocationUtils.currentArea.contains("Catacombs", true)) {
                    reset()
                }
            }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun triggerPhase2Start() {
        phase2 = true
        phase2Tick = 0L
    }

    fun triggerPhase2End() {
        if (phase2) reset()
    }

    private fun reset() {
        phase2 = false
        phase2Tick = 0L
    }
}