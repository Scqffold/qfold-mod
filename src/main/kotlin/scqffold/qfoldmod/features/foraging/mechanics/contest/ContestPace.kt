package scqffold.qfoldmod.features.foraging.mechanics.contest

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.skyblock.ContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.core.utils.skyblock.ForagingContestUtils
import scqffold.qfoldmod.gui.BoolSetting

object ContestPace {
    private val scope = Contests.scope.child("contestPace")

    val feature = BoolSetting(
        name = "Contest Pace",
        description = "Estimates your point pace during a contest",
        scope = scope
    )

    private val BRACKET_COLORS = mapOf(
        "COMMON" to "§f",
        "UNCOMMON" to "§a",
        "RARE" to "§9",
        "EPIC" to "§5",
        "LEGENDARY" to "§6",
        "MYTHIC" to "§d",
        "DIVINE" to "§b",
        "SPECIAL" to "§c",
    )
    private const val NO_BRACKET_COLOR = "§7"

    private const val CONTEST_LENGTH_SECONDS = 19 * 60 + 30
    private const val MIN_SEEN_LENGTH_SECONDS = 18 * 60 + 30

    private class StartState {
        @Volatile
        var startTimeMs: Long? = null

        @Volatile
        var checked = false
    }

    private val starts = ForagingContest.entries.associateWith { StartState() }

    fun subscribe(): List<Subscription> = listOf(
        onEvent<ContestStartEvent> {
            if (!Contests.active) return@onEvent
            val state = starts.getValue(it.contest)
            state.startTimeMs = it.timeMs
            state.checked = false
        }
    )

    fun reset() {
        starts.values.forEach {
            it.startTimeMs = null
            it.checked = false
        }
    }

    fun isActive(): Boolean = Contests.active && feature.value

    fun pointsLine(lines: ForagingContestUtils.ContestLines): Component {
        val color = lines.bracket?.let { BRACKET_COLORS[it] } ?: NO_BRACKET_COLOR
        val pace = paceFactor(lines.contest, lines.timeLeftSeconds)?.let { formatPoints(lines.points * it) } ?: "?"
        return Component.literal(" $color§l${lines.pointsText} §e($pace)")
    }

    fun paceFactor(contest: ForagingContest, timeLeftSeconds: Int): Double? {
        val state = starts.getValue(contest)
        if (!state.checked) {
            state.checked = true
            val start = state.startTimeMs
            if (start != null && (System.currentTimeMillis() - start) / 1000.0 + timeLeftSeconds < MIN_SEEN_LENGTH_SECONDS) {
                state.startTimeMs = null
            }
        }
        val start = state.startTimeMs
        val elapsed = if (start != null) (System.currentTimeMillis() - start) / 1000.0
        else (CONTEST_LENGTH_SECONDS - timeLeftSeconds).toDouble()
        if (elapsed <= 0) return null
        return (elapsed + timeLeftSeconds) / elapsed
    }

    private fun formatPoints(value: Double): String =
        if (value >= 1000) "%.1fk".format(value / 1000) else "%.0f".format(value)
}
