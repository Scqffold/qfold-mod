package scqffold.qfoldmod.features.general.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.tags.ItemTags
import net.minecraft.world.InteractionHand
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.ArmPoseHooks
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.gui.MainSetting

object SwordBlocking : Feature() {
    private val scope = GeneralFeatures.scope.child("swordBlocking")

    override val setting = MainSetting(
        name = "Sword Blocking",
        description = "Brings back blocking animation for swords",
        scope = scope
    )

    override fun onStart() {
        track(ArmPoseHooks.forceBlock.add { player, stack, hand ->
            val mc = Minecraft.getInstance()
            active && player === mc.player && hand == InteractionHand.MAIN_HAND && mc.gui.screen() == null &&
                mc.options.keyUse.isDown && stack.`is`(ItemTags.SWORDS)
        })
    }
}
