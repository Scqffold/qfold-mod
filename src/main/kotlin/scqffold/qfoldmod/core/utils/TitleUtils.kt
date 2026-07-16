package scqffold.qfoldmod.core.utils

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
        gui.setTimes(fadeInTicks, stayTicks, fadeOutTicks)
        gui.setTitle(Component.literal(title))
        if (subtitle != null) {
            gui.setSubtitle(Component.literal(subtitle))
        }
    }
}