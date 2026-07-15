package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component

object ServerChatEvent {
    private val listeners = mutableListOf<(Component) -> Unit>()

    fun register(listener: (Component) -> Unit) {
        listeners.add(listener)
    }

    fun fire(message: Component) {
        listeners.forEach { it(message) }
    }
}