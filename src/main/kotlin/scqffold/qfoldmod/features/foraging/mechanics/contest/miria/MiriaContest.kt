package scqffold.qfoldmod.features.foraging.mechanics.contest.miria

import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.features.foraging.mechanics.contest.ContestReminder
import scqffold.qfoldmod.features.foraging.mechanics.contest.Contests
import scqffold.qfoldmod.gui.SubSetting

object MiriaContest {
    val scope = Contests.scope.child("miria")

    private val reminder = ContestReminder(ForagingContest.MIRIA, scope, "§cREMINDER: §eMiria's contest!")

    val group = SubSetting(
        name = "Miria's Contest",
        dropdown = listOf(reminder.feature, NotifyWhenComplete.feature)
    )

    fun subscribe(): List<Subscription> = reminder.subscribe() + NotifyWhenComplete.subscribe()

    fun reset() {
        reminder.reset()
        NotifyWhenComplete.reset()
    }
}
