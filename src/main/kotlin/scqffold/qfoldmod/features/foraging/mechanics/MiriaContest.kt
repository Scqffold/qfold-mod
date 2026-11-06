package scqffold.qfoldmod.features.foraging.mechanics

import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.events.onHypixelEventPacket
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.MiriaBracketChangeEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestUtils
import scqffold.qfoldmod.core.utils.hypixel.PartyMemberTransferEvent
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.TextSubfeature

object MiriaContest {
    private val scope = ForagingFeatures.scope.child("miriaContest")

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

    private val reminder = BoolSubfeature(
        name = "Reminder",
        description = "Sends a reminder when a new contest starts",
        scope = scope,
        key = "reminder",
        dropdown = listOf(reminderText, deferReminder, playSound, sendToParty)
    )

    private val notifyText = TextSubfeature(
        name = "Edit text:",
        scope = scope,
        key = "notifyText",
        default = "Contest done!"
    )

    private val notifyWhenComplete = BoolSubfeature(
        name = "Notify party after participating",
        description = "Tells your party once you have reached uncommon bracket",
        scope = scope,
        key = "notifyWhenComplete",
        dropdown = listOf(notifyText)
    )

    val feature = MainFeature(
        name = "Miria Contest",
        description = "Various features for Miria's contests",
        scope = scope,
        dropdown = listOf(reminder, notifyWhenComplete)
    )


    @Volatile
    private var hasProcessedFirstBracket = false

    @Volatile
    private var hasSentDoneMessage = false

    @Volatile
    private var pendingReminder = false

    fun init() {
        onEvent<MiriaBracketChangeEvent> { event ->
            if (!hasProcessedFirstBracket) {
                hasProcessedFirstBracket = true
                return@onEvent
            }

            if (!feature.value) return@onEvent

            when {
                event.bracket == MiriaContestUtils.NO_BRACKET -> {
                    hasSentDoneMessage = false
                    if (reminder.value) sendOrDeferReminder()
                }

                event.bracket != "COMMON" && !hasSentDoneMessage -> {
                    hasSentDoneMessage = true
                    pendingReminder = false
                    if (notifyWhenComplete.value) HypixelPartyUtils.sendPartyChat(notifyText.value)
                }
            }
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