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
import kotlin.math.abs

object I4Timer : Feature() {
    private val scope = DungeonsFeatures.scope.child("i4Timer")

    private val sendToParty = BoolSetting(
        name = "Send to party chat",
        scope = scope,
        key = "sendToParty"
    )

    override val setting = MainSetting(
        name = "I4 Time",
        description = "Displays I4 completion time in chat",
        scope = scope,
        dropdown = listOf(sendToParty)
    )

    override fun onStart() {
        track(onEvent<Phase3ActionEvent> { event ->
            if (!active) return@onEvent
            if (!event.isDevice) return@onEvent
            if (!event.outOfSection) return@onEvent
            onI4Complete(event.player)
        })
    }

    private fun onI4Complete(player: String) {
        if (!active) return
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
        if (sendToParty.value) {
            HypixelPartyUtils.sendPartyChat("I4 completed in ${NumberFormatUtils.formatMs(i4Time)}s.")
        }
    }
}