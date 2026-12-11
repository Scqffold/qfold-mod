package scqffold.qfoldmod.features.foraging.mechanics.contest

import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.events.onHypixelEventPacket
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.hypixel.PartyMemberTransferEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.skyblock.ContestBracketChangeEvent
import scqffold.qfoldmod.core.utils.skyblock.ContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.TextSetting

class ContestReminder(private val contest: ForagingContest, scope: ConfigScope, defaultText: String) {

    private val reminderText = TextSetting(
        name = "Edit text:",
        scope = scope,
        key = "reminderText",
        default = defaultText
    )

    private val onlyInSafari = BoolSetting(
        name = "Only when in Safari",
        scope = scope,
        key = "onlyInSafari"
    )

    private val whenSwitchingServers = BoolSetting(
        name = "When switching servers",
        scope = scope,
        key = "switchingServer"
    )

    private val whenPartyLeaderSwitchesServers = BoolSetting(
        name = "When party leader switches servers",
        scope = scope,
        key = "leaderSwitchServer"
    )

    private val repeatUntilUncommon = BoolSetting(
        name = "Send reminders until uncommon bracket reached",
        scope = scope,
        key = "repeat"
    )

    private val deferReminder = BoolSetting(
        name = "Defer Reminder",
        description = "Specifications for reminder deferral",
        scope = scope,
        key = "deferReminder",
        dropdown = listOf(onlyInSafari, whenSwitchingServers, whenPartyLeaderSwitchesServers, repeatUntilUncommon)
    )

    private val playSound = BoolSetting(
        name = "Play sound",
        scope = scope,
        key = "playSound"
    )

    private val sendToParty = BoolSetting(
        name = "Send to party chat",
        scope = scope,
        key = "sendToParty"
    )

    val feature = BoolSetting(
        name = "Reminder",
        description = "Sends a reminder when a new contest starts",
        scope = scope,
        key = "reminder",
        dropdown = listOf(reminderText, deferReminder, playSound, sendToParty)
    )

    @Volatile
    private var pendingReminder = false

    fun subscribe(): List<Subscription> = listOf(
        onEvent<ContestStartEvent> { event ->
            if (event.contest == contest && Contests.active && feature.value) sendOrDeferReminder()
        },

        onEvent<ContestBracketChangeEvent> { event ->
            if (Contests.active && event.contest == contest && event.bracket != "COMMON") pendingReminder = false
        },

        onHypixelEventPacket<ClientboundLocationPacket> { _ ->
            if (!Contests.active || !pendingReminder) return@onHypixelEventPacket
            val handledByLeaderTrigger = (PlayerUtils.username == HypixelPartyUtils.getLeader()) && whenPartyLeaderSwitchesServers.value
            if (deferReminder.value && whenSwitchingServers.value && !handledByLeaderTrigger) {
                sendReminder(clearPending = !repeatUntilUncommon.value)
            }
        },

        onEvent<PartyMemberTransferEvent> { event ->
            if (!Contests.active || !pendingReminder) return@onEvent
            if (deferReminder.value && whenPartyLeaderSwitchesServers.value &&
                event.username == HypixelPartyUtils.getLeader()) {
                sendReminder(clearPending = !repeatUntilUncommon.value)
            }
        }
    )

    fun reset() {
        pendingReminder = false
    }

    private fun sendOrDeferReminder() {
        val inSafariGate = !onlyInSafari.value || LocationUtils.mode == "safari"
        val hasTrigger = whenSwitchingServers.value || whenPartyLeaderSwitchesServers.value
        val shouldDefer = deferReminder.value && inSafariGate && hasTrigger

        if (shouldDefer) {
            pendingReminder = true
            return
        }

        sendReminder()
        if (deferReminder.value && hasTrigger && repeatUntilUncommon.value) {
            pendingReminder = true
        }
    }

    private fun sendReminder(clearPending: Boolean = true) {
        if (clearPending) pendingReminder = false

        val message = reminderText.value
        if (sendToParty.value) {
            HypixelPartyUtils.notifyParty(message)
        } else {
            ChatUtils.sendMessage(message)
        }

        if (playSound.value) {
            SoundUtils.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP)
        }
    }
}
