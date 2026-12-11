package scqffold.qfoldmod.features.general.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.tags.ItemTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.ArmPoseHooks
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object SwordBlocking : Feature() {
    private val scope = GeneralFeatures.scope.child("swordBlocking")

    private val onlyInSkyblock = BoolSetting(
        name = "Only in SkyBlock",
        description = "Only shows sword blocking while in SkyBlock",
        scope = scope,
        key = "onlyInSkyblock",
        default = false
    )

    private val noBlockRemappedAway = BoolSetting(
        name = "No block when texture remapped away from a sword",
        description = "Swords remapped to a non-sword texture (Resource Pack remaps) don't block",
        scope = scope,
        key = "noBlockRemappedAway",
        default = true
    )

    private val blockRemappedToSword = BoolSetting(
        name = "Block when texture remapped to sword",
        description = "Non-sword items remapped to a sword texture (Resource Pack remaps) block",
        scope = scope,
        key = "blockRemappedToSword",
        default = true
    )

    override val setting = MainSetting(
        name = "Sword Blocking",
        description = "Shows the 1.8 sword blocking animation while holding right click with a sword",
        scope = scope,
        dropdown = listOf(onlyInSkyblock, noBlockRemappedAway, blockRemappedToSword)
    )

    // Render-only: a real item use would slow the player client-side and desync from the server
    override fun onStart() {
        track(ArmPoseHooks.forceBlock.add { player, stack, hand ->
            val mc = Minecraft.getInstance()
            active && player === mc.player && hand == InteractionHand.MAIN_HAND && mc.gui.screen() == null &&
                mc.options.keyUse.isDown && (!onlyInSkyblock.value || LocationUtils.isOnSkyblock) && showsSword(stack)
        })
    }

    private fun showsSword(stack: ItemStack): Boolean {
        val isSword = stack.`is`(ItemTags.SWORDS)
        val remap = ResourcePack.visibleRemap(stack) ?: return isSword
        return if (isSword) !noBlockRemappedAway.value || isSwordId(remap)
        else blockRemappedToSword.value && isSwordId(remap)
    }

    private fun isSwordId(id: Identifier): Boolean =
        BuiltInRegistries.ITEM.get(id).orElse(null)?.`is`(ItemTags.SWORDS) == true
}
