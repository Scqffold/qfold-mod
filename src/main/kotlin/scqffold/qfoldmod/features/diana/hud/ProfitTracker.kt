package scqffold.qfoldmod.features.diana.hud

import scqffold.qfoldmod.config.diana.DianaFeatures
import scqffold.qfoldmod.hud.Tracker
import scqffold.qfoldmod.hud.TrackerLine
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.features.diana.data.DianaDrops
import scqffold.qfoldmod.features.diana.data.ProfitData

object ProfitTracker {

    lateinit var tracker: Tracker

    fun init() {
        ProfitData.load()
        val guiConfig = DianaFeatures.currentConfig.profitTracker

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
                    id = "Treasures",
                    label = "",
                    labelColor = "§6",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(DianaDrops.treasures)
                        "§6${NumberFormatUtils.formatCoins(value)} | §6Treasures§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                ProfitTrackerLine("Antique Remedies",        "ANTIQUE_REMEDIES",               labelColor = "§5"),
                ProfitTrackerLine("Cretan Urn",              "CRETAN_URN",                     labelColor = "§5"),
                ProfitTrackerLine("Crochet Tiger Plushie",   "CROCHET_TIGER_PLUSHIE",          labelColor = "§5"),
                ProfitTrackerLine("Dwarf Turtle Shelmet",    "DWARF_TURTLE_SHELMET",           labelColor = "§5"),
                ProfitTrackerLine("Washed-up Souvenir",      "WASHED_UP_SOUVENIR",             labelColor = "§5"),
                TrackerLine(
                    id = "Pet Items",
                    label = "",
                    labelColor = "§5",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(DianaDrops.petItems)
                        "§6${NumberFormatUtils.formatCoins(value)} | §5Pet Items§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                ProfitTrackerLine("Cretan Bull Shard",       "SHARD_CRETAN_BULL",              labelColor = "§f"),
                ProfitTrackerLine("Harpy Shard",             "SHARD_HARPY",                    labelColor = "§f"),
                ProfitTrackerLine("Minotaur Shard",          "SHARD_MINOTAUR",                 labelColor = "§9"),
                ProfitTrackerLine("Sphinx Shard",            "SHARD_SPHINX",                   labelColor = "§5"),
                ProfitTrackerLine("King Minos Shard",        "SHARD_KING_MINOS",               labelColor = "§5"),
                TrackerLine(
                    id = "Shards",
                    label = "",
                    labelColor = "§f",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(DianaDrops.shards)
                        "§6${NumberFormatUtils.formatCoins(value)} | §fShards§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                ProfitTrackerLine("Myth the Fish",           "MYTH_THE_FISH",                  labelColor = "§c"),
                ProfitTrackerLine("Mythological Dye",        "DYE_MYTHOLOGICAL",               labelColor = "§2"),
                ProfitTrackerLine("Enchanted Gold Ingot",    "ENCHANTED_GOLD",                 labelColor = "§a"),
                ProfitTrackerLine("Ancient Claw",            "ANCIENT_CLAW",                   labelColor = "§9"),
                ProfitTrackerLine("Enchanted Ancient Claw",  "ENCHANTED_ANCIENT_CLAW",         labelColor = "§5"),
                TrackerLine(
                    id = "Sack Items",
                    label = "",
                    labelColor = "§a",
                    valueColor = "§r",
                    getValue = {
                        val (count, value) = ProfitData.getTotals(DianaDrops.sackItems)
                        "§6${NumberFormatUtils.formatCoins(value)} | §aSack Items§7: §b${NumberFormatUtils.formatItemCount(count)}"
                    }
                ),
                TrackerLine(
                    id = "Crown",
                    label = "",
                    labelColor = "§r",
                    valueColor = "§r",
                    getValue = {
                        val crownValue = ProfitData.getCrownCoins().toDouble()
                        val multiplier = ProfitData.getPrice("CROWN_COINS")
                        val totalValue = crownValue * multiplier
                        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
                        val crownPerHour = if (elapsedHours > 0) crownValue / elapsedHours else 0.0
                        val totalStr = "§6${NumberFormatUtils.formatCoins(totalValue)}"
                        val crownStr = "§6${NumberFormatUtils.formatCoins(crownValue)}"
                        val rateStr = "§b${NumberFormatUtils.formatCoins(crownPerHour)}"
                        "$totalStr §6| §6Crown§7: $crownStr §7($rateStr§7/hr)"
                    }
                ),
                TrackerLine(
                    id = "Total Profit",
                    label = "Total Profit",
                    labelColor = "§e",
                    valueColor = "§a",
                    getValue = {
                        val total = ProfitData.totalProfit
                        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
                        val perHour = if (elapsedHours > 0) total / elapsedHours else 0.0
                        val totalStr = "§a${NumberFormatUtils.formatCoins(total)}"
                        val rateStr = "§7(§b${NumberFormatUtils.formatCoins(perHour)}§7/hr§7)"
                        "$totalStr $rateStr"
                    }
                ),
                TrackerLine(
                    id = "Burrows",
                    label = "Burrows",
                    labelColor = "§7",
                    valueColor = "§b",
                    getValue = {
                        val burrows = ProfitData.getBurrows()
                        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
                        val perHour = if (elapsedHours > 0) burrows / elapsedHours else 0.0
                        val countStr = "§f${NumberFormatUtils.formatItemCount(burrows)}"
                        val rateStr = "§7(§b${NumberFormatUtils.formatItemRate(perHour)}§7/hr§7)"
                        "$countStr $rateStr"
                    }
                ),
                TrackerLine(
                    id = "Time Elapsed",
                    label = "Time elapsed",
                    labelColor = "§e",
                    valueColor = "§f",
                    getValue = {
                        val color = if (DianaTrackerState.isRunning) "§b" else "§7"
                        "$color${DianaTrackerState.getFormattedTime()}"
                    }
                )
            ),
            getHiddenLines = { DianaFeatures.currentConfig.profitTracker.hiddenLines },
            x = guiConfig.x,
            y = guiConfig.y,
            scale = guiConfig.scale,
            baseWidth = 150
        )
    }

    fun updateLine(skyblockId: String, count: Long) {
        ProfitData.updateCount(skyblockId, count)
    }
}