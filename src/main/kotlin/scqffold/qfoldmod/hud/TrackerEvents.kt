package scqffold.qfoldmod.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.api.ItemCategories.sackNameToIdMap
import scqffold.qfoldmod.api.SkyblockItems
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.trackers.mob.MobData
import scqffold.qfoldmod.trackers.profit.ProfitData
import scqffold.qfoldmod.trackers.profit.ProfitTracker
import scqffold.qfoldmod.utils.ChatUtils

object TrackerEvents {

    private val rareDropItems = setOf(
        "SHIMMERING_WOOL",
        "MANTI_CORE",
        "MINOS_RELIC",
        "FATEFUL_STINGER",
        "BRAIN_FOOD",
        "DAEDALUS_STICK",
        "ANTIQUE_REMEDIES",
        "CRETAN_URN",
        "CROCHET_TIGER_PLUSHIE",
        "DWARF_TURTLE_SHELMET",
        "WASHED_UP_SOUVENIR",
        "ENCHANTMENT_ULTIMATE_CHIMERA_1"
    )

    private val treasureItems = setOf(
        "BRAIDED_GRIFFIN_FEATHER",
        "GRIFFIN_FEATHER",
        "MYTHOS_FRAGMENT",
        "MYTH_THE_FISH"
    )

    private val trackedMobs = setOf(
        "Minos Inquisitor",
        "King Minos",
        "Manticore",
        "Sphinx",
        "Minos Champion",
        "Minotaur",
        "Gaia Construct",
        "Harpy",
        "Cretan Bull",
        "Stranded Nymph",
        "Siamese Lynxes",
        "Minos Hunter"
    )

    fun onChatMessage(message: Component) {
        if (message.string.contains("[QFoldMod]")) return
        if (!TrackerState.isRunning) return

        val text = message.string

        // sack drops
        val sackDrops = ChatUtils.parseSackMessageDirect(message)
        if (sackDrops.isNotEmpty()) {
            sackDrops.forEach { drop ->
                val skyblockId = sackNameToIdMap[drop.itemName] ?: return@forEach
                incrementItem(skyblockId, drop.amount.toLong())
            }
            return
        }

        // burrows
        if (text.startsWith("You dug out a Griffin Burrow!") ||
            text.startsWith("You finished the Griffin burrow chain!")) {
            ProfitData.incrementBurrows()
            return
        }

        // rare drops
        ChatUtils.parseRareDrop(text)?.let { result ->
            val skyblockId = SkyblockItems.idFromName(result.item) ?: return@let
            if (skyblockId in rareDropItems) incrementItem(skyblockId)
        }

        // dug out — treasure goes to profit, mobs go to mob tracker
        ChatUtils.parseDugOut(text)?.let { result ->
            if (result.isTreasure) {
                val skyblockId = SkyblockItems.idFromName(result.mob) ?: return@let
                if (skyblockId in treasureItems) incrementItem(skyblockId)
            } else {
                if (result.mob in trackedMobs) MobData.incrementMob(result.mob)
            }
        }

        // specific chat messages
        if (ChatUtils.parseMythFish(text)) incrementItem("MYTH_THE_FISH")
        if (ChatUtils.parseMythDye(text)) incrementItem("DYE_MYTHOLOGICAL")
    }

    private fun incrementItem(skyblockId: String, amount: Long = 1L) {
        val current = ProfitData.getCount(skyblockId)
        ProfitTracker.updateLine(skyblockId, current + amount)
    }
}