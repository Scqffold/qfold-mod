package scqffold.qfoldmod.core.utils

import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent

data class MiriaBracketChangeEvent(val bracket: String) : Event

object MiriaContestUtils {

    const val NO_BRACKET = "NONE"
    const val TORRHUS_CANYON_MODE = "foraging_3"

    private val formattingRegex = Regex("§.")
    private val bracketLineRegex = Regex("""^([A-Z]{3,})\s+with\s+[\d,.]+[kKmM]?""")

    @Volatile
    private var currentBracket: String = NO_BRACKET

    // The Skyblock date this contest's bracket was last advanced under. Contests start the
    // instant a new day begins, so a bracket can already reflect the new date before
    // DateChangeEvent fires for it - comparing against this (rather than trusting every
    // DateChangeEvent as a real reset trigger) prevents a same-day contest's bracket from
    // being wiped back to NONE by a date change it's already accounted for.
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
                updateBracket(NO_BRACKET, null)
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