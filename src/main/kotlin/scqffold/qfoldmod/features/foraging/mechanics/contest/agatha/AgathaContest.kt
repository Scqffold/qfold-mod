package scqffold.qfoldmod.features.foraging.mechanics.contest.agatha

import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.ContestReminder
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
import scqffold.qfoldmod.gui.Subfeature

object AgathaContest {
    private val scope = Contests.scope.child("agatha")

    private val reminder = ContestReminder(ForagingContest.AGATHA, scope, "§cREMINDER: §eAgatha's contest!")

    val group = Subfeature(
        name = "Agatha's Contest",
        dropdown = listOf(reminder.feature)
    )

    fun init() {
        reminder.init()
    }
}
