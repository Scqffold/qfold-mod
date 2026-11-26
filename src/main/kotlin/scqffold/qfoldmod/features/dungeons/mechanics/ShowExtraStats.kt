package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.NumberSubfeature

object ShowExtraStats {
    private val scope = DungeonsFeatures.scope.child("showExtraStats")

    private val delay = NumberSubfeature(
        name = "Delay (ms):",
        scope = scope,
        key = "delay",
        default = "0"
    )

    val feature = MainFeature(
        name = "Show Extra Stats",
        description = "Automatically runs /showextrastats after a dungeon run",
        scope = scope,
        dropdown = listOf(delay)
    )

    fun init() {
        onEvent<ChatMessageEvent> { event ->
            if (!feature.value) return@onEvent
            if (TextFormatUtils.strip(event.message).trim() != "> EXTRA STATS <") return@onEvent
            val delayMs = delay.value.toLongOrNull() ?: 0L

            Minecraft.getInstance().execute {
                DelayUtils.runAfterMs(delayMs) {
                    Minecraft.getInstance().player?.connection?.sendCommand("showextrastats")
                }
            }
        }
    }
}
