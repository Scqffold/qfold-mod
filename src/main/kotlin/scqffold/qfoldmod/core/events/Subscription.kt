package scqffold.qfoldmod.core.events

import java.util.concurrent.CopyOnWriteArrayList

fun interface Subscription {
    fun cancel()
}

class ListenerList<L : Any> {
    @PublishedApi
    internal class Entry<L : Any>(val listener: L) {
        @Volatile
        var cancelled = false
    }

    @PublishedApi
    internal val entries = CopyOnWriteArrayList<Entry<L>>()

    val size: Int get() = entries.size

    fun add(listener: L): Subscription {
        val entry = Entry(listener)
        entries.add(entry)
        return Subscription {
            entry.cancelled = true
            entries.remove(entry)
        }
    }

    inline fun forEach(action: (L) -> Unit) {
        for (entry in entries) if (!entry.cancelled) action(entry.listener)
    }

    inline fun any(predicate: (L) -> Boolean): Boolean {
        for (entry in entries) if (!entry.cancelled && predicate(entry.listener)) return true
        return false
    }

    inline fun <R : Any> firstNotNullOrNull(transform: (L) -> R?): R? {
        for (entry in entries) if (!entry.cancelled) transform(entry.listener)?.let { return it }
        return null
    }

    inline fun <R> fold(initial: R, operation: (R, L) -> R): R {
        var acc = initial
        for (entry in entries) if (!entry.cancelled) acc = operation(acc, entry.listener)
        return acc
    }
}
