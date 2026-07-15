package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.DungeonUtils

object DungeonEvents {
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

    fun onChatMessage(message: Component) {
        val cleanText = message.string.trim()

        for ((regex, phase) in phaseStartTriggers) {
            if (ChatUtils.matchesRegex(cleanText, regex)) {
                DungeonUtils.triggerPhaseStart(phase)
                return
            }
        }
        if (ChatUtils.matchesRegex(cleanText, RunEndRegex)) {
            DungeonUtils.triggerRunEnd()
        }
    }
}