package scqffold.qfoldmod.events

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.trackers.profit.ProfitTrackerEvents

object ChatListener {

    fun register() {
        ClientReceiveMessageEvents.GAME.register { message, _ ->
            onChatMessage(message)
        }
    }

    private fun onChatMessage(message: Component) {
        val text = message.string
        ProfitTrackerEvents.onChatMessage(text)
    }
}