package scqffold.qfoldmod.features.safari.mechanics

import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayerUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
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

    val feature = MainFeature(
        name = "Cooldown Notifier",
        description = "Notifies when Safari warp cooldown is over",
        scope = scope,
        dropdown = listOf(notifyText, cooldownLength, notInSafari)
    )

    @Volatile
    private var scheduleToken = 0
    private val safariEnteredRegex = Regex("""-{29,}\n${HypixelPlayerUtils.PLAYER} entered Critter Safari!\n-{29,}""")

    fun init() {
        onEvent<ChatMessageEvent> { event ->
            if (!feature.value) return@onEvent
            if (safariEnteredRegex.containsMatchIn(event.message)) {
                onSafariEntered()
            }
        }
    }

    fun onSafariEntered() {
        val myToken = ++scheduleToken
        DelayUtils.runAfterMs(cooldownLength.value.toLong()) {
            if (scheduleToken != myToken) return@runAfterMs
            if (!feature.value) return@runAfterMs
            if (notInSafari.value && LocationUtils.mode == "safari") return@runAfterMs
            HypixelPartyUtils.notifyParty(notifyText.value)
        }
    }
}