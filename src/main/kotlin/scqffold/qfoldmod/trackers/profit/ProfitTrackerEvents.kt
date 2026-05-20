package scqffold.qfoldmod.trackers.profit

import scqffold.qfoldmod.api.SkyblockItems
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.utils.ChatUtils

object ProfitTrackerEvents {

    private val rareDropItems = setOf(
        "SHIMMERING_WOOL",
        "MANTI_CORE",
        "MINOS_RELIC",
        "FATEFUL_STINGER",
        "BRAIN_FOOD",
        "DAEDALUS_STICK",
        "DWARF_TURTLE_SHELMET",
        "ANTIQUE_REMEDIES",
        "CROCHET_TIGER_PLUSHIE",
        "WASHED_UP_SOUVENIR",
        "ENCHANTMENT_ULTIMATE_CHIMERA_1"
    )

    private val treasureItems = setOf(
        "BRAIDED_GRIFFIN_FEATHER",
        "GRIFFIN_FEATHER",
        "MYTHOS_FRAGMENT",
        "MYTH_THE_FISH"
    )

    fun onChatMessage(message: String) {
        if (!TrackerState.isRunning) return

        ChatUtils.parseRareDrop(message)?.let { result ->
            val skyblockId = SkyblockItems.idFromName(result.item) ?: return@let
            if (skyblockId in rareDropItems) increment(skyblockId)
        }

        ChatUtils.parseDugOut(message)?.let { result ->
            val skyblockId = SkyblockItems.idFromName(result.mob) ?: return@let
            if (result.isTreasure && skyblockId in treasureItems) increment(skyblockId)
        }
    }

    private fun increment(skyblockId: String, amount: Long = 1L) {
        val current = ProfitData.getCount(skyblockId)
        ProfitTracker.updateLine(skyblockId, current + amount)
    }
}