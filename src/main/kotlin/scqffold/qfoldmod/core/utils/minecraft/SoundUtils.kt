package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.core.Holder
import net.minecraft.sounds.SoundEvent

object SoundUtils {
    fun playSound(sound: SoundEvent, volume: Float = 1.0f, pitch: Float = 1.0f) {
        Minecraft.getInstance().execute {
            val player = Minecraft.getInstance().player ?: return@execute
            player.playSound(sound, volume, pitch)
        }
    }
    fun playSound(sound: Holder<SoundEvent>) = playSound(sound.value())
}