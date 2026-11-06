package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.config.dungeons.DungeonsPbs
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3ActionEvent
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature
import kotlin.math.abs

object I4Timer {
    private val scope = DungeonsFeatures.scope.child("i4Timer")

    @Volatile
    var config: Config = Config()

    data class Config(
        val sendToParty: Boolean = false
    )

    val feature = MainFeature(
        name = "I4 Time",
        description = "Displays I4 completion time in chat",
        scope = scope,
        dropdown = listOf(
            BoolSubfeature(
                name = "Send to party chat",
                scope = scope,
                key = "sendToParty"
            )
        )
    )

    fun init() {
        config = scope.load(Config(), Config::class.java)
        onEvent<Phase3ActionEvent> { event ->
            if (!event.isDevice) return@onEvent
            if (!event.outOfSection) return@onEvent
            onI4Complete(event.player)
        }
    }

    private fun onI4Complete(player: String) {
        if (!feature.value) return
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
        if (config.sendToParty) {
            HypixelPartyUtils.sendPartyChat("I4 completed in ${NumberFormatUtils.formatMs(i4Time)}s.")
        }
    }
}