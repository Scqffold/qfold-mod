package scqffold.qfoldmod.features.foraging.mechanics.contest

import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.foraging.mechanics.contest.agatha.AgathaContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.miria.MiriaContest
import scqffold.qfoldmod.gui.MainSetting

object Contests {
    val scope = ForagingFeatures.scope.child("contests")

    val feature = MainSetting(
        name = "Contests",
        description = "Various features for Miria's and Agatha's contests",
        scope = scope,
        dropdown = listOf(MiriaContest.group, AgathaContest.group, ContestPace.feature, LogEstimate.feature)
    )

    fun init() {
        MiriaContest.init()
        AgathaContest.init()
        ContestPace.init()
        LogEstimate.init()
    }
}
