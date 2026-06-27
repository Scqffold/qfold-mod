package scqffold.qfoldmod.features.dungeons.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.ChatUtils.matchesRegex
import scqffold.qfoldmod.core.utils.DungeonUtils

object DungeonEvents {
    private val P2StartRegex = Regex("^\\[BOSS] Storm: Pathetic Maxor, just like expected\\.$")
    private val P3StartRegex = Regex("^\\[BOSS] Goldor: Who dares trespass into my domain\\?\\s*$")

    /**
     * Call this from your central client chat packet listener.
     */
    fun onChatMessage(message: Component) {
        val cleanText = message.string.trim()

        if (matchesRegex(cleanText, P2StartRegex)) {
            DungeonUtils.triggerPhase2Start()
        } else if (matchesRegex(cleanText, P3StartRegex)) {
            DungeonUtils.triggerPhase2End()
        }
    }
}