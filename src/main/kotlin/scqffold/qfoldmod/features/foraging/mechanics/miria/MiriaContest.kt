package scqffold.qfoldmod.features.foraging.mechanics.miria

import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.MainFeature

object MiriaContest {
    val scope = ForagingFeatures.scope.child("miriaContest")

    val feature = MainFeature(
        name = "Miria Contest",
        description = "Various features for Miria's contests",
        scope = scope,
        dropdown = listOf(Reminder.feature, NotifyWhenComplete.feature, ContestPace.feature, LogEstimate.feature)
    )

    fun init() {
        Reminder.init()
        NotifyWhenComplete.init()
        ContestPace.init()
        LogEstimate.init()
    }
}
