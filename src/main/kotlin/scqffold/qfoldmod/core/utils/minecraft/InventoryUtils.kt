package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onPacket

class InventoryUpdateEvent(val slot: Int, val stack: ItemStack) : Event

object InventoryUtils {
    fun init() {
        onPacket<ClientboundContainerSetSlotPacket> { packet ->
            if (packet.containerId == 0) post(packet.slot, packet.item)
        }
        onPacket<ClientboundSetPlayerInventoryPacket> { packet -> post(packet.slot(), packet.contents()) }
    }

    private fun post(slot: Int, stack: ItemStack) {
        Minecraft.getInstance().execute { EventBus.post(InventoryUpdateEvent(slot, stack)) }
    }
}