package scqffold.qfoldmod.core.utils

import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket
import net.hypixel.modapi.packet.impl.serverbound.ServerboundPartyInfoPacket
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.onHypixelPacket

interface PartyCommandHandler {
    fun onPartyCommand(username: String, args: String)
}

object HypixelPartyUtils {
    private val handlers = mutableListOf<PartyCommandHandler>()

    private val partyCommandRegex = Regex(
        "^§9Party §8> (?:§.\\[[A-Za-z]+(?:§.\\+{1,2})?§.] )?(\\w+)§f: !(.+)$"
    )

    @Volatile
    private var currentPartyInfo: ClientboundPartyInfoPacket? = null

    fun init() {
        onHypixelPacket<ClientboundPartyInfoPacket> { packet ->
            currentPartyInfo = packet
        }
        HypixelModAPI.getInstance().sendPacket(ServerboundPartyInfoPacket())
    }

    val isInParty: Boolean
        get() = currentPartyInfo?.isInParty == true

    val partyMembers: Set<java.util.UUID>
        get() = currentPartyInfo?.members ?: emptySet()

    fun registerHandler(handler: PartyCommandHandler) {
        handlers.add(handler)
    }

    fun onChatMessage(message: String) {
        val match = partyCommandRegex.find(message) ?: return
        val (username, args) = match.destructured
        handlers.forEach { it.onPartyCommand(username, args) }
    }

    fun sendPartyChat(message: String) {
        if (!isInParty) return
        val mc = Minecraft.getInstance()
        val connection = mc.player?.connection ?: return
        connection.sendCommand("pc $message")
    }
}