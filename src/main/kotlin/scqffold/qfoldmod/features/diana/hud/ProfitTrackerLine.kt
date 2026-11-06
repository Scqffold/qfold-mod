package scqffold.qfoldmod.features.diana.hud

import scqffold.qfoldmod.hud.TrackerLine
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.features.diana.data.ProfitData

open class ProfitTrackerLine(
    label: String,
    val skyblockId: String,
    labelColor: String = "§9",
    val coinColor: String = "§6",
    val countColor: String = "§b",
    val dropSource: String? = null
) : TrackerLine(label, label, labelColor, "§f", { "" }) {

    override fun format(): String {
        val coins = NumberFormatUtils.formatCoins(ProfitData.getLineValue(skyblockId))
        val count = NumberFormatUtils.formatItemCount(ProfitData.getCount(skyblockId))
        val chance = if (dropSource != null) {
            val mobCount = MobData.getCount(dropSource)
            val itemCount = ProfitData.getCount(skyblockId)
            " §7(${MobData.getDropChance(itemCount, mobCount)})"
        } else ""
        return "$coinColor$coins | $labelColor$label§7: $countColor$count$chance"
    }
}