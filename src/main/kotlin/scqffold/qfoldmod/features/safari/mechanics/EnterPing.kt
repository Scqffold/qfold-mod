package scqffold.qfoldmod.features.safari.mechanics

import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayer
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.skyblock.SafariEnterEvent
import scqffold.qfoldmod.features.safari.SafariFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object EnterPing : Feature() {
    val scope = SafariFeatures.scope.child("enterPing")

    val skipSelf = BoolSetting(
        name = "Skip self enters",
        description = "Only pings when another party member enters Safari",
        scope = scope,
        key = "skipSelf"
    )

    override val setting = MainSetting(
        name = "Ping on Safari enter",
        description = "Plays a sound when someone enters the Safari",
        scope = scope,
        dropdown = listOf(skipSelf)
    )

    override fun onStart() {
        track(onEvent<SafariEnterEvent> { event ->
            if (!active) return@onEvent
            handleSafariEnter(event.player)
        })
    }

    fun handleSafariEnter(hypixelPlayer: HypixelPlayer?) {
        if (!active) return
        val player = hypixelPlayer ?: return
        val username = player.username
        if (username == PlayerUtils.username && skipSelf.value) return
        SoundUtils.playSound(SoundEvents.ENDER_DRAGON_DEATH)
    }
}