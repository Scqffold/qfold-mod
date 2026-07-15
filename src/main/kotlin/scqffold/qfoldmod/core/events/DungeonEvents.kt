package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.features.dungeons.mechanics.ExplosiveShot

object DungeonEvents {
    private val P1StartRegex = Regex("^\\[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!$")
    private val P2StartRegex = Regex("^\\[BOSS] Storm: Pathetic Maxor, just like expected\\.$")
    private val P3StartRegex = Regex("\\[BOSS] Goldor: Who dares trespass into my domain\\?")
    private val P4StartRegex = Regex("\\[BOSS] Necron: You went further than any human before, congratulations\\.")
    private val P5StartRegex = Regex("\\[BOSS] Necron: All this, for nothing\\.\\.\\.")
    private val RunEndRegex = Regex("^\\s*☠ Defeated (.+) in 0?([\\dhms ]+?)\\s*(\\(NEW RECORD!\\))?$")
    private val ExplosiveShotRegex = Regex("^Your Explosive Shot hit (\\d+) (?:enemies|enemy) for ([0-9,.]+) damage\\.$")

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
            if (ChatUtils.regex(cleanText, regex) != null) {
                DungeonUtils.triggerPhaseStart(phase)
                return
            }
        }

        if (ChatUtils.regex(cleanText, RunEndRegex) != null) {
            DungeonUtils.triggerRunEnd()
            return
        }

        val exploShotMatch = ChatUtils.regex(cleanText, ExplosiveShotRegex)
        if (exploShotMatch != null) {
            val enemyCount = exploShotMatch[0].toIntOrNull() ?: 1
            val totalDamage = exploShotMatch[1].replace(",", "").toDoubleOrNull() ?: 0.0
            ExplosiveShot.handleExplosiveShot(enemyCount, totalDamage)
        }
    }
}