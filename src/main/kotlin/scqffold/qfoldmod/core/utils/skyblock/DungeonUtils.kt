package scqffold.qfoldmod.core.utils.skyblock

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils

data class Floor7PhaseEvent(val phase: Int) : Event

object DungeonUtils {
    private val P1StartRegex = Regex("^\\[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!$")
    private val P2StartRegex = Regex("^\\[BOSS] Storm: Pathetic Maxor, just like expected\\.$")
    private val P3StartRegex = Regex("\\[BOSS] Goldor: Who dares trespass into my domain\\?")
    private val P4StartRegex = Regex("\\[BOSS] Necron: You went further than any human before, congratulations\\.")
    private val P5StartRegex = Regex("\\[BOSS] Necron: All this, for nothing\\.\\.\\.")
    private val RunEndRegex = Regex("^\\s*☠ Defeated (.+) in 0?([\\dhms ]+?)\\s*(\\(NEW RECORD!\\))?$")

    private val phaseStartTriggers = listOf(
        P1StartRegex to 1,
        P2StartRegex to 2,
        P3StartRegex to 3,
        P4StartRegex to 4,
        P5StartRegex to 5,
    )

    var phase: Int = 0
        private set

    private val phaseTicks = LongArray(5) { -1L }

    fun init() {
        ServerTickEvent.register {
            if (phase != 0) {
                phaseTicks[phase - 1]++

                Minecraft.getInstance().execute {
                    if (LocationUtils.mode != "dungeon") {
                        reset()
                    }
                }
            }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }

        onEvent<ChatMessageEvent> { event ->
            val cleanText = event.message.trim()

            for ((regex, phase) in phaseStartTriggers) {
                if (ChatUtils.regex(cleanText, regex) != null) {
                    triggerPhaseStart(phase)
                    return@onEvent
                }
            }

            if (ChatUtils.regex(cleanText, RunEndRegex) != null) {
                triggerRunEnd()
            }
        }
    }

    fun triggerPhaseStart(newPhase: Int) {
        if (newPhase !in 1..5) return
        phase = newPhase
        phaseTicks[newPhase - 1] = 0L
        if (newPhase == 3) Phase3Utils.onPhase3Start()
        EventBus.post(Floor7PhaseEvent(newPhase))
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