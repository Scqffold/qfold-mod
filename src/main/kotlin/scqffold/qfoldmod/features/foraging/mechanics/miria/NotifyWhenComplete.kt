package scqffold.qfoldmod.features.foraging.mechanics.miria

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.skyblock.MiriaBracketChangeEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestUtils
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
        onEvent<MiriaContestStartEvent> { hasSentDoneMessage = false }

        onEvent<MiriaBracketChangeEvent> { event ->
            if (!MiriaContest.feature.value) return@onEvent
            if (event.bracket == MiriaContestUtils.NO_BRACKET || event.bracket == "COMMON" || hasSentDoneMessage) return@onEvent
            hasSentDoneMessage = true
            if (feature.value) HypixelPartyUtils.sendPartyChat(notifyText.value)
        }
    }
}
