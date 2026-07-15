package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import scqffold.qfoldmod.core.events.ServerTickEvent

object DungeonUtils {
    var phase: Int = 0
        private set

    private val phaseTicks = LongArray(5) { -1L }

    fun init() {
        ServerTickEvent.register {
            if (phase != 0) {
                phaseTicks[phase - 1]++

                if (!LocationUtils.currentArea.contains("Catacombs", true)) {
                    reset()
                }
            }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun triggerPhaseStart(newPhase: Int) {
        if (newPhase !in 1..5) return
        phase = newPhase
        phaseTicks[newPhase - 1] = 0L
        if (newPhase == 3) Phase3Utils.onPhase3Start()
    }

    fun triggerRunEnd() {
        reset()
    }

    private fun reset() {
        phase = 0
        for (i in phaseTicks.indices) phaseTicks[i] = -1L
    }

    fun getPhaseTick(p: Int): Long {
        if (p !in 1..5) return -1L
        return phaseTicks[p - 1]
    }
}