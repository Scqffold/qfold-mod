package scqffold.qfoldmod.core.events

import scqffold.qfoldmod.core.utils.HypixelPartyUtils

object ChatListener {
    fun register() {
        ServerChatEvent.register { message ->
            DianaEvents.onChatMessage(message)
            DungeonEvents.onChatMessage(message)
            HypixelPartyUtils.onChatMessage(message.string)
        }
    }
}