package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.core.Holder
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import scqffold.qfoldmod.core.events.ListenerList
import scqffold.qfoldmod.core.events.Subscription

object SoundUtils {
    private class ModSoundInstance(
        sound: SoundEvent, source: SoundSource, volume: Float, pitch: Float, x: Double, y: Double, z: Double
    ) : SimpleSoundInstance(sound, source, volume, pitch, RandomSource.create(), x, y, z)

    fun playSound(sound: SoundEvent, volume: Float = 1.0f, pitch: Float = 1.0f) {
        val mc = Minecraft.getInstance()
        mc.execute {
            val player = mc.player ?: return@execute
            mc.soundManager.play(ModSoundInstance(sound, player.soundSource, volume, pitch, player.x, player.y, player.z))
        }
    }
    fun playSound(sound: Holder<SoundEvent>) = playSound(sound.value())

    @JvmStatic
    fun isModSound(instance: SoundInstance): Boolean = instance is ModSoundInstance

    private val muteConditions = ListenerList<(SoundInstance) -> Boolean>()

    fun registerMute(condition: (SoundInstance) -> Boolean): Subscription = muteConditions.add(condition)

    @JvmStatic
    fun shouldMute(instance: SoundInstance): Boolean =
        !isModSound(instance) && muteConditions.any { it(instance) }
}
