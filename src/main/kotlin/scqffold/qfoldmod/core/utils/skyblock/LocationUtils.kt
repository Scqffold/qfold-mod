package scqffold.qfoldmod.core.utils.skyblock

import net.hypixel.data.type.GameType
import net.hypixel.data.type.ServerType
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import scqffold.qfoldmod.core.events.onHypixelEventPacket

object LocationUtils {

    @Volatile
    private var currentLocation: ClientboundLocationPacket? = null

    fun init() {
        onHypixelEventPacket<ClientboundLocationPacket> { packet ->
            currentLocation = packet
        }
    }

    val serverName: String?
        get() = currentLocation?.serverName

    val serverType: ServerType?
        get() = currentLocation?.serverType?.orElse(null)

    val lobbyName: String?
        get() = currentLocation?.lobbyName?.orElse(null)

    val mode: String?
        get() = currentLocation?.mode?.orElse(null)

    val map: String?
        get() = currentLocation?.map?.orElse(null)

    val isOnHypixel: Boolean
        get() = currentLocation != null

    val isOnSkyblock: Boolean
        get() = serverType == GameType.SKYBLOCK
}