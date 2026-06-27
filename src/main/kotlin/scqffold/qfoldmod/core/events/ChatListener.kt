package scqffold.qfoldmod.core.events

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import scqffold.qfoldmod.features.diana.events.DianaTrackerEvents
import scqffold.qfoldmod.features.dungeons.events.DungeonEvents

object ChatListener {

    fun register() {
        ClientReceiveMessageEvents.GAME.register { message, _ ->
            DianaTrackerEvents.onChatMessage(message)
            DungeonEvents.onChatMessage(message)
        }
    }
}