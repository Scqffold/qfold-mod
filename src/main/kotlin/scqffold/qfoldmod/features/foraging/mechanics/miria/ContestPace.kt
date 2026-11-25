package scqffold.qfoldmod.features.foraging.mechanics.miria

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestUtils
import scqffold.qfoldmod.gui.BoolSubfeature

object ContestPace {
    private val scope = MiriaContest.scope.child("contestPace")

    val feature = BoolSubfeature(
        name = "Contest Pace",
        description = "Estimates your point pace during a Miria contest",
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

    @Volatile
    private var startTimeMs: Long? = null

    @Volatile
    private var startChecked = false

    fun init() {
        onEvent<MiriaContestStartEvent> {
            startTimeMs = it.timeMs
            startChecked = false
        }
    }

    fun isActive(): Boolean = MiriaContest.feature.value && feature.value

    fun pointsLine(lines: MiriaContestUtils.ContestLines): Component {
        val color = lines.bracket?.let { BRACKET_COLORS[it] } ?: NO_BRACKET_COLOR
        val pace = paceFactor(lines.timeLeftSeconds)?.let { formatPoints(lines.points * it) } ?: "?"
        return Component.literal(" $color§l${lines.pointsText} §e($pace)")
    }

    fun paceFactor(timeLeftSeconds: Int): Double? {
        if (!startChecked) {
            startChecked = true
            val start = startTimeMs
            if (start != null && (System.currentTimeMillis() - start) / 1000.0 + timeLeftSeconds < MIN_SEEN_LENGTH_SECONDS) {
                startTimeMs = null
            }
        }
        val start = startTimeMs
        val elapsed = if (start != null) (System.currentTimeMillis() - start) / 1000.0
        else (CONTEST_LENGTH_SECONDS - timeLeftSeconds).toDouble()
        if (elapsed <= 0) return null
        return (elapsed + timeLeftSeconds) / elapsed
    }

    private fun formatPoints(value: Double): String =
        if (value >= 1000) "%.1fk".format(value / 1000) else "%.0f".format(value)
}
