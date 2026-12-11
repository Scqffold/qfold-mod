package scqffold.qfoldmod.features.foraging.mechanics.contest.miria

import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.skyblock.ContestBracketChangeEvent
import scqffold.qfoldmod.core.utils.skyblock.ContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.TextSetting

object NotifyWhenComplete {
    private val scope = MiriaContest.scope

    private val notifyText = TextSetting(
        name = "Edit text:",
        scope = scope,
        key = "notifyText",
        default = "Contest done!"
    )

    val feature = BoolSetting(
        name = "Notify party after participating",
        description = "Tells your party once you have reached uncommon bracket",
        scope = scope,
        key = "notifyWhenComplete",
        dropdown = listOf(notifyText)
    )

    @Volatile
    private var hasSentDoneMessage = false

    fun subscribe(): List<Subscription> = listOf(
        onEvent<ContestStartEvent> { if (Contests.active && it.contest == ForagingContest.MIRIA) hasSentDoneMessage = false },

        onEvent<ContestBracketChangeEvent> { event ->
            if (event.contest != ForagingContest.MIRIA || !Contests.active) return@onEvent
            if (event.bracket == "COMMON" || hasSentDoneMessage) return@onEvent
            hasSentDoneMessage = true
            if (feature.value) HypixelPartyUtils.sendPartyChat(notifyText.value)
        }
    )

    fun reset() {
        hasSentDoneMessage = false
    }
}
