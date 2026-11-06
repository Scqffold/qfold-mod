package scqffold.qfoldmod.features.safari.mechanics

import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayer
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.skyblock.SafariEnterEvent
import scqffold.qfoldmod.features.safari.SafariFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature

object EnterPing {
    val scope = SafariFeatures.scope.child("enterPing")

    val skipSelf = BoolSubfeature(
        name = "Skip self enters",
        description = "Only pings when another party member enters Safari",
        scope = scope,
        key = "skipSelf"
    )

    val feature = MainFeature(
        name = "Ping on Safari enter",
        description = "Plays a sound when someone enters the Safari",
        scope = scope,
        dropdown = listOf(skipSelf)
    )

    fun init() {
        onEvent<SafariEnterEvent> { event ->
            handleSafariEnter(event.player)
        }
    }

    fun handleSafariEnter(hypixelPlayer: HypixelPlayer?) {
        if (!feature.value) return
        val player = hypixelPlayer ?: return
        val username = player.username
        if (username == PlayerUtils.username && skipSelf.value) return
        SoundUtils.playSound(SoundEvents.ENDER_DRAGON_DEATH)
    }
}