package scqffold.qfoldmod.core.utils.skyblock

import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.DisconnectEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils

data class Floor7PhaseEvent(val phase: Int) : Event

object DungeonUtils : Util() {
    private val P1StartRegex = Regex("^\\[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!$")
    private val P2StartRegex = Regex("^\\[BOSS] Storm: Pathetic Maxor, just like expected\\.$")
    private val P3StartRegex = Regex("\\[BOSS] Goldor: Who dares trespass into my domain\\?")
    private val P4StartRegex = Regex("\\[BOSS] Necron: You went further than any human before, congratulations\\.")
    private val P5StartRegex = Regex("\\[BOSS] Necron: All this, for nothing\\.\\.\\.")

    val runSeparatorRegex = Regex("^▬+$")
    val runSummaryTitleRegex = Regex("^(.*The Catacombs) - (?!.* Stats$)(.+)$")
    val runStatsTitleRegex = Regex("^(.*The Catacombs) - (.+) Stats$")
    val runScoreRegex = Regex("^Team Score: (\\d+) \\((.+)\\)$")
    val runDefeatedRegex = Regex("^☠ Defeated (.+) in (.+?)( \\(NEW RECORD!\\))?$")
    val runNewRecordRegex = Regex("^\\(NEW RECORD!\\)$")
    val runExtraStatsRegex = Regex("^> EXTRA STATS <$")
    val runBitsRegex = Regex("^\\+[\\d,]+ Bits$")
    val runExperienceRegex = Regex("^\\+[\\d,.]+ .*Experience.*$")
    val runClassExperienceRegex = Regex("^\\+([\\d,.]+) (Healer|Mage|Berserk|Archer|Tank) Experience(?: \\(Team Bonus\\))?$")
    val runStatLineRegex = Regex("^[A-Za-z ]+: [\\d,]+$")
    val runSecretsRegex = Regex("^Secrets Found: ([\\d,]+)$")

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

    override fun onStart() {
        track(ServerTickEvent.register {
            if (!active) return@register
            if (phase != 0) {
                phaseTicks[phase - 1]++

                Minecraft.getInstance().execute {
                    if (LocationUtils.mode != "dungeon") {
                        reset()
                    }
                }
            }
        })
        track(onEvent<DisconnectEvent> { if (active) reset() })

        track(onEvent<ChatMessageEvent> { event ->
            if (!active) return@onEvent
            val cleanText = event.message.trim()

            for ((regex, phase) in phaseStartTriggers) {
                if (ChatUtils.regex(cleanText, regex) != null) {
                    triggerPhaseStart(phase)
                    return@onEvent
                }
            }

            if (runDefeatedRegex.matches(cleanText)) {
                triggerRunEnd()
            }
        })
    }

    override fun onStop() {
        reset()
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