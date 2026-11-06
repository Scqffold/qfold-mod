package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component

object TitleUtils {
    fun showTitle(
        title: String,
        subtitle: String? = null,
        fadeInTicks: Int = 0,
        stayTicks: Int = 20,
        fadeOutTicks: Int = 0
    ) {
        val gui = Minecraft.getInstance().gui
        gui.hud.setTimes(fadeInTicks, stayTicks, fadeOutTicks)
        gui.hud.setTitle(Component.literal(title))
        if (subtitle != null) {
            gui.hud.setSubtitle(Component.literal(subtitle))
        }
    }
}