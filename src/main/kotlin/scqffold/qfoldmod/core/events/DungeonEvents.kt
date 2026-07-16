package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.core.utils.Phase3Utils
import scqffold.qfoldmod.features.dungeons.mechanics.ExplosiveShot
import scqffold.qfoldmod.features.dungeons.mechanics.I4IncompleteWarning
import scqffold.qfoldmod.features.dungeons.mechanics.I4Timer
import scqffold.qfoldmod.features.dungeons.mechanics.SSTimer

object DungeonEvents {
    private val P1StartRegex = Regex("^\\[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!$")
    private val P2StartRegex = Regex("^\\[BOSS] Storm: Pathetic Maxor, just like expected\\.$")
    private val P3StartRegex = Regex("\\[BOSS] Goldor: Who dares trespass into my domain\\?")
    private val P4StartRegex = Regex("\\[BOSS] Necron: You went further than any human before, congratulations\\.")
    private val P5StartRegex = Regex("\\[BOSS] Necron: All this, for nothing\\.\\.\\.")
    private val RunEndRegex = Regex("^\\s*☠ Defeated (.+) in 0?([\\dhms ]+?)\\s*(\\(NEW RECORD!\\))?$")
    private val ExplosiveShotRegex = Regex("^Your Explosive Shot hit (\\d+) (?:enemies|enemy) for ([0-9,.]+) damage\\.$")

    private val P3ActionRegex = Regex("^(\\w+) (?:activated|completed) a (terminal|device|lever)! \\((\\d+)/[78]\\)$")
    private val P3GateRegex = Regex("^The gate has been destroyed!$")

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
            return
        }

        val p3ActionMatch = ChatUtils.regex(cleanText, P3ActionRegex)
        if (p3ActionMatch != null) {
            val playerName = p3ActionMatch[0]
            val action = p3ActionMatch[1]
            val count = p3ActionMatch[2].toInt()
            val result = Phase3Utils.onAction(playerName, action, count)
            if (result != null) {
                if (result.isDevice) {
                    SSTimer.onDeviceComplete(result)
                    I4Timer.onDeviceComplete(result)
                }
                if (result.sectionCleared) I4IncompleteWarning.onSectionCleared(result)
            }

            return
        }

        if (ChatUtils.regex(cleanText, P3GateRegex) != null) {
            val result = Phase3Utils.onGateDestroyed()
            if (result != null && result.sectionCleared) I4IncompleteWarning.onSectionCleared(result)
            return
        }
    }
}