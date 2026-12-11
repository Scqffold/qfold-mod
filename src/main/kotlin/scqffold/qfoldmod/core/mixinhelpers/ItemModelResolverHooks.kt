package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.core.events.ListenerList

object ItemModelResolverHooks {
    val itemModel = ListenerList<(ItemStack, Identifier) -> Identifier?>()

    @JvmStatic
    fun resolveItemModel(stack: ItemStack, modelId: Identifier): Identifier? =
        itemModel.firstNotNullOrNull { it(stack, modelId) }
}
