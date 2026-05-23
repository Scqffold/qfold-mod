package scqffold.qfoldmod.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.api.ItemCategories
import scqffold.qfoldmod.api.SkyblockItems.sackNameToIdMap
import scqffold.qfoldmod.api.SkyblockItems
import scqffold.qfoldmod.features.BurrowSpeedFeature
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.trackers.mob.MobData
import scqffold.qfoldmod.trackers.profit.ProfitData
import scqffold.qfoldmod.trackers.profit.ProfitTracker
import scqffold.qfoldmod.utils.ChatUtils

object TrackerEvents {
    fun onChatMessage(message: Component) {
        if (message.string.contains("[QFoldMod]")) return
        if (!TrackerState.isRunning) return

        val text = message.string

        /* Debug */
        val debug = ChatUtils.debugShardMessage(message)
        if (debug != null) {
            ChatUtils.sendMessage("RAW: '$debug'")
        }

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
        if (ChatUtils.isBurrowDug(text)) {
            if (TrackerState.isRunning) {
                val activeTime = TrackerState.getElapsedMs()
                BurrowSpeedFeature.onBurrowDug(activeTime)
            }
            ProfitData.incrementBurrows()
        }

        // rare drops
        ChatUtils.parseRareDrop(text)?.let { result ->
            val skyblockId = SkyblockItems.nameToId[result.item] ?: return@let
            if (skyblockId in ItemCategories.rareDrops) incrementItem(skyblockId)
        }

        // dug out — treasure goes to profit, mobs go to mob tracker
        ChatUtils.parseDugOut(text)?.let { result ->
            if (result.isTreasure) {
                val skyblockId = SkyblockItems.nameToId[result.mob] ?: return@let
                if (skyblockId in ItemCategories.treasures) incrementItem(skyblockId)
            } else {
                if (result.mob in ItemCategories.trackedMobs) MobData.incrementMob(result.mob)
            }
        }

        // shards
        ChatUtils.parseShardDrop(text)?.let { result ->
            val skyblockId = SkyblockItems.mobToShard[result.mobName] ?: return@let
            if (skyblockId in ItemCategories.shards) incrementItem(skyblockId, result.amount.toLong())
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