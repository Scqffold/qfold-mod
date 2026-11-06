package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.QFoldMod.mc

object ChatUtils {
    fun regex(message: String, regex: Regex): List<String>? {
        val matchResult = regex.find(message) ?: return null
        return matchResult.groupValues.drop(1)
    }

    fun sendMessage(message: String) {
        mc.schedule { mc.gui.hud.chat.addClientSystemMessage(Component.literal("§8[§6QF§8] §r$message")) }
    }
}