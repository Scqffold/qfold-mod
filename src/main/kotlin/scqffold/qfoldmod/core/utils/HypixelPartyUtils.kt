package scqffold.qfoldmod.core.utils

import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.impl.clientbound.ClientboundHelloPacket
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket
import net.hypixel.modapi.packet.impl.serverbound.ServerboundPartyInfoPacket
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.logger
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.events.onHypixelPacket
import java.util.UUID

interface PartyCommandHandler {
    fun onPartyCommand(username: String, args: String)
}

object HypixelPartyUtils {
    private val handlers = mutableListOf<PartyCommandHandler>()

    private val partyCommandRegex = Regex(
        "^§9Party §8> (?:§.\\[[A-Za-z]+(?:§.\\+{1,2})?§.] )?(\\w+)§f: !(.+)$"
    )

    @Volatile
    private var inParty: Boolean = false

    @Volatile
    private var partyByUsername: Map<String, ClientboundPartyInfoPacket.PartyRole> = emptyMap()

    fun init() {
        onHypixelPacket<ClientboundHelloPacket> {
            HypixelModAPI.getInstance().sendPacket(ServerboundPartyInfoPacket())
        }

        onHypixelPacket<ClientboundPartyInfoPacket> { packet ->
            logger.info("Party info packet received: inParty=${packet.isInParty}, members=${packet.memberMap.mapValues { it.value.role }}")
            buildPartyData(packet)
        }

        onEvent<ChatMessageEvent> { event ->
            val match = partyCommandRegex.find(event.message) ?: return@onEvent
            val (username, args) = match.destructured
            handlers.forEach { it.onPartyCommand(username, args) }
        }
    }

    private fun buildPartyData(packet: ClientboundPartyInfoPacket) {
        inParty = packet.isInParty
        partyByUsername = packet.memberMap.values.associate { member ->
            resolveUsername(member.uuid) to member.role
        }
    }

    private fun resolveUsername(uuid: UUID): String {
        val connection = Minecraft.getInstance().player?.connection
        return connection?.getPlayerInfo(uuid)?.profile?.name ?: uuid.toString()
    }

    fun getLeader(): String? =
        partyByUsername.entries.firstOrNull { it.value == ClientboundPartyInfoPacket.PartyRole.LEADER }?.key

    fun getMods(): List<String> =
        partyByUsername.filterValues { it == ClientboundPartyInfoPacket.PartyRole.MOD }.keys.toList()

    fun getMembers(): List<String> = partyByUsername.keys.toList()

    fun getRole(username: String): ClientboundPartyInfoPacket.PartyRole? = partyByUsername[username]

    fun registerHandler(handler: PartyCommandHandler) {
        handlers.add(handler)
    }

    fun sendPartyChat(message: String) {
        if (!inParty) return
        val mc = Minecraft.getInstance()
        val connection = mc.player?.connection ?: return
        connection.sendCommand("pc $message")
    }
}