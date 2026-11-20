package scqffold.qfoldmod.features.foraging.mechanics.miria

import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.events.onHypixelEventPacket
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.hypixel.PartyMemberTransferEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.MiriaBracketChangeEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestUtils
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.TextSubfeature

object Reminder {
    private val scope = MiriaContest.scope

    private val reminderText = TextSubfeature(
        name = "Edit text:",
        scope = scope,
        key = "reminderText",
        default = "§cREMINDER: §eMiria's contest!"
    )

    private val onlyInSafari = BoolSubfeature(
        name = "Only when in Safari",
        scope = scope,
        key = "onlyInSafari"
    )

    private val whenSwitchingServers = BoolSubfeature(
        name = "When switching servers",
        scope = scope,
        key = "switchingServer"
    )

    private val whenPartyLeaderSwitchesServers = BoolSubfeature(
        name = "When party leader switches servers",
        scope = scope,
        key = "leaderSwitchServer"
    )

    private val repeatUntilUncommon = BoolSubfeature(
        name = "Send reminders until uncommon bracket reached",
        scope = scope,
        key = "repeat"
    )

    private val deferReminder = BoolSubfeature(
        name = "Defer Reminder",
        description = "Specifications for reminder deferral",
        scope = scope,
        key = "deferReminder",
        dropdown = listOf(onlyInSafari, whenSwitchingServers, whenPartyLeaderSwitchesServers, repeatUntilUncommon)
    )

    private val playSound = BoolSubfeature(
        name = "Play sound",
        scope = scope,
        key = "playSound"
    )

    private val sendToParty = BoolSubfeature(
        name = "Send to party chat",
        scope = scope,
        key = "sendToParty"
    )

    val feature = BoolSubfeature(
        name = "Reminder",
        description = "Sends a reminder when a new contest starts",
        scope = scope,
        key = "reminder",
        dropdown = listOf(reminderText, deferReminder, playSound, sendToParty)
    )

    @Volatile
    private var pendingReminder = false

    fun init() {
        onEvent<MiriaContestStartEvent> {
            if (MiriaContest.feature.value && feature.value) sendOrDeferReminder()
        }

        onEvent<MiriaBracketChangeEvent> { event ->
            if (event.bracket != MiriaContestUtils.NO_BRACKET && event.bracket != "COMMON") pendingReminder = false
        }

        onHypixelEventPacket<ClientboundLocationPacket> { _ ->
            if (!pendingReminder) return@onHypixelEventPacket
            val handledByLeaderTrigger = (PlayerUtils.username == HypixelPartyUtils.getLeader()) && whenPartyLeaderSwitchesServers.value
            if (deferReminder.value && whenSwitchingServers.value && !handledByLeaderTrigger) {
                sendReminder(clearPending = !repeatUntilUncommon.value)
            }
        }

        onEvent<PartyMemberTransferEvent> { event ->
            if (!pendingReminder) return@onEvent
            if (deferReminder.value && whenPartyLeaderSwitchesServers.value &&
                event.username == HypixelPartyUtils.getLeader()) {
                sendReminder(clearPending = !repeatUntilUncommon.value)
            }
        }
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
