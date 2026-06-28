package scqffold.qfoldmod.core.events

object ServerTickEvent {
    private val listeners = mutableListOf<() -> Unit>()

    fun register(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun fire() {
        listeners.forEach { it() }
    }
}