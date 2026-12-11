package scqffold.qfoldmod.features.foraging.mechanics.contest.agatha

import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.ContestReminder
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
import scqffold.qfoldmod.gui.SubSetting

object AgathaContest {
    private val scope = Contests.scope.child("agatha")

    private val reminder = ContestReminder(ForagingContest.AGATHA, scope, "§cREMINDER: §eAgatha's contest!")

    val group = SubSetting(
        name = "Agatha's Contest",
        dropdown = listOf(reminder.feature)
    )

    fun subscribe(): List<Subscription> = reminder.subscribe()

    fun reset() {
        reminder.reset()
    }
}
