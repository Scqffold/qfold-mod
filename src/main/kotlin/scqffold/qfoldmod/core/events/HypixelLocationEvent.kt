package scqffold.qfoldmod.core.events

import com.scqffold.qfoldmod.core.events.onHypixelEventPacket
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import java.util.concurrent.CopyOnWriteArrayList

object HypixelLocationEvent {
    private val listeners = CopyOnWriteArrayList<(ClientboundLocationPacket) -> Unit>()

    fun register(listener: (ClientboundLocationPacket) -> Unit) {
        listeners.add(listener)
    }

    fun init() {
        onHypixelEventPacket<ClientboundLocationPacket> { packet ->
            scqffold.qfoldmod.QFoldMod.logger.info("Location packet: serverName=${packet.serverName} serverType=${packet.serverType.orElse(null)} mode=${packet.mode.orElse(null)} map=${packet.map.orElse(null)} lobbyName=${packet.lobbyName.orElse(null)}")
            listeners.forEach { it(packet) }
        }
    }
}