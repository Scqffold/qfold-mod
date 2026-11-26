package scqffold.qfoldmod.features.foraging.mechanics.miria

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestStartEvent
import scqffold.qfoldmod.core.utils.skyblock.MiriaContestUtils
import scqffold.qfoldmod.core.utils.skyblock.TreeGiftEvent
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.NumberSubfeature
import scqffold.qfoldmod.gui.Subfeature

object LogEstimate {
    private val scope = MiriaContest.scope.child("logEstimate")

    private val trainingAttribute = NumberSubfeature(
        name = "Starlyn Training Attribute",
        scope = scope,
        key = "trainingAttribute",
        default = "10"
    )

    private val supremePerk = NumberSubfeature(
        name = "Starlyn Supreme Perk",
        scope = scope,
        key = "supremePerk",
        default = "100"
    )

    private val torrhusBelt = BoolSubfeature(
        name = "Torrhus Belt",
        scope = scope,
        key = "torrhusBelt"
    )

    private val pointsBonuses = Subfeature(
        name = "Configure points bonuses",
        dropdown = listOf(trainingAttribute, supremePerk, torrhusBelt)
    )

    private val endOfContestEstimate = BoolSubfeature(
        name = "End of contest estimate",
        description = "Sends the estimated Helix logs collected in chat when the contest ends",
        scope = scope,
        key = "endOfContestEstimate"
    )

    val feature = BoolSubfeature(
        name = "Estimate Helix Logs",
        description = "Shows an estimate of the Helix logs you have collected, based on your contest points",
        scope = scope,
        dropdown = listOf(pointsBonuses, endOfContestEstimate)
    )

    private const val POINTS_PER_LOG = 9.0 / 100
    private const val POINTS_PER_TREE_GIFT = 10.0

    private val formattingRegex = Regex("§.")
    private val finalPointsRegex = Regex("""^\[NPC] Miria: You earned a total of ([\d,]+) points!""")

    @Volatile
    var treeGifts = 0
        private set

    fun init() {
        onEvent<TreeGiftEvent> {
            if (LocationUtils.mode == MiriaContestUtils.TORRHUS_CANYON_MODE) treeGifts++
        }

        onEvent<MiriaContestStartEvent> { treeGifts = 0 }

        onEvent<ChatMessageEvent> { event ->
            if (!isActive() || !endOfContestEstimate.value) return@onEvent
            val match = finalPointsRegex.find(event.message.replace(formattingRegex, "")) ?: return@onEvent
            val points = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return@onEvent
            val logs = estimateLogs(points, treeGifts)
            ChatUtils.sendMessage("§aCollected approximately §6${NumberFormatUtils.formatItemCount(Math.round(logs))} Helix Logs§a.")
        }
    }

    fun isActive(): Boolean = MiriaContest.feature.value && feature.value

    fun estimateLine(lines: MiriaContestUtils.ContestLines, treeGifts: Int): Component {
        val logs = estimateLogs(lines.points, treeGifts)
        var text = " §6§l${NumberFormatUtils.formatCoins(logs)}"
        text += if (ContestPace.isActive()) {
            val pace = ContestPace.paceFactor(lines.timeLeftSeconds)?.let { NumberFormatUtils.formatCoins(logs * it) } ?: "?"
            " §e($pace)"
        } else "§6 Logs"
        return Component.literal(text)
    }

    private fun estimateLogs(points: Double, treeGifts: Int): Double =
        ((points / multiplier() - POINTS_PER_TREE_GIFT * treeGifts) / POINTS_PER_LOG).coerceAtLeast(0.0)

    private fun multiplier(): Double {
        val attribute = trainingAttribute.value.toIntOrNull() ?: 0
        val perk = supremePerk.value.toIntOrNull() ?: 0
        return 1 + 0.005 * attribute + 0.002 * perk + if (torrhusBelt.value) 0.10 else 0.0
    }
}
