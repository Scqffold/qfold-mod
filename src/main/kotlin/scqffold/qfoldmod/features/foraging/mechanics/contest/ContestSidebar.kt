package scqffold.qfoldmod.features.foraging.mechanics.contest

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.numbers.BlankFormat
import net.minecraft.network.chat.numbers.FixedFormat
import net.minecraft.network.chat.numbers.StyledFormat
import net.minecraft.world.scores.Objective
import net.minecraft.world.scores.PlayerScoreEntry
import net.minecraft.world.scores.Scoreboard
import scqffold.qfoldmod.core.utils.skyblock.ForagingContestUtils

object ContestSidebar {
    private const val POINTS_OWNER = "qfold\$points"
    private const val LOG_ESTIMATE_OWNER = "qfold\$logEstimate"
    private const val BOTTOM_SPACER_OWNER = "qfold\$bottomSpacer"

    private val formattingRegex = Regex("§.")

    private val displayOrder = compareByDescending<PlayerScoreEntry> { it.value() }
        .thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER)

    private class Row(val entry: PlayerScoreEntry, val blank: Boolean)

    private var cachedContest: ForagingContestUtils.ContestLines? = null
    private var cachedTreeGifts = -1
    private var cachedPace = false
    private var cachedLogs = false
    private var pointsLine: Component = Component.empty()
    private var logLine: Component = Component.empty()

    @JvmStatic
    fun filterSidebar(entries: Collection<PlayerScoreEntry>, objective: Objective): Collection<PlayerScoreEntry> {
        val pace = ContestPace.isActive()
        val logs = LogEstimate.isActive()
        if (!pace && !logs) return entries

        val scoreboard = objective.scoreboard
        val sorted = entries.filterNot { it.isHidden }.sortedWith(displayOrder)
        val raw = sorted.map { rawLine(it, scoreboard) }
        ForagingContestUtils.updateSidebarContest(raw.take(15).reversed())
        val contest = ForagingContestUtils.sidebarContest ?: return entries
        refreshLines(contest, pace, logs)

        val format = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT)
        val rows = ArrayList<Row>(sorted.size + 2)
        for ((entry, line) in sorted.zip(raw)) {
            val score = entry.formatValue(format)
            when {
                pace && line == contest.pointsLine -> rows += Row(fake(POINTS_OWNER, pointsLine, score), false)
                pace && line == contest.requirementLine -> {}
                else -> rows += Row(
                    PlayerScoreEntry(entry.owner(), 0, entry.display(), FixedFormat(score)),
                    line.replace(formattingRegex, "").isBlank()
                )
            }
        }

        if (logs && rows.isNotEmpty()) {
            val logRow = Row(fake(LOG_ESTIMATE_OWNER, logLine, null), false)
            val bottom = rows.lastIndex
            if (bottom > 0 && rows[bottom - 1].blank) {
                rows.add(bottom - 1, logRow)
            } else {
                rows.add(bottom, Row(fake(BOTTOM_SPACER_OWNER, Component.empty(), null), true))
                rows.add(bottom, logRow)
            }
        }

        return rows.mapIndexed { i, row ->
            val e = row.entry
            PlayerScoreEntry(e.owner(), rows.size - i, e.display(), e.numberFormatOverride())
        }
    }

    private fun refreshLines(contest: ForagingContestUtils.ContestLines, pace: Boolean, logs: Boolean) {
        val treeGifts = LogEstimate.treeGifts(contest.contest)
        if (contest === cachedContest && treeGifts == cachedTreeGifts && pace == cachedPace && logs == cachedLogs) return
        cachedContest = contest
        cachedTreeGifts = treeGifts
        cachedPace = pace
        cachedLogs = logs
        if (pace) pointsLine = ContestPace.pointsLine(contest)
        if (logs) logLine = LogEstimate.estimateLine(contest)
    }

    private fun fake(owner: String, display: Component, score: Component?): PlayerScoreEntry =
        PlayerScoreEntry(owner, 0, display, score?.let(::FixedFormat) ?: BlankFormat.INSTANCE)

    private fun rawLine(entry: PlayerScoreEntry, scoreboard: Scoreboard): String {
        val team = scoreboard.getPlayersTeam(entry.owner()) ?: return entry.owner()
        return "${team.playerPrefix.string}${entry.owner()}${team.playerSuffix.string}"
    }
}
