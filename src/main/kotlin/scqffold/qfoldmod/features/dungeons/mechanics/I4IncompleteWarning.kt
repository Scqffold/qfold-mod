package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.core.utils.DelayUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.Phase3Utils
import scqffold.qfoldmod.core.utils.SoundUtils
import scqffold.qfoldmod.core.utils.TitleUtils

object I4IncompleteWarning {
    fun onSectionCleared(result: Phase3Utils.ActionResult) {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.i4Warning) return
        if (result.section != 4) return
        if (Phase3Utils.devicesCompleted < 4) {
            showWarning()
        }
    }

    private fun showWarning() {
        DelayUtils.runAfterMs(500) {
            TitleUtils.showTitle(title = "§cI4 Incomplete")
            SoundUtils.playSound(SoundEvents.NOTE_BLOCK_PLING.value())
            if (DungeonsConfig.currentConfig.i4WarningToParty) {
                HypixelPartyUtils.sendPartyChat("I4 Incomplete!")
            }
        }
    }
}