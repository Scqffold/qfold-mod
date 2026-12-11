package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket
import scqffold.qfoldmod.core.events.ListenerList

object ClientCommonPacketListenerHooks {
    // Returns true if it handled the push; vanilla handling is then cancelled.
    val resourcePackPush = ListenerList<(ClientboundResourcePackPushPacket, ClientCommonPacketListenerImpl) -> Boolean>()

    @JvmStatic
    fun handleResourcePackPush(packet: ClientboundResourcePackPushPacket, listener: ClientCommonPacketListenerImpl): Boolean =
        resourcePackPush.any { it(packet, listener) }
}
