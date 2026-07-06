package scqffold.qfoldmod.core.utils

import net.minecraft.client.Minecraft

object HypixelPartyUtils {
    fun sendPartyChat(message: String) {
        val mc = Minecraft.getInstance()
        val connection = mc.player?.connection ?: return
        connection.sendCommand("pc $message")
    }
}