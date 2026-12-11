package scqffold.qfoldmod.core.events

import net.minecraft.network.protocol.common.ClientboundPingPacket

object ServerTickEvent {
    private val listeners = ListenerList<() -> Unit>()

    fun init() {
        onPacket<ClientboundPingPacket> { packet ->
            if (packet.id != 0) fire()
        }
    }

    fun register(listener: () -> Unit): Subscription = listeners.add(listener)

    fun fire() {
        listeners.forEach { it() }
    }
}
