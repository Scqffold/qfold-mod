package scqffold.qfoldmod.core.utils.hypixel

import net.hypixel.modapi.HypixelModAPI
import net.hypixel.modapi.packet.impl.clientbound.ClientboundHelloPacket
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import net.hypixel.modapi.packet.impl.serverbound.ServerboundPartyInfoPacket
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.*
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.core.utils.minecraft.UuidUtils

data class PartyMemberTransferEvent(val username: String, val location: String) : Event

interface PartyCommandHandler {
    fun onPartyCommand(username: String, args: String)
}

object HypixelPartyUtils {
    private val handlers = mutableListOf<PartyCommandHandler>()

    private val partyMemberTransferRegex = Regex("""^ §9§l» §.(\w+) §eis traveling to §a(.+?) §e§lFOLLOW$""")
    private val partyCommandRegex = Regex("^§9Party §8> (?:§.\\[[A-Za-z]+(?:§.\\+{1,2})?§.] )?(\\w+)§f: !(.+)$")


    @Volatile
    private var inParty: Boolean = false

    private val partyByUsername = mutableMapOf<String, ClientboundPartyInfoPacket.PartyRole>()

    fun init() {
        onHypixelPacket<ClientboundHelloPacket> {
            HypixelModAPI.getInstance().sendPacket(ServerboundPartyInfoPacket())
        }

        onHypixelPacket<ClientboundPartyInfoPacket> { packet ->
            logger.info("Party info packet received: inParty=${packet.isInParty}, members=${packet.memberMap.mapValues { it.value.role }}")
            buildPartyData(packet)
        }

        onHypixelEventPacket<ClientboundLocationPacket> { _ ->
            if (!inParty) return@onHypixelEventPacket
            if (!LocationUtils.isOnSkyblock) return@onHypixelEventPacket
            if (PlayerUtils.username.isEmpty()) return@onHypixelEventPacket
            val location = LocationUtils.map ?: return@onHypixelEventPacket
            EventBus.post(PartyMemberTransferEvent(PlayerUtils.username, location))
        }

        onEvent<ChatMessageEvent> { event ->
            if (PartyMessages.isPartyChange(event.message)) {
                HypixelModAPI.getInstance().sendPacket(ServerboundPartyInfoPacket())
            }

            partyMemberTransferRegex.find(event.message)?.let { match ->
                val (username, location) = match.destructured
                EventBus.post(PartyMemberTransferEvent(username, location))
            }

            val match = partyCommandRegex.find(event.message) ?: return@onEvent
            val (username, args) = match.destructured
            handlers.forEach { it.onPartyCommand(username, args) }
        }
    }

    private fun buildPartyData(packet: ClientboundPartyInfoPacket) {
        inParty = packet.isInParty
        if (!inParty) {
            partyByUsername.clear()
            return
        }

        val currentUuids = packet.memberMap.keys
        partyByUsername.keys.retainAll { username -> currentUuids.any { UuidUtils.cachedUsername(it) == username } }

        packet.memberMap.forEach { (uuid, member) ->
            UuidUtils.resolveUsername(uuid) { username ->
                partyByUsername[username] = member.role
            }
        }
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

    fun sendPartyChat(message: String): Boolean {
        if (!inParty) return false
        val mc = Minecraft.getInstance()
        val connection = mc.player?.connection ?: return false
        connection.sendCommand("pc ${TextFormatUtils.strip(message)}")
        return true
    }

    fun notifyParty(message: String) {
        if (sendPartyChat(message)) return
        ChatUtils.sendMessage(message)
    }
}