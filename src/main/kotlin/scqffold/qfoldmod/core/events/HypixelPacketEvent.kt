package scqffold.qfoldmod.core.events

import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.ClientboundHypixelPacket
import net.hypixel.modapi.packet.EventPacket
import org.slf4j.LoggerFactory
import java.util.concurrent.ConcurrentHashMap

@PublishedApi
internal val logger = LoggerFactory.getLogger("qfold-crash-debug")

object HypixelPacketEvent {
    private val listeners = ConcurrentHashMap<Class<*>, ListenerList<(ClientboundHypixelPacket) -> Unit>>()

    fun <T : ClientboundHypixelPacket> register(packetClass: Class<T>, listener: (T) -> Unit): Subscription {
        val list = listeners.computeIfAbsent(packetClass) {
            ListenerList<(ClientboundHypixelPacket) -> Unit>().also { list ->
                HypixelModAPI.getInstance().createHandler(packetClass) { packet -> list.forEach { it(packet) } }
            }
        }
        @Suppress("UNCHECKED_CAST")
        return list.add(listener as (ClientboundHypixelPacket) -> Unit)
    }
}

inline fun <reified T : ClientboundHypixelPacket> onHypixelPacket(crossinline handler: (T) -> Unit): Subscription =
    HypixelPacketEvent.register(T::class.java) { packet ->
        try {
            handler(packet)
        } catch (t: Throwable) {
            logger.error("Error handling Hypixel packet ${T::class.simpleName}", t)
        }
    }

inline fun <reified T> onHypixelEventPacket(crossinline handler: (T) -> Unit): Subscription
        where T : ClientboundHypixelPacket, T : EventPacket {
    HypixelModAPI.getInstance().subscribeToEventPacket(T::class.java)
    return onHypixelPacket(handler)
}
