package scqffold.qfoldmod.features.foraging.mechanics.contest

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.ContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.ForagingContest
import scqffold.qfoldmod.core.utils.skyblock.ForagingContestUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.TreeGiftEvent
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.NumberSetting
import scqffold.qfoldmod.gui.SubSetting

object LogEstimate {
    private val scope = Contests.scope.child("logEstimate")

    private val trainingAttribute = NumberSetting(
        name = "Starlyn Training Attribute",
        scope = scope,
        key = "trainingAttribute",
        default = "10"
    )

    private val supremePerk = NumberSetting(
        name = "Starlyn Supreme Perk",
        scope = scope,
        key = "supremePerk",
        default = "100"
    )

    private val torrhusBelt = BoolSetting(
        name = "Torrhus Belt",
        scope = scope,
        key = "torrhusBelt"
    )

    private val pointsBonuses = SubSetting(
        name = "Configure points bonuses",
        dropdown = listOf(trainingAttribute, supremePerk, torrhusBelt)
    )

    private val endOfContestEstimate = BoolSetting(
        name = "End of contest estimate",
        description = "Sends the estimated logs collected in chat when the contest ends",
        scope = scope,
        key = "endOfContestEstimate"
    )

    val feature = BoolSetting(
        name = "Estimate Logs",
        description = "Shows an estimate of the logs you have collected, based on your contest points",
        scope = scope,
        dropdown = listOf(pointsBonuses, endOfContestEstimate)
    )

    private data class LogType(val treeType: String, val pointsPer100Logs: Double, val color: String)

    private val LOG_TYPES = mapOf(
        ForagingContest.MIRIA to listOf(LogType("Helix", 9.0, "§6")),
        ForagingContest.AGATHA to listOf(LogType("Fig", 3.0, "§a"), LogType("Mangrove", 6.0, "§2")),
    )

    private const val POINTS_PER_TREE_GIFT = 10.0

    private val formattingRegex = Regex("§.")

    @Volatile
    private var treeGiftsByType: Map<ForagingContest, Map<String, Int>> = emptyMap()

    fun subscribe(): List<Subscription> = listOf(
        onEvent<TreeGiftEvent> {
            if (!Contests.active) return@onEvent
            val contest = ForagingContestUtils.contestAt(LocationUtils.mode) ?: return@onEvent
            val counts = treeGiftsByType[contest].orEmpty()
            treeGiftsByType = treeGiftsByType + (contest to counts + (it.treeType to (counts[it.treeType] ?: 0) + 1))
        },

        onEvent<ContestStartEvent> { if (Contests.active) treeGiftsByType = treeGiftsByType - it.contest },

        onEvent<ChatMessageEvent> { event ->
            if (!isActive() || !endOfContestEstimate.value) return@onEvent
            val message = event.message.replace(formattingRegex, "")
            for (contest in ForagingContest.entries) {
                val match = contest.finalPointsRegex.find(message) ?: continue
                val points = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return@onEvent
                val type = chosenType(contest)
                val logs = estimateLogs(contest, points, type)
                ChatUtils.sendMessage("§aCollected approximately ${type.color}${NumberFormatUtils.formatItemCount(Math.round(logs))} ${type.treeType} Logs§a.")
                return@onEvent
            }
        }
    )

    fun reset() {
        treeGiftsByType = emptyMap()
    }

    fun isActive(): Boolean = Contests.active && feature.value

    fun treeGifts(contest: ForagingContest): Int = treeGiftsByType[contest].orEmpty().values.sum()

    fun estimateLine(lines: ForagingContestUtils.ContestLines): Component {
        val type = chosenType(lines.contest)
        val logs = estimateLogs(lines.contest, lines.points, type)
        var text = " ${type.color}§l${NumberFormatUtils.formatCoins(logs)}"
        text += if (ContestPace.isActive()) {
            val pace = ContestPace.paceFactor(lines.contest, lines.timeLeftSeconds)?.let { NumberFormatUtils.formatCoins(logs * it) } ?: "?"
            " §e($pace)"
        } else "${type.color} Logs"
        return Component.literal(text)
    }

    private fun chosenType(contest: ForagingContest): LogType {
        val counts = treeGiftsByType[contest].orEmpty()
        return LOG_TYPES.getValue(contest).maxBy { counts[it.treeType] ?: 0 }
    }

    private fun estimateLogs(contest: ForagingContest, points: Double, type: LogType): Double =
        ((points / multiplier() - POINTS_PER_TREE_GIFT * treeGifts(contest)) * 100 / type.pointsPer100Logs).coerceAtLeast(0.0)

    private fun multiplier(): Double {
        val attribute = trainingAttribute.value.toIntOrNull() ?: 0
        val perk = supremePerk.value.toIntOrNull() ?: 0
        return 1 + 0.005 * attribute + 0.002 * perk + if (torrhusBelt.value) 0.10 else 0.0
    }
}
