package scqffold.qfoldmod.core.events

import net.minecraft.network.protocol.common.ClientboundPingPacket
import java.util.concurrent.CopyOnWriteArrayList

object ServerTickEvent {
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    fun init() {
        onPacket<ClientboundPingPacket> { packet ->
            if (packet.id != 0) fire()
        }
    }

    fun register(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun fire() {
        listeners.forEach { it() }
    }
}