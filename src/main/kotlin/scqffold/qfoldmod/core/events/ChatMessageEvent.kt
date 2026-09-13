package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket

data class ChatMessageEvent(val component: Component, val message: String) : Event

fun initServerChat() {
    onPacket<ClientboundSystemChatPacket> { packet ->
        if (!packet.overlay()) {
            val component = packet.content()
            EventBus.post(ChatMessageEvent(component, component.string))
        }
    }
}