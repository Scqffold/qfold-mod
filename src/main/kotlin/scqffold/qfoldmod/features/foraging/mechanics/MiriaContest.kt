package scqffold.qfoldmod.features.foraging.mechanics

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.MiriaBracketChangeEvent
import scqffold.qfoldmod.core.utils.MiriaContestUtils
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.MainFeature

object MiriaContest {
    private val scope = ForagingFeatures.scope.child("miriaContest")

    val feature = MainFeature(
        name = "Miria Contest",
        description = "Various features for Miria's contests",
        scope = scope
    )

    @Volatile
    private var hasProcessedFirstBracket = false

    @Volatile
    private var hasSentDoneMessage = false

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
                    HypixelPartyUtils.sendPartyChat("REMINDER: Miria's contest!")
                }

                event.bracket != "COMMON" && !hasSentDoneMessage -> {
                    hasSentDoneMessage = true
                    HypixelPartyUtils.sendPartyChat("Contest done!")
                }
            }
        }
    }
}