package scqffold.qfoldmod.features.misc.mechanics

import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.hypixel.PartyCommandHandler

object TempPartyCommands : PartyCommandHandler {
    override fun onPartyCommand(username: String, args: String) {
        if (args == "warp") {
            val mc = Minecraft.getInstance()
            val connection = mc.player?.connection ?: return
            DelayUtils.runAfterMs(200) {
                connection.sendCommand("p warp")
            }
        }
    }
}