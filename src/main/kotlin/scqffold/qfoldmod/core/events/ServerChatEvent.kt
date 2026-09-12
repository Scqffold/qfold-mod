package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket
import java.util.concurrent.CopyOnWriteArrayList

object ServerChatEvent {
    private val listeners = CopyOnWriteArrayList<(Component) -> Unit>()

    fun register(listener: (Component) -> Unit) {
        listeners.add(listener)
    }

    fun init() {
        onPacket<ClientboundSystemChatPacket> { packet ->
            if (!packet.overlay()) fire(packet.content())
        }
    }

    private fun fire(message: Component) {
        listeners.forEach { it(message) }
    }
}