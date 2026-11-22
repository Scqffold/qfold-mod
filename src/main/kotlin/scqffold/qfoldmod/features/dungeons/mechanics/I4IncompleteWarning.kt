package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.minecraft.TitleUtils
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3ActionEvent
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature

object I4IncompleteWarning {
    private val scope = DungeonsFeatures.scope.child("i4Warning")

    private val sendToParty = BoolSubfeature(
        name = "Send to party chat",
        scope = scope,
        key = "sendToParty"
    )

    val feature = MainFeature(
        name = "I4 Incomplete Warning",
        description = "Sends a warning if I4 is not complete in the last section",
        scope = scope,
        dropdown = listOf(sendToParty)
    )

    fun init() {
        onEvent<Phase3ActionEvent> { event ->
            if (!event.sectionCleared) return@onEvent
            if (event.section != 4) return@onEvent
            handleI4Warning()
        }
    }

    private fun handleI4Warning() {
        if (!feature.value) return
        if (Phase3Utils.devicesCompleted < 4) {
            DelayUtils.runAfterMs(500) {
                TitleUtils.showTitle(title = "§cI4 Incomplete")
                SoundUtils.playSound(SoundEvents.NOTE_BLOCK_PLING)
                if (sendToParty.value) {
                    HypixelPartyUtils.sendPartyChat("I4 Incomplete!")
                }
            }
        }
    }
}