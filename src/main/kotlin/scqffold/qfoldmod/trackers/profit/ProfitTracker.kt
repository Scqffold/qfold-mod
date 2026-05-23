package scqffold.qfoldmod.trackers.profit

import scqffold.qfoldmod.api.BazaarApi
import scqffold.qfoldmod.api.ItemCategories
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.hud.Tracker
import scqffold.qfoldmod.hud.TrackerLine
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.utils.NumberFormatUtils

object ProfitTracker {

    lateinit var tracker: Tracker

    fun init() {
        ProfitData.load()
        val guiConfig = ConfigManager.loadGuiConfig().profitTracker

        tracker = Tracker(
            header = "§e§lProfit",
            trackerLines = arrayOf(
                ProfitTrackerLine("Chimera",                 "ENCHANTMENT_ULTIMATE_CHIMERA_1", labelColor = "§d", dropSource = "Minos Inquisitor"),
                ProfitTrackerLine("Shimmering Wool",         "SHIMMERING_WOOL",                labelColor = "§6", dropSource = "King Minos"),
                ProfitTrackerLine("Manti-core",              "MANTI_CORE",                     labelColor = "§6", dropSource = "Manticore"),
                ProfitTrackerLine("Minos Relic",             "MINOS_RELIC",                    labelColor = "§5", dropSource = "Minos Champion"),
                ProfitTrackerLine("Fateful Stinger",         "FATEFUL_STINGER",                labelColor = "§6", dropSource = "Manticore"),
                ProfitTrackerLine("Brain Food",              "BRAIN_FOOD",                     labelColor = "§5", dropSource = "Sphinx"),
                ProfitTrackerLine("Daedalus Stick",          "DAEDALUS_STICK",                 labelColor = "§6", dropSource = "Minotaur"),
                ProfitTrackerLine("Braided Griffin Feather", "BRAIDED_GRIFFIN_FEATHER",        labelColor = "§5"),
                ProfitTrackerLine("Griffin Feather",         "GRIFFIN_FEATHER",                labelColor = "§9"),
                ProfitTrackerLine("Mythos Fragment",         "MYTHOS_FRAGMENT",                labelColor = "§9"),
                TrackerLine(
                    label = "",
                    labelColor = "§5",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(ItemCategories.petItems)
                        "§6${NumberFormatUtils.formatCoins(value)} | §5Pet Items§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                TrackerLine(
                    label = "",
                    labelColor = "§f",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(ItemCategories.shards)
                        "§6${NumberFormatUtils.formatCoins(value)} | §fShards§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                ProfitTrackerLine("Myth the Fish",           "MYTH_THE_FISH",                  labelColor = "§c"),
                ProfitTrackerLine("Mythological Dye",        "DYE_MYTHOLOGICAL",               labelColor = "§2"),
                TrackerLine(
                    label = "",
                    labelColor = "§a",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(ItemCategories.sackItems)
                        "§6${NumberFormatUtils.formatCoins(value)} | §aSack Items§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                TrackerLine(
                    label = "",
                    labelColor = "§r",
                    valueColor = "§r",
                    getValue = {
                        val crownValue = ProfitData.getCrownCoins().toDouble()
                        val multiplier = ProfitData.getPrice("CROWN_COINS")
                        val totalValue = crownValue * multiplier
                        val elapsedHours = TrackerState.getElapsedMs() / 3_600_000.0
                        val crownPerHour = if (elapsedHours > 0) crownValue / elapsedHours else 0.0
                        val totalStr = "§6${NumberFormatUtils.formatCoins(totalValue)}"
                        val crownStr = "§6${NumberFormatUtils.formatCoins(crownValue)}"
                        val rateStr = "§b${NumberFormatUtils.formatCoins(crownPerHour)}"
                        "$totalStr §6| §6Crown§7: $crownStr §7($rateStr§7/hr)"
                    }
                ),
                TrackerLine(
                    label = "Total Profit",
                    labelColor = "§e",
                    valueColor = "§a",
                    getValue = {
                        val total = ProfitData.totalProfit
                        val elapsedHours = TrackerState.getElapsedMs() / 3_600_000.0
                        val perHour = if (elapsedHours > 0) total / elapsedHours else 0.0
                        val totalStr = "§a${NumberFormatUtils.formatCoins(total)}"
                        val rateStr = "§7(§b${NumberFormatUtils.formatCoins(perHour)}§7/hr§7)"
                        "$totalStr $rateStr"
                    }
                ),
                TrackerLine(
                    label = "Burrows",
                    labelColor = "§7",
                    valueColor = "§b",
                    getValue = {
                        val burrows = ProfitData.getBurrows()
                        val elapsedHours = TrackerState.getElapsedMs() / 3_600_000.0
                        val perHour = if (elapsedHours > 0) burrows / elapsedHours else 0.0
                        val countStr = "§f${NumberFormatUtils.formatItemCount(burrows)}"
                        val rateStr = "§7(§b${NumberFormatUtils.formatItemCount(perHour.toLong())}§7/hr§7)"
                        "$countStr $rateStr"
                    }
                ),
                TrackerLine(
                    label = "Time elapsed",
                    labelColor = "§e",
                    valueColor = "§f",
                    getValue = {
                        val color = if (TrackerState.isRunning) "§b" else "§7"
                        "$color${TrackerState.getFormattedTime()}"
                    }
                )
            ),
            x = guiConfig.x,
            y = guiConfig.y,
            scale = guiConfig.scale
        )

        BazaarApi.fetchPrices(
            listOf(
                "GRIFFIN_FEATHER",
                "BRAIDED_GRIFFIN_FEATHER",
                "DAEDALUS_STICK",
                "MYTHOS_FRAGMENT",
                "BRAIN_FOOD",
                "FATEFUL_STINGER"
            )
        ) { prices ->
            ProfitData.updatePrices(prices)
        }
    }

    fun updateLine(skyblockId: String, count: Long) {
        ProfitData.updateCount(skyblockId, count)
    }
}