package scqffold.qfoldmod.features.foraging.mechanics

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.MiriaBracketChangeEvent
import scqffold.qfoldmod.core.utils.MiriaContestUtils

object MiriaContest {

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

            if (!ConfigManager.mainConfig.runtimeToggles.foraging.miriaContest) return@onEvent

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