package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundLoginPacket
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.network.protocol.game.ClientboundRespawnPacket
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onPacket
import java.util.*
import kotlin.math.roundToLong

sealed class MobEvent(val id: Int, val tag: MobNametag) : Event {
    val name get() = tag.name
    val health get() = tag.health
    val maxHealth get() = tag.maxHealth
}

class MobSpawnEvent(id: Int, tag: MobNametag) : MobEvent(id, tag)
class MobHealthEvent(id: Int, tag: MobNametag, val previousHealth: Long?) : MobEvent(id, tag)
class MobDeathEvent(id: Int, tag: MobNametag) : MobEvent(id, tag)

object SkyblockMobUtils {
    private const val FORGET_AFTER_TICKS = 20 * 60

    private class Tracked(var tag: MobNametag, var goneAt: Long = -1L, var dead: Boolean = false)

    private val tracked = HashMap<Int, Tracked>()
    private var ticks = 0L

    fun init() {
        onPacket<ClientboundSetEntityDataPacket> { packet -> onEntityData(packet) }
        onPacket<ClientboundRemoveEntitiesPacket> { packet -> onRemoved(packet) }
        onPacket<ClientboundRespawnPacket> { Minecraft.getInstance().execute { tracked.clear() } }
        onPacket<ClientboundLoginPacket> { Minecraft.getInstance().execute { tracked.clear() } }

        ClientTickEvents.END_CLIENT_TICK.register {
            ticks++
            if (ticks % 20 == 0L) prune()
        }
    }

    private fun onEntityData(packet: ClientboundSetEntityDataPacket) {
        for (item in packet.packedItems()) {
            val optional = item.value() as? Optional<*> ?: continue
            if (!optional.isPresent) continue
            val name = optional.get() as? Component ?: continue
            val tag = MobNametag.parse(name.string) ?: return
            val id = packet.id()
            Minecraft.getInstance().execute { onNametag(id, tag) }
            return
        }
    }

    private fun onRemoved(packet: ClientboundRemoveEntitiesPacket) {
        val ids = packet.entityIds.toIntArray()
        Minecraft.getInstance().execute {
            for (id in ids) tracked[id]?.goneAt = ticks
        }
    }

    // Main thread
    private fun onNametag(id: Int, tag: MobNametag) {
        val t = tracked[id]
        if (t == null) {
            tracked[id] = Tracked(tag)
            EventBus.post(MobSpawnEvent(id, tag))
            return
        }

        t.goneAt = -1L
        val previous = t.tag.health
        t.tag = tag
        if (tag.health == previous) return

        EventBus.post(MobHealthEvent(id, tag, previous))
        if (tag.health == 0L && !t.dead) {
            t.dead = true
            EventBus.post(MobDeathEvent(id, tag))
        }
    }

    private fun prune() {
        tracked.values.removeIf { it.goneAt >= 0 && ticks - it.goneAt > FORGET_AFTER_TICKS }
    }
}

data class MobNametag(
    val level: Int,
    val typeIcons: List<String>,
    val name: String,
    val health: Long?,
    val maxHealth: Long?,
) {
    companion object {
        private const val NUM = """[\d,]+(?:\.\d+)?[kKmMbB]?"""

        private val PATTERN = Regex(
            """^\[Lv(\d+)]\s*((?:\p{Co}\s*)+)(.+?)(?:\s+($NUM)(?:/($NUM))?\u2764)?\s*$"""
        )
        private val ICON = Regex("""\p{Co}""")

        fun parse(raw: String): MobNametag? {
            val m = PATTERN.find(raw) ?: return null
            return MobNametag(
                level = m.groupValues[1].toInt(),
                typeIcons = ICON.findAll(m.groupValues[2]).map { it.value }.toList(),
                name = m.groupValues[3],
                health = parseAmount(m.groupValues[4]),
                maxHealth = parseAmount(m.groupValues[5]),
            )
        }

        private fun parseAmount(s: String): Long? {
            if (s.isEmpty()) return null
            val last = s.last()
            val multiplier = when (last.lowercaseChar()) {
                'k' -> 1e3
                'm' -> 1e6
                'b' -> 1e9
                else -> 1.0
            }
            val digits = if (last.isLetter()) s.dropLast(1) else s
            val value = digits.replace(",", "").toDoubleOrNull() ?: return null
            return (value * multiplier).roundToLong()
        }
    }
}