package scqffold.qfoldmod.features.foraging.mechanics

import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.MainFeature

object MuteForagingSounds {
    private val scope = ForagingFeatures.scope.child("muteForagingSounds")

    val feature = MainFeature(
        name = "Mute Foraging Sounds",
        description = "Mutes the item plop sound when breaking blocks",
        scope = scope
    )

    private val FORAGING_ISLANDS = setOf("foraging_2", "foraging_3")

    private val mutedIds = setOf(
        SoundEvents.ITEM_PICKUP.location()
    )

    @JvmStatic
    fun shouldMute(soundId: Identifier): Boolean {
        if (soundId !in mutedIds) return false
        if (!feature.value) return false
        return LocationUtils.mode in FORAGING_ISLANDS
    }
}