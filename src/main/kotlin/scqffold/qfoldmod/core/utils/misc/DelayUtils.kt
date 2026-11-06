package scqffold.qfoldmod.core.utils.misc

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents

object DelayUtils {
    private data class ScheduledTask(val runAtMs: Long, val action: () -> Unit)

    private val scheduled = mutableListOf<ScheduledTask>()
    private var registered = false

    fun runAfterMs(delayMs: Long, action: () -> Unit) {
        ensureRegistered()
        scheduled.add(ScheduledTask(System.currentTimeMillis() + delayMs, action))
    }

    private fun ensureRegistered() {
        if (registered) return
        registered = true
        ClientTickEvents.END_CLIENT_TICK.register {
            val now = System.currentTimeMillis()
            val iterator = scheduled.iterator()
            while (iterator.hasNext()) {
                val task = iterator.next()
                if (now >= task.runAtMs) {
                    task.action()
                    iterator.remove()
                }
            }
        }
    }
}