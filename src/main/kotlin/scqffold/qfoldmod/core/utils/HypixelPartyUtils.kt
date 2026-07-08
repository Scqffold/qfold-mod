package scqffold.qfoldmod.core.utils

import net.minecraft.client.Minecraft

interface PartyCommandHandler {
    fun onPartyCommand(username: String, args: String)
}

object HypixelPartyUtils {
    private val handlers = mutableListOf<PartyCommandHandler>()

    private val partyCommandRegex = Regex(
        "^§9Party §8> (?:§.\\[[A-Za-z]+(?:§.\\+{1,2})?§.] )?(\\w+)§f: !(.+)$"
    )

    fun registerHandler(handler: PartyCommandHandler) {
        handlers.add(handler)
    }

    fun onChatMessage(message: String) {
        val match = partyCommandRegex.find(message) ?: return
        val (username, args) = match.destructured
        handlers.forEach { it.onPartyCommand(username, args) }
    }

    fun sendPartyChat(message: String) {
        val mc = Minecraft.getInstance()
        val connection = mc.player?.connection ?: return
        connection.sendCommand("pc $message")
    }
}