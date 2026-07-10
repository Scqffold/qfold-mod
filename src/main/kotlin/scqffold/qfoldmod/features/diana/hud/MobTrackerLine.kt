package scqffold.qfoldmod.features.diana.hud

import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.hud.TrackerLine

class MobTrackerLine(
    label: String,
    val mobName: String
) : TrackerLine(label, label, "§2", "§2", { "" }) {

    override fun format(): String {
        val count = MobData.getCount(mobName)
        val chance = MobData.getMobChance(mobName)
        return "§2$label§7: §b$count §7($chance)"
    }
}