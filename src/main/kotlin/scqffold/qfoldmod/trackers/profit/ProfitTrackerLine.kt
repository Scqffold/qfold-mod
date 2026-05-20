package scqffold.qfoldmod.trackers.profit

import scqffold.qfoldmod.hud.TrackerLine
import scqffold.qfoldmod.utils.NumberFormatUtils

open class ProfitTrackerLine(
    label: String,
    val skyblockId: String,
    labelColor: String = "§9",
    val coinColor: String = "§6",
    val countColor: String = "§b"
) : TrackerLine(label, labelColor, "§f", { "" }) {

    override fun format(): String {
        val coins = NumberFormatUtils.formatCoins(ProfitData.getLineValue(skyblockId))
        val count = NumberFormatUtils.formatItemCount(ProfitData.getCount(skyblockId))
        return "$coinColor$coins | $labelColor$label§7: $countColor$count"
    }
}