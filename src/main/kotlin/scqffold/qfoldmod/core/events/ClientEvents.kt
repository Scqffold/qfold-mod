package scqffold.qfoldmod.core.events

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

object ClientTickEvent : Event
object DisconnectEvent : Event
object ClientStoppingEvent : Event
class ScreenInitEvent(val screen: Screen) : Event

object ClientEvents {
    private val gameMessageFilters = ListenerList<(Component, Boolean) -> Boolean>()

    fun allowGameMessage(filter: (message: Component, overlay: Boolean) -> Boolean): Subscription =
        gameMessageFilters.add(filter)

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { EventBus.post(ClientTickEvent) }
        ClientLifecycleEvents.CLIENT_STOPPING.register { EventBus.post(ClientStoppingEvent) }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> EventBus.post(DisconnectEvent) }
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ -> EventBus.post(ScreenInitEvent(screen)) }
        ClientReceiveMessageEvents.ALLOW_GAME.register { message, overlay ->
            !gameMessageFilters.any { !it(message, overlay) }
        }
    }
}
