package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.config.dungeons.DungeonsPbs
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3ActionEvent
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object SSTimer : Feature() {
    private val scope = DungeonsFeatures.scope.child("ssTimer")

    private val sendToParty = BoolSetting(
        name = "Send to party chat",
        scope = scope,
        key = "sendToParty"
    )

    override val setting = MainSetting(
        name = "Simon Says Time",
        description = "Displays simon says completion time in chat",
        scope = scope,
        dropdown = listOf(sendToParty)
    )

    override fun onStart() {
        track(onEvent<Phase3ActionEvent> { event ->
            if (!active) return@onEvent
            if (!event.isDevice) return@onEvent
            if (event.section != 1 || event.outOfSection) return@onEvent
            onSSComplete(event.player)
        })
    }

    private fun onSSComplete(player: String) {
        if (!active) return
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
        if (sendToParty.value) {
            HypixelPartyUtils.sendPartyChat("Simon Says completed in ${NumberFormatUtils.formatMs(ssTime)}s.")
        }
    }
}