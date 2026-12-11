package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.NumberSetting

object ShowExtraStats : Feature() {
    private val scope = DungeonsFeatures.scope.child("showExtraStats")

    private val delay = NumberSetting(
        name = "Delay (ms):",
        scope = scope,
        key = "delay",
        default = "0"
    )

    override val setting = MainSetting(
        name = "Show Extra Stats",
        description = "Automatically runs /showextrastats after a dungeon run",
        scope = scope,
        dropdown = listOf(delay)
    )

    override fun onStart() {
        track(onEvent<ChatMessageEvent> { event ->
            if (!active) return@onEvent
            if (TextFormatUtils.strip(event.message).trim() != "> EXTRA STATS <") return@onEvent
            val delayMs = delay.value.toLongOrNull() ?: 0L

            Minecraft.getInstance().execute {
                DelayUtils.runAfterMs(delayMs) {
                    if (!active) return@runAfterMs
                    Minecraft.getInstance().player?.connection?.sendCommand("showextrastats")
                }
            }
        })
    }
}
