package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ScoreboardChangeEvent

data class MiriaBracketChangeEvent(val bracket: String) : Event

object MiriaContestUtils {

    const val NO_BRACKET = "NONE"
    const val TORRHUS_CANYON_MODE = "foraging_3"

    private val formattingRegex = Regex("§.")
    private val bracketLineRegex = Regex("""^([A-Z]{3,})\s+with\s+[\d,.]+[kKmM]?""")

    @Volatile
    private var currentBracket: String = NO_BRACKET

    @Volatile
    private var lastBracketDate: String? = null

    fun init() {
        onEvent<ScoreboardChangeEvent> { event ->
            if (LocationUtils.mode != TORRHUS_CANYON_MODE) return@onEvent

            val parsed = parseBracket(event.lines)
            if (parsed != NO_BRACKET) {
                updateBracket(parsed, SkyblockDateUtils.parseDate(event.lines))
            }
        }

        onEvent<DateChangeEvent> { event ->
            if (event.date != lastBracketDate) {
                updateBracket(NO_BRACKET, event.date)
            }
        }
    }

    fun getContestBracket(): String = currentBracket

    private fun updateBracket(newBracket: String, date: String?) {
        if (newBracket != currentBracket) {
            currentBracket = newBracket
            if (newBracket != NO_BRACKET) {
                lastBracketDate = date
            }
            EventBus.post(MiriaBracketChangeEvent(newBracket))
        }
    }

    private fun parseBracket(lines: List<String>): String {
        for (line in lines) {
            val stripped = line.replace(formattingRegex, "").trim()
            val match = bracketLineRegex.find(stripped) ?: continue
            return match.groupValues[1]
        }
        return NO_BRACKET
    }
}