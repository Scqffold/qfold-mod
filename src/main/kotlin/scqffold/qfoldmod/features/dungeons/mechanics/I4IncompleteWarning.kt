package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.DelayUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.Phase3ActionEvent
import scqffold.qfoldmod.core.utils.Phase3Utils
import scqffold.qfoldmod.core.utils.SoundUtils
import scqffold.qfoldmod.core.utils.TitleUtils

object I4IncompleteWarning {
    fun init() {
        onEvent<Phase3ActionEvent> { event ->
            if (!event.sectionCleared) return@onEvent
            if (event.section != 4) return@onEvent
            handleI4Warning()
        }
    }

    private fun handleI4Warning() {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.i4Warning) return
        if (Phase3Utils.devicesCompleted < 4) {
            DelayUtils.runAfterMs(500) {
                TitleUtils.showTitle(title = "§cI4 Incomplete")
                SoundUtils.playSound(SoundEvents.NOTE_BLOCK_PLING.value())
                if (DungeonsConfig.currentConfig.i4WarningToParty) {
                    HypixelPartyUtils.sendPartyChat("I4 Incomplete!")
                }
            }
        }
    }
}