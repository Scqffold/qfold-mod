package scqffold.qfoldmod.core.events

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.api.ItemCategories
import scqffold.qfoldmod.api.SkyblockItems
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.hud.ProfitTracker
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature

object DianaTrackerEvents {
    fun onChatMessage(message: Component) {
        if (message.string.contains("[QFoldMod]")) return

        if (DianaTrackerState.isStopped) return

        val text = message.string

        // burrows
        if (ChatUtils.isBurrowDug(text)) {
            DianaTrackerState.onBurrowDug()
            val activeTime = DianaTrackerState.getElapsedMs()
            BurrowSpeedFeature.onBurrowDug(activeTime)
            ProfitData.incrementBurrows()
        }

        if (!DianaTrackerState.isRunning) return

        // sack drops
        val sackDrops = ChatUtils.parseSackMessageDirect(message)
        if (sackDrops.isNotEmpty()) {
            sackDrops.forEach { drop ->
                val skyblockId = SkyblockItems.sackNameToIdMap[drop.itemName] ?: return@forEach
                incrementItem(skyblockId, drop.amount.toLong())
            }
            return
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