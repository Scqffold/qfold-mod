package scqffold.qfoldmod.core.events

import java.util.concurrent.ConcurrentHashMap

interface Event

object EventBus {
    private val listeners = ConcurrentHashMap<Class<out Event>, ListenerList<(Event) -> Unit>>()

    fun <T : Event> subscribe(eventClass: Class<T>, listener: (T) -> Unit): Subscription {
        @Suppress("UNCHECKED_CAST")
        return listeners.computeIfAbsent(eventClass) { ListenerList() }.add(listener as (Event) -> Unit)
    }

    fun <T : Event> post(event: T) {
        listeners[event.javaClass]?.forEach { it(event) }
    }
}

inline fun <reified T : Event> onEvent(crossinline handler: (T) -> Unit): Subscription =
    EventBus.subscribe(T::class.java) { event -> handler(event) }
