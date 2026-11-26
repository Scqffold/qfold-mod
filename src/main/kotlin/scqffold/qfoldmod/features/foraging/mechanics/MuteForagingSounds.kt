package scqffold.qfoldmod.features.foraging.mechanics

import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.Subfeature

object MuteForagingSounds {
    private val scope = ForagingFeatures.scope.child("muteForagingSounds")
    private val torrhusScope = scope.child("torrhusCanyon")

    val itemPlop = BoolSubfeature(
        name = "Item plop on block break",
        description = "Mutes the item plop sound when breaking blocks",
        scope = scope,
        key = "itemPlop"
    )

    val drybark = BoolSubfeature(
        name = "Drybark",
        description = "Mutes all creaking related sounds",
        scope = torrhusScope,
        key = "drybark"
    )

    val torrhusCanyon = Subfeature(
        name = "Torrhus Canyon",
        dropdown = listOf(drybark)
    )

    val feature = MainFeature(
        name = "Mute Foraging Sounds",
        description = "Mutes selected sounds on the foraging islands",
        scope = scope,
        dropdown = listOf(itemPlop, torrhusCanyon)
    )

    private val FORAGING_ISLANDS = setOf("foraging_2", "foraging_3")

    private val ITEM_PLOP = SoundEvents.ITEM_PICKUP.location()
    private val DOOR_BREAK = SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR.location()

    @JvmStatic
    fun shouldMute(soundId: Identifier): Boolean {
        if (!feature.value) return false
        val mode = LocationUtils.mode
        if (soundId == ITEM_PLOP) return itemPlop.value && mode in FORAGING_ISLANDS
        if (soundId == DOOR_BREAK || (soundId.namespace == "minecraft" && "creaking" in soundId.path)) {
            return drybark.value && mode == "foraging_3"
        }
        return false
    }
}
