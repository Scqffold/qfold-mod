package scqffold.qfoldmod.core.utils.hypixel

data class HypixelPlayer(
    val username: String,
    val rank: String? = null
)

object HypixelPlayerUtils {
    const val PLAYER = """(?:\[[^]]+]\s+)?\w+"""

    private val PARSER_REGEX = Regex("""^(?:\[(?<rank>[^]]+)]\s+)?(?<name>\w+)$""")

    fun parsePlayer(raw: String): HypixelPlayer? {
        val match = PARSER_REGEX.find(raw.trim()) ?: return null
        val name = match.groups["name"]?.value ?: return null
        val rank = match.groups["rank"]?.value

        return HypixelPlayer(username = name, rank = rank)
    }
}