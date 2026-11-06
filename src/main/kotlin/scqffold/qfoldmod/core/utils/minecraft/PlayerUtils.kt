package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft

object PlayerUtils {

    val username: String
        get() = Minecraft.getInstance().player?.gameProfile?.name ?: ""

    val x: Double
        get() = Minecraft.getInstance().player?.x ?: 0.0

    val y: Double
        get() = Minecraft.getInstance().player?.y ?: 0.0

    val z: Double
        get() = Minecraft.getInstance().player?.z ?: 0.0
}