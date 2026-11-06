package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayer
import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayerUtils

data class SafariEnterEvent(val player: HypixelPlayer?) : Event

object SafariUtils {
    private val safariEnteredRegex = Regex("""-{29,}\n(${HypixelPlayerUtils.PLAYER}) entered Critter Safari!\n-{29,}""")

    fun init() {
        onEvent<ChatMessageEvent> { event ->
            val match = safariEnteredRegex.find(event.message) ?: return@onEvent
            val playerString = match.groupValues[1]
            val player = HypixelPlayerUtils.parsePlayer(playerString)
            EventBus.post(SafariEnterEvent(player))
        }
    }
}