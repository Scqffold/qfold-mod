package scqffold.qfoldmod.features.foraging.mechanics.contest

import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.HudHooks
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.foraging.mechanics.contest.agatha.AgathaContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.miria.MiriaContest
import scqffold.qfoldmod.gui.MainSetting

object Contests : Feature() {
    val scope = ForagingFeatures.scope.child("contests")

    override val setting = MainSetting(
        name = "Contests",
        description = "Various features for Miria's and Agatha's contests",
        scope = scope,
        dropdown = listOf(MiriaContest.group, AgathaContest.group, ContestPace.feature, LogEstimate.feature)
    )

    override fun onStart() {
        (MiriaContest.subscribe() + AgathaContest.subscribe() + ContestPace.subscribe() + LogEstimate.subscribe())
            .forEach { track(it) }
        track(HudHooks.sidebarFilters.add(ContestSidebar::filterSidebar))
    }

    override fun onStop() {
        MiriaContest.reset()
        AgathaContest.reset()
        ContestPace.reset()
        LogEstimate.reset()
    }
}
