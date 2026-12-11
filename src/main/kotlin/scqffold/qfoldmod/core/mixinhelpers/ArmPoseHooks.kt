package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.core.events.ListenerList

object ArmPoseHooks {
    val forceBlock = ListenerList<(Player, ItemStack, InteractionHand) -> Boolean>()

    @JvmStatic
    fun shouldBlock(player: Player, stack: ItemStack, hand: InteractionHand): Boolean =
        forceBlock.any { it(player, stack, hand) }
}
