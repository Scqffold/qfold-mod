package scqffold.qfoldmod.features.foraging.mechanics.contest.miria

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.skyblock.ContestBracketChangeEvent
import scqffold.qfoldmod.core.utils.skyblock.ContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.TextSubfeature

object NotifyWhenComplete {
    private val scope = MiriaContest.scope

    private val notifyText = TextSubfeature(
        name = "Edit text:",
        scope = scope,
        key = "notifyText",
        default = "Contest done!"
    )

    val feature = BoolSubfeature(
        name = "Notify party after participating",
        description = "Tells your party once you have reached uncommon bracket",
        scope = scope,
        key = "notifyWhenComplete",
        dropdown = listOf(notifyText)
    )

    @Volatile
    private var hasSentDoneMessage = false

    fun init() {
        onEvent<ContestStartEvent> { if (it.contest == ForagingContest.MIRIA) hasSentDoneMessage = false }

        onEvent<ContestBracketChangeEvent> { event ->
            if (event.contest != ForagingContest.MIRIA || !Contests.feature.value) return@onEvent
            if (event.bracket == "COMMON" || hasSentDoneMessage) return@onEvent
            hasSentDoneMessage = true
            if (feature.value) HypixelPartyUtils.sendPartyChat(notifyText.value)
        }
    }
}
