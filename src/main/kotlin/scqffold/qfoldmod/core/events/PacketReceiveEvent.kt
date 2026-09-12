package scqffold.qfoldmod.core.events

import net.minecraft.network.protocol.Packet
import java.util.concurrent.CopyOnWriteArrayList

object PacketReceiveEvent {
    private val listeners = CopyOnWriteArrayList<(Packet<*>) -> Unit>()

    fun register(listener: (Packet<*>) -> Unit) {
        listeners.add(listener)
    }

    fun fire(packet: Packet<*>) {
        listeners.forEach { it(packet) }
    }
}

inline fun <reified T : Packet<*>> onPacket(crossinline handler: (T) -> Unit) {
    PacketReceiveEvent.register { packet ->
        if (packet is T) handler(packet)
    }
}