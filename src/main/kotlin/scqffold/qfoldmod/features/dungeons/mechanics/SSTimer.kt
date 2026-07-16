package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.config.dungeons.DungeonsPbs
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.core.utils.Phase3Utils
import scqffold.qfoldmod.core.utils.PlayerUtils

object SSTimer {
    fun onDeviceComplete(result: Phase3Utils.ActionResult) {
        if (result.section != 1 || result.outOfSection) return
        onSSComplete(result.player)
    }

    private fun onSSComplete(player: String) {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.ssTimer) return
        val currentTime = System.currentTimeMillis()
        val ssTime = currentTime - Phase3Utils.phase3StartMs
        if (player == PlayerUtils.username) {
            val currentPb = DungeonsPbs.pbData.ss
            val isNewPb = currentPb == -1L || ssTime < currentPb
            if (isNewPb) {
                DungeonsPbs.savePbs(DungeonsPbs.pbData.copy(ss = ssTime))
            }
            val pbSuffix = if (isNewPb) " §7(§d§lPB§r§7)" else ""
            ChatUtils.sendMessage("§aYou completed Simon Says in §e${NumberFormatUtils.formatMs(ssTime)}s$pbSuffix§a.")
        } else {
            ChatUtils.sendMessage("§aSimon Says completed in §e${NumberFormatUtils.formatMs(ssTime)}s§a.")
        }
        if (DungeonsConfig.currentConfig.ssTimeToParty) {
            HypixelPartyUtils.sendPartyChat("Simon Says completed in ${NumberFormatUtils.formatMs(ssTime)}s.")
        }
    }
}