package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.DungeonUtils

object DungeonEvents {
    private val P2StartRegex = Regex("^\\[BOSS] Storm: Pathetic Maxor, just like expected\\.$")
    private val P3StartRegex = Regex("^\\[BOSS] Goldor: Who dares trespass into my domain\\?\\s*$")

    fun onChatMessage(message: Component) {
        val cleanText = message.string.trim()
        if (ChatUtils.matchesRegex(cleanText, P2StartRegex)) {
            DungeonUtils.triggerPhase2Start()
        } else if (ChatUtils.matchesRegex(cleanText, P3StartRegex)) {
            DungeonUtils.triggerPhase2End()
        }
    }
}