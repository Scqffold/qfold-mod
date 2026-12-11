package scqffold.qfoldmod.features.general.mechanics

import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.gui.MainSetting

object MuteDuplexArrow : Feature() {
    private val scope = GeneralFeatures.scope.child("muteDuplexArrow")

    override val setting = MainSetting(
        name = "Mute Duplex Arrow",
        description = "Mutes the Duplex arrow shot sound",
        scope = scope
    )

    private val ARROW_SHOOT = SoundEvents.ARROW_SHOOT.location()

    // Duplex arrows are sent with source MASTER while normal bow shots are sent with NEUTRAL
    override fun onStart() {
        track(SoundUtils.registerMute { active && it.source == SoundSource.MASTER && it.identifier == ARROW_SHOOT })
    }
}
