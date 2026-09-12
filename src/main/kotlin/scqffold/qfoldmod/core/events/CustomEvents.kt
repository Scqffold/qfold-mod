package scqffold.qfoldmod.core.events

import java.util.concurrent.CopyOnWriteArrayList

interface Event

object EventBus {
    val listeners = mutableMapOf<Class<out Event>, CopyOnWriteArrayList<(Event) -> Unit>>()

    fun <T : Event> subscribe(eventClass: Class<T>, listener: (T) -> Unit) {
        @Suppress("UNCHECKED_CAST")
        val list = listeners.getOrPut(eventClass) { CopyOnWriteArrayList() } as CopyOnWriteArrayList<(T) -> Unit>
        list.add(listener)
    }

    fun <T : Event> post(event: T) {
        @Suppress("UNCHECKED_CAST")
        val list = listeners[event.javaClass] as? CopyOnWriteArrayList<(T) -> Unit> ?: return
        list.forEach { it(event) }
    }
}

inline fun <reified T : Event> onEvent(crossinline handler: (T) -> Unit) {
    EventBus.subscribe(T::class.java) { event -> handler(event) }
}