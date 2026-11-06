package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundLoginPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.network.protocol.game.ClientboundRespawnPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onPacket
import java.util.Optional

class NametagEvent(
    val id: Int,
    val name: Component,
    val text: String,          // name.string, computed once
    val previous: Component?   // null the first time this entity's nametag is seen
) : Event {
    val isNew get() = previous == null
}

class NametagRemovedEvent(val id: Int) : Event
class NametagResetEvent : Event

object NametagUtils {
    private val names = HashMap<Int, Component>()

    fun textOf(id: Int): String? = names[id]?.string

    fun init() {
        onPacket<ClientboundSetEntityDataPacket> { packet -> onEntityData(packet) }
        onPacket<ClientboundRemoveEntitiesPacket> { packet -> onRemoved(packet) }
        onPacket<ClientboundRespawnPacket> { reset() }
        onPacket<ClientboundLoginPacket> { reset() }
    }

    private fun onEntityData(packet: ClientboundSetEntityDataPacket) {
        for (item in packet.packedItems()) {
            val optional = item.value() as? Optional<*> ?: continue
            if (!optional.isPresent) continue
            val name = optional.get() as? Component ?: continue
            val id = packet.id()
            val text = name.string
            Minecraft.getInstance().execute { onName(id, name, text) }
            return
        }
    }

    private fun onRemoved(packet: ClientboundRemoveEntitiesPacket) {
        val ids = packet.entityIds.toIntArray()
        Minecraft.getInstance().execute {
            for (id in ids) if (names.remove(id) != null) EventBus.post(NametagRemovedEvent(id))
        }
    }

    private fun reset() {
        Minecraft.getInstance().execute {
            names.clear()
            EventBus.post(NametagResetEvent())
        }
    }

    private fun onName(id: Int, name: Component, text: String) {
        val previous = names.put(id, name)
        if (previous == name) return // same nametag resent
        EventBus.post(NametagEvent(id, name, text, previous))
    }
}