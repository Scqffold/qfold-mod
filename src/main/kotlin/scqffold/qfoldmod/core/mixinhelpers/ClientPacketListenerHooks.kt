package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import scqffold.qfoldmod.core.events.ListenerList

object ClientPacketListenerHooks {
    val addEntity = ListenerList<(ClientboundAddEntityPacket) -> Unit>()

    @JvmStatic
    fun onAddEntity(packet: ClientboundAddEntityPacket) = addEntity.forEach { it(packet) }
}
