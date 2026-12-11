package scqffold.qfoldmod.features.safari.mechanics

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.SafariEnterEvent
import scqffold.qfoldmod.features.safari.SafariFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.NumberSetting
import scqffold.qfoldmod.gui.TextSetting

object CooldownNotifier : Feature() {
    val scope = SafariFeatures.scope.child("cooldownNotifier")

    val notifyText = TextSetting(
        name = "Edit text:",
        scope = scope,
        key = "notifyText",
        default = "§2Safari §ecooldown done!"
    )

    val cooldownLength = NumberSetting(
        name = "Cooldown length (ms):",
        scope = scope,
        key = "cooldownLength",
        default = "30000"
    )

    val notInSafari = BoolSetting(
        name = "Only when not in Safari",
        description = "Only sends a notification when not in Safari",
        scope = scope,
        key = "notInSafari"
    )

    private val sendToParty = BoolSetting(
        name = "Send to to party chat",
        scope = scope,
        key = "sendToParty"
    )

    override val setting = MainSetting(
        name = "Cooldown Notifier",
        description = "Notifies when Safari warp cooldown is over",
        scope = scope,
        dropdown = listOf(notifyText, cooldownLength, notInSafari, sendToParty)
    )

    @Volatile
    private var scheduleToken = 0

    override fun onStart() {
        track(onEvent<SafariEnterEvent> {
            if (!active) return@onEvent
            onSafariEntered()
        })
    }

    override fun onStop() {
        scheduleToken++
    }

    fun onSafariEntered() {
        val myToken = ++scheduleToken
        DelayUtils.runAfterMs(cooldownLength.value.toLong()) {
            if (scheduleToken != myToken) return@runAfterMs
            if (!active) return@runAfterMs
            if (notInSafari.value && LocationUtils.mode == "safari") return@runAfterMs
            if (sendToParty.value) {
                HypixelPartyUtils.notifyParty(notifyText.value)
            } else {
                ChatUtils.sendMessage(notifyText.value)
            }
        }
    }
}