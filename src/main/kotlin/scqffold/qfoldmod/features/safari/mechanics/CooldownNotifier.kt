package scqffold.qfoldmod.features.safari.mechanics

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.SafariEnterEvent
import scqffold.qfoldmod.features.safari.SafariFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.NumberSubfeature
import scqffold.qfoldmod.gui.TextSubfeature

object CooldownNotifier {
    val scope = SafariFeatures.scope.child("cooldownNotifier")

    val notifyText = TextSubfeature(
        name = "Edit text:",
        scope = scope,
        key = "notifyText",
        default = "§2Safari §ecooldown done!"
    )

    val cooldownLength = NumberSubfeature(
        name = "Cooldown length (ms):",
        scope = scope,
        key = "cooldownLength",
        default = "30000"
    )

    val notInSafari = BoolSubfeature(
        name = "Only when not in Safari",
        description = "Only sends a notification when not in Safari",
        scope = scope,
        key = "notInSafari"
    )

    private val sendToParty = BoolSubfeature(
        name = "Send to to party chat",
        scope = scope,
        key = "sendToParty"
    )

    val feature = MainFeature(
        name = "Cooldown Notifier",
        description = "Notifies when Safari warp cooldown is over",
        scope = scope,
        dropdown = listOf(notifyText, cooldownLength, notInSafari, sendToParty)
    )

    @Volatile
    private var scheduleToken = 0

    fun init() {
        onEvent<SafariEnterEvent> {
            if (!feature.value) return@onEvent
            onSafariEntered()
        }
    }

    fun onSafariEntered() {
        val myToken = ++scheduleToken
        DelayUtils.runAfterMs(cooldownLength.value.toLong()) {
            if (scheduleToken != myToken) return@runAfterMs
            if (!feature.value) return@runAfterMs
            if (notInSafari.value && LocationUtils.mode == "safari") return@runAfterMs
            if (sendToParty.value) {
                HypixelPartyUtils.notifyParty(notifyText.value)
            } else {
                ChatUtils.sendMessage(notifyText.value)
            }
        }
    }
}