package scqffold.qfoldmod.trackers.mob

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.hud.Tracker
import scqffold.qfoldmod.hud.TrackerLine
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.utils.NumberFormatUtils

object MobTracker {

    lateinit var tracker: Tracker

    fun init() {
        val guiConfig = ConfigManager.loadGuiConfig().mobTracker

        tracker = Tracker(
            header = "§e§lMobs",
            trackerLines = arrayOf(
                MobTrackerLine("Minos Inquisitor", "Minos Inquisitor"),
                MobTrackerLine("King Minos",       "King Minos"),
                MobTrackerLine("Manticore",        "Manticore"),
                MobTrackerLine("Sphinx",           "Sphinx"),
                MobTrackerLine("Minos Champion",   "Minos Champion"),
                MobTrackerLine("Minotaur",         "Minotaur"),
                MobTrackerLine("Gaia Construct",   "Gaia Construct"),
                MobTrackerLine("Harpy",            "Harpy"),
                MobTrackerLine("Cretan Bull",      "Cretan Bull"),
                MobTrackerLine("Stranded Nymph",   "Stranded Nymph"),
                MobTrackerLine("Siamese Lynxes",   "Siamese Lynxes"),
                MobTrackerLine("Minos Hunter",     "Minos Hunter"),
                TrackerLine(
                    label = "Total Mobs",
                    labelColor = "§e",
                    valueColor = "§r",
                    getValue = {
                        val total = MobData.getTotalMobs()
                        val elapsedHours = TrackerState.getElapsedMs() / 3_600_000.0
                        val perHour = if (elapsedHours > 0) total / elapsedHours else 0.0
                        val totalStr = "§a${NumberFormatUtils.formatItemCount(total)}"
                        val rateStr = "§7(§b${NumberFormatUtils.formatItemCount(perHour.toLong())}§7/hr)"
                        "$totalStr $rateStr"
                    }
                )
            ),
            x = guiConfig.x,
            y = guiConfig.y,
            scale = guiConfig.scale
        )
    }
}