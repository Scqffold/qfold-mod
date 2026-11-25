package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ScoreboardChangeEvent

data class MiriaBracketChangeEvent(val bracket: String) : Event

data class MiriaContestStartEvent(val timeMs: Long) : Event

object MiriaContestUtils {

    const val NO_BRACKET = "NONE"
    const val TORRHUS_CANYON_MODE = "foraging_3"

    private val formattingRegex = Regex("§.")
    private val bracketLineRegex = Regex("""^([A-Z]{3,})\s+with\s+([\d,.]+[kKmM]?)""")
    private val collectedLineRegex = Regex("""^Collected:\s+([\d,.]+[kKmM]?)""")
    private val requirementLineRegex = Regex("""requires\s+\+[\d,.]+[kKmM]?|^\+[\d,.]+[kKmM]?\s+over\s""")
    private val timeLeftRegex = Regex("""^Miria's Contest (\d{1,2})m(\d{1,2})s$""")
    private val treeGiftRegex = Regex("""^ {33}TREE GIFT$""")

    data class ContestLines(
        val timeLeftSeconds: Int,
        val pointsText: String,
        val points: Double,
        val bracket: String?,
        val pointsLine: String,
        val requirementLine: String?,
    )

    @Volatile
    private var currentBracket: String = NO_BRACKET

    @Volatile
    private var hasSeenFirstBracket = false

    @Volatile
    var treeGifts = 0
        private set

    var sidebarContest: ContestLines? = null
        private set

    private var lastSidebarLines: List<String>? = null

    fun init() {
        onEvent<ScoreboardChangeEvent> { event ->
            if (LocationUtils.mode != TORRHUS_CANYON_MODE) return@onEvent

            val parsed = parseBracket(event.lines)
            if (parsed != NO_BRACKET) updateBracket(parsed)
        }

        onEvent<ChatMessageEvent> { event ->
            if (LocationUtils.mode != TORRHUS_CANYON_MODE) return@onEvent
            if (treeGiftRegex.matches(event.message.replace(formattingRegex, ""))) treeGifts++
        }

        onEvent<DateChangeEvent> {
            currentBracket = NO_BRACKET
            treeGifts = 0
            hasSeenFirstBracket = true
            EventBus.post(MiriaContestStartEvent(System.currentTimeMillis()))
        }
    }

    fun getContestBracket(): String = currentBracket

    private fun updateBracket(newBracket: String) {
        if (newBracket == currentBracket) return
        currentBracket = newBracket
        if (!hasSeenFirstBracket) {
            hasSeenFirstBracket = true
            return
        }
        EventBus.post(MiriaBracketChangeEvent(newBracket))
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
        sidebarContest = if (LocationUtils.mode == TORRHUS_CANYON_MODE) parseContestLines(rawLinesBottomToTop) else null
    }

    fun parseContestLines(lines: List<String>): ContestLines? {
        for (i in lines.indices) {
            val time = timeLeftRegex.find(strip(lines[i])) ?: continue
            val pointsLine = lines.getOrNull(i - 1) ?: return null
            val stripped = strip(pointsLine)
            val bracketMatch = bracketLineRegex.find(stripped)
            val pointsText = bracketMatch?.groupValues?.get(2)
                ?: collectedLineRegex.find(stripped)?.groupValues?.get(1)
                ?: return null
            val points = parsePoints(pointsText) ?: return null
            val requirementLine = lines.getOrNull(i - 2)?.takeIf { requirementLineRegex.containsMatchIn(strip(it)) }
            return ContestLines(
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
