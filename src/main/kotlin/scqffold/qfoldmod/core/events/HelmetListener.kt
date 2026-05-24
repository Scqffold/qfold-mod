package scqffold.qfoldmod.core.events

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.QFoldMod.mc
import scqffold.qfoldmod.features.diana.mechanics.CrownTracker

object HelmetListener {

    private var lastHelmet: ItemStack = ItemStack.EMPTY

    fun register() {
        ClientTickEvents.END_CLIENT_TICK.register {
            val player = mc.player ?: return@register
            val currentHelmet = player.getItemBySlot(EquipmentSlot.HEAD)

            if (currentHelmet != lastHelmet) {
                lastHelmet = currentHelmet
                CrownTracker.onHelmetChanged(currentHelmet)
            }
        }
    }
}