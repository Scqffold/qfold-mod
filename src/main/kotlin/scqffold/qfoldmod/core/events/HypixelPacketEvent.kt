package com.scqffold.qfoldmod.core.events

import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.ClientboundHypixelPacket
import net.hypixel.modapi.packet.EventPacket
import org.slf4j.LoggerFactory

@PublishedApi
internal val logger = LoggerFactory.getLogger("qfold-crash-debug")

inline fun <reified T : ClientboundHypixelPacket> onHypixelPacket(crossinline handler: (T) -> Unit) {
    HypixelModAPI.getInstance().createHandler(T::class.java) { packet ->
        try {
            handler(packet)
        } catch (t: Throwable) {
            logger.error("Error handling Hypixel packet ${T::class.simpleName}", t)
        }
    }
}

inline fun <reified T> onHypixelEventPacket(crossinline handler: (T) -> Unit)
        where T : ClientboundHypixelPacket, T : EventPacket {
    HypixelModAPI.getInstance().subscribeToEventPacket(T::class.java)
    onHypixelPacket(handler)
}