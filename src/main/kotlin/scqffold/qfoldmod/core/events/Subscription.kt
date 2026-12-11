package scqffold.qfoldmod.core.events

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.concurrent.CopyOnWriteArrayList

fun interface Subscription {
    fun cancel()
}

class ListenerList<L : Any> {
    @PublishedApi
    internal class Entry<L : Any>(val listener: L) {
        @Volatile
        var cancelled = false

        @Volatile
        var failed = false
    }

    @PublishedApi
    internal fun reportError(entry: Entry<L>, t: Throwable) {
        if (entry.failed) return
        entry.failed = true
        LOGGER.error("Listener {} threw (further errors from it are not logged)", entry.listener.javaClass.name, t)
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
        for (entry in entries) {
            if (entry.cancelled) continue
            try {
                action(entry.listener)
            } catch (t: Throwable) {
                reportError(entry, t)
            }
        }
    }

    inline fun any(predicate: (L) -> Boolean): Boolean {
        for (entry in entries) {
            if (entry.cancelled) continue
            val matched = try {
                predicate(entry.listener)
            } catch (t: Throwable) {
                reportError(entry, t)
                false
            }
            if (matched) return true
        }
        return false
    }

    inline fun <R : Any> firstNotNullOrNull(transform: (L) -> R?): R? {
        for (entry in entries) {
            if (entry.cancelled) continue
            val result = try {
                transform(entry.listener)
            } catch (t: Throwable) {
                reportError(entry, t)
                null
            }
            if (result != null) return result
        }
        return null
    }

    inline fun <R> fold(initial: R, operation: (R, L) -> R): R {
        var acc = initial
        for (entry in entries) {
            if (entry.cancelled) continue
            try {
                acc = operation(acc, entry.listener)
            } catch (t: Throwable) {
                reportError(entry, t)
            }
        }
        return acc
    }

    private companion object {
        val LOGGER: Logger = LoggerFactory.getLogger("qfold-mod/listeners")
    }
}
