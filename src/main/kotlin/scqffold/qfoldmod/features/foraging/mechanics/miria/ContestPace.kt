package scqffold.qfoldmod.features.foraging.mechanics.miria

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.scores.PlayerScoreEntry
import net.minecraft.world.scores.Scoreboard
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestUtils
import scqffold.qfoldmod.gui.BoolSubfeature

object ContestPace {
    private val scope = MiriaContest.scope.child("contestPace")

    val feature = BoolSubfeature(
        name = "Contest Pace",
        description = "Replaces the bracket line in the scoreboard with your points and the points you will end with at your current pace",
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

    private class SidebarEdit(val pointsLine: String, val replacement: Component, val removeLine: String?)

    @Volatile
    private var startTimeMs: Long? = null

    @Volatile
    private var startChecked = false

    private var lastLines: List<String>? = null
    private var edit: SidebarEdit? = null

    fun init() {
        onEvent<MiriaContestStartEvent> {
            startTimeMs = it.timeMs
            startChecked = false
        }
    }

    @JvmStatic
    fun replaceSidebarLine(line: MutableComponent): MutableComponent {
        val e = activeEdit() ?: return line
        if (line.string != e.pointsLine) return line
        return e.replacement.copy()
    }

    @JvmStatic
    fun filterSidebar(entries: Collection<PlayerScoreEntry>, scoreboard: Scoreboard): Collection<PlayerScoreEntry> {
        if (!isActive()) return entries
        val lines = entries
            .filterNot { it.isHidden }
            .sortedByDescending { it.value() }
            .take(15)
            .map { rawLine(it, scoreboard) }
            .reversed()
        if (lines != lastLines) {
            lastLines = lines
            edit = if (LocationUtils.mode == MiriaContestUtils.TORRHUS_CANYON_MODE) {
                MiriaContestUtils.parseContestLines(lines)?.let(::buildEdit)
            } else null
        }
        val remove = edit?.removeLine ?: return entries
        return entries.filter { rawLine(it, scoreboard) != remove }
    }

    private fun isActive(): Boolean = MiriaContest.feature.value && feature.value

    private fun activeEdit(): SidebarEdit? = if (isActive()) edit else null

    private fun rawLine(entry: PlayerScoreEntry, scoreboard: Scoreboard): String {
        val team = scoreboard.getPlayersTeam(entry.owner()) ?: return entry.owner()
        return "${team.playerPrefix.string}${entry.owner()}${team.playerSuffix.string}"
    }

    private fun buildEdit(lines: MiriaContestUtils.ContestLines): SidebarEdit {
        val color = lines.bracket?.let { BRACKET_COLORS[it] } ?: NO_BRACKET_COLOR
        val pace = pace(lines.points, lines.timeLeftSeconds)?.let(::formatPoints) ?: "?"
        val replacement = Component.literal(" $color§l${lines.pointsText} §e($pace)")
        return SidebarEdit(lines.pointsLine, replacement, lines.requirementLine)
    }

    private const val CONTEST_LENGTH_SECONDS = 19 * 60 + 30
    private const val MIN_SEEN_LENGTH_SECONDS = 18 * 60 + 30

    private fun pace(points: Double, timeLeftSeconds: Int): Double? {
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
        return points * (elapsed + timeLeftSeconds) / elapsed
    }

    private fun formatPoints(value: Double): String =
        if (value >= 1000) "%.1fk".format(value / 1000) else "%.0f".format(value)
}
