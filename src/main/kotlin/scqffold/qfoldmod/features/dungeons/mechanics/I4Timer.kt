package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.config.dungeons.DungeonsPbs
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.core.utils.Phase3ActionEvent
import scqffold.qfoldmod.core.utils.Phase3Utils
import scqffold.qfoldmod.core.utils.PlayerUtils
import kotlin.math.abs

object I4Timer {
    fun init() {
        onEvent<Phase3ActionEvent> { event ->
            if (!event.isDevice) return@onEvent
            if (!event.outOfSection) return@onEvent
            onI4Complete(event.player)
        }
    }

    private fun onI4Complete(player: String) {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.i4Timer) return
        if (player != PlayerUtils.username) return
        if (abs(PlayerUtils.x - 63.5) > 0.5 || PlayerUtils.y != 127.0 || abs(PlayerUtils.z - 35.5) > 0.5) return
        val currentTime = System.currentTimeMillis()
        val i4Time = currentTime - Phase3Utils.phase3StartMs

        val currentPb = DungeonsPbs.pbData.i4
        val isNewPb = currentPb == -1L || i4Time < currentPb
        if (isNewPb) {
            DungeonsPbs.savePbs(DungeonsPbs.pbData.copy(i4 = i4Time))
        }
        val pbSuffix = if (isNewPb) " §7(§d§lPB§r§7)" else ""
        ChatUtils.sendMessage("§aI4 completed in §e${NumberFormatUtils.formatMs(i4Time)}s$pbSuffix§a.")
        if (DungeonsConfig.currentConfig.i4TimeToParty) {
            HypixelPartyUtils.sendPartyChat("I4 completed in ${NumberFormatUtils.formatMs(i4Time)}s.")
        }
    }
}