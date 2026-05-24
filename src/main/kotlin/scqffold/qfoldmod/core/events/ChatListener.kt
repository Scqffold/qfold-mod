package scqffold.qfoldmod.core.events

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import scqffold.qfoldmod.features.diana.events.DianaTrackerEvents

object ChatListener {

    fun register() {
        ClientReceiveMessageEvents.GAME.register { message, _ ->
            DianaTrackerEvents.onChatMessage(message)
        }
    }
}