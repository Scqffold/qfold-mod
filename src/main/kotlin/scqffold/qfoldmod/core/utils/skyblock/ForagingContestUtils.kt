package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ScoreboardChangeEvent
import java.util.concurrent.ConcurrentHashMap

enum class ForagingContest(npcName: String, val mode: String) {
    MIRIA("Miria", "foraging_3"),
    AGATHA("Agatha", "foraging_2");

    val timeLeftRegex = Regex("""^$npcName's Contest (\d{1,2})m(\d{1,2})s$""")
    val finalPointsRegex = Regex("""^\[NPC] $npcName: You earned a total of ([\d,]+) points!""")
}

data class ContestBracketChangeEvent(val contest: ForagingContest, val bracket: String) : Event

data class ContestStartEvent(val contest: ForagingContest, val timeMs: Long) : Event

object ForagingContestUtils : Util() {

    const val NO_BRACKET = "NONE"

    private val formattingRegex = Regex("§.")
    private val bracketLineRegex = Regex("""^([A-Z]{3,})\s+with\s+([\d,.]+[kKmM]?)""")
    private val collectedLineRegex = Regex("""^Collected:\s+([\d,.]+[kKmM]?)""")
    private val requirementLineRegex = Regex("""requires\s+\+[\d,.]+[kKmM]?|^\+[\d,.]+[kKmM]?\s+over\s""")

    data class ContestLines(
        val contest: ForagingContest,
        val timeLeftSeconds: Int,
        val pointsText: String,
        val points: Double,
        val bracket: String?,
        val pointsLine: String,
        val requirementLine: String?,
    )

    private val currentBrackets = ConcurrentHashMap<ForagingContest, String>()

    var sidebarContest: ContestLines? = null
        private set

    private var lastSidebarLines: List<String>? = null

    fun contestAt(mode: String?): ForagingContest? = ForagingContest.entries.firstOrNull { it.mode == mode }

    override fun onStart() {
        track(onEvent<ScoreboardChangeEvent> { event ->
            if (!active) return@onEvent
            val contest = contestAt(LocationUtils.mode) ?: return@onEvent
            val parsed = parseBracket(event.lines)
            if (parsed != NO_BRACKET) updateBracket(contest, parsed)
        })

        track(onEvent<DateChangeEvent> {
            if (!active) return@onEvent
            val now = System.currentTimeMillis()
            for (contest in ForagingContest.entries) {
                currentBrackets.remove(contest)
                EventBus.post(ContestStartEvent(contest, now))
            }
        })
    }

    override fun onStop() {
        currentBrackets.clear()
    }

    private fun updateBracket(contest: ForagingContest, newBracket: String) {
        if (currentBrackets.put(contest, newBracket) == newBracket) return
        EventBus.post(ContestBracketChangeEvent(contest, newBracket))
    }

    private fun parseBracket(lines: List<String>): String {
        for (line in lines) {
            val match = bracketLineRegex.find(strip(line)) ?: continue
            return match.groupValues[1]
        }
        return NO_BRACKET
    }

    fun updateSidebarContest(rawLinesBottomToTop: List<String>) {
        if (rawLinesBottomToTop == lastSidebarLines) return
        lastSidebarLines = rawLinesBottomToTop
        sidebarContest = contestAt(LocationUtils.mode)?.let { parseContestLines(it, rawLinesBottomToTop) }
    }

    fun parseContestLines(contest: ForagingContest, lines: List<String>): ContestLines? {
        for (i in lines.indices) {
            val time = contest.timeLeftRegex.find(strip(lines[i])) ?: continue
            val pointsLine = lines.getOrNull(i - 1) ?: return null
            val stripped = strip(pointsLine)
            val bracketMatch = bracketLineRegex.find(stripped)
            val pointsText = bracketMatch?.groupValues?.get(2)
                ?: collectedLineRegex.find(stripped)?.groupValues?.get(1)
                ?: return null
            val points = parsePoints(pointsText) ?: return null
            val requirementLine = lines.getOrNull(i - 2)?.takeIf { requirementLineRegex.containsMatchIn(strip(it)) }
            return ContestLines(
                contest = contest,
                timeLeftSeconds = time.groupValues[1].toInt() * 60 + time.groupValues[2].toInt(),
                pointsText = pointsText,
                points = points,
                bracket = bracketMatch?.groupValues?.get(1),
                pointsLine = pointsLine,
                requirementLine = requirementLine,
            )
        }
        return null
    }

    private fun parsePoints(text: String): Double? {
        val number = text.dropLastWhile { it.isLetter() }.replace(",", "").toDoubleOrNull() ?: return null
        return when (text.last().lowercaseChar()) {
            'k' -> number * 1_000
            'm' -> number * 1_000_000
            else -> number
        }
    }

    private fun strip(line: String): String = line.replace(formattingRegex, "").trim()
}
