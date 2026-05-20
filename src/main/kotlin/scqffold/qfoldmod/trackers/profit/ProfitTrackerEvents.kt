package scqffold.qfoldmod.trackers.profit

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.api.ItemCategories.sackNameToIdMap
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

    fun onChatMessage(message: Component) {
        if (message.string.contains("[QFoldMod]")) return
        if (!TrackerState.isRunning) return

        val sackDrops = ChatUtils.parseSackMessageDirect(message)

        if (sackDrops.isNotEmpty()) {
            sackDrops.forEach { drop ->
                if (sackNameToIdMap.containsKey(drop.itemName)) {
                    val skyblockId = sackNameToIdMap[drop.itemName]
                    if (skyblockId != null) increment(skyblockId, drop.amount.toLong())
                }
            }
            return
        }

        if (message.string.startsWith("You dug out a Griffin Burrow!") || message.string.startsWith("You finished the Griffin burrow chain!")) {
            increment("BURROWS")
            return
        }

        ChatUtils.parseRareDrop(message.string)?.let { result ->
            val skyblockId = SkyblockItems.idFromName(result.item) ?: return@let
            if (skyblockId in rareDropItems) increment(skyblockId)
        }

        ChatUtils.parseDugOut(message.string)?.let { result ->
            val skyblockId = SkyblockItems.idFromName(result.mob) ?: return@let
            if (result.isTreasure && skyblockId in treasureItems) increment(skyblockId)
        }

        if (ChatUtils.parseMythFish(message.string)) increment("MYTH_THE_FISH")
        if (ChatUtils.parseMythDye(message.string)) increment("MYTHOLOGICAL_DYE")
    }

    private fun increment(skyblockId: String, amount: Long = 1L) {
        val current = ProfitData.getCount(skyblockId)
        ProfitTracker.updateLine(skyblockId, current + amount)
    }
}