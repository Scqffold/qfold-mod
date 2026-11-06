package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ScoreboardChangeEvent

data class DateChangeEvent(val date: String) : Event

object SkyblockDateUtils {

    private val formattingRegex = Regex("§.")
    private val dateLineRegex =
        Regex("""^(?:Early|Late)?\s*(?:Spring|Summer|Autumn|Winter)\s+\d{1,2}(?:st|nd|rd|th)$""")

    @Volatile
    private var currentDate: String? = null

    val date: String?
        get() = currentDate

    fun init() {
        onEvent<ScoreboardChangeEvent> { event ->
            val newDate = parseDate(event.lines) ?: return@onEvent
            val previous = currentDate
            if (newDate != previous) {
                currentDate = newDate
                if (previous != null) {
                    EventBus.post(DateChangeEvent(newDate))
                }
            }
        }
    }

    fun parseDate(lines: List<String>): String? {
        for (line in lines) {
            val stripped = line.replace(formattingRegex, "").trim()
            if (dateLineRegex.matches(stripped)) {
                return stripped
            }
        }
        return null
    }
}