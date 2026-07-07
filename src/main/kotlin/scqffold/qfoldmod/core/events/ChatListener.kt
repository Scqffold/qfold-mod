package scqffold.qfoldmod.core.events

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import scqffold.qfoldmod.core.utils.HypixelPartyUtils

object ChatListener {

    fun register() {
        ClientReceiveMessageEvents.GAME.register { message, _ ->
            DianaEvents.onChatMessage(message)
            DungeonEvents.onChatMessage(message)

            HypixelPartyUtils.onChatMessage(message.string)
        }
    }
}