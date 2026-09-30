package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.level.Level
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import kotlin.math.abs
import kotlin.math.roundToLong

sealed class MobEvent(val mob: LivingEntity, val tag: MobNametag) : Event {
    val id get() = mob.id
    val name get() = tag.name
    val health get() = tag.health
    val maxHealth get() = tag.maxHealth
}

class MobSpawnEvent(mob: LivingEntity, tag: MobNametag) : MobEvent(mob, tag)
class MobHealthEvent(mob: LivingEntity, tag: MobNametag, val previousHealth: Long?) : MobEvent(mob, tag)
class MobDeathEvent(mob: LivingEntity, tag: MobNametag) : MobEvent(mob, tag)

object SkyblockMobUtils {
    private const val FORGET_AFTER_TICKS = 20 * 60

    private val pending = mutableListOf<LivingEntity>()

    private class Tracked(var raw: String, var tag: MobNametag, var lastSeen: Long, var dead: Boolean = false)
    private val tracked = HashMap<Int, Tracked>()

    private var lastLevel: Level? = null
    private var ticks = 0L

    fun init() {
        ClientEntityEvents.ENTITY_LOAD.register { entity, _ ->
            if (entity is LivingEntity && entity !is ArmorStand && entity !== Minecraft.getInstance().player) {
                pending += entity
            }
        }
        ClientTickEvents.END_CLIENT_TICK.register { tick() }
    }

    private fun tick() {
        ticks++
        val level = Minecraft.getInstance().level
        if (level !== lastLevel) {
            lastLevel = level
            pending.clear()
            tracked.clear()
        }
        if (level == null) return

        val pendingIter = pending.iterator()
        while (pendingIter.hasNext()) {
            val mob = pendingIter.next()
            if (mob.isRemoved) { pendingIter.remove(); continue }
            val stand = nametagStand(level, mob) ?: continue
            pendingIter.remove()
            onNametagFound(mob, stand)
        }

        val trackedIter = tracked.entries.iterator()
        while (trackedIter.hasNext()) {
            val (id, t) = trackedIter.next()
            val mob = level.getEntity(id) as? LivingEntity
            if (mob == null) {
                if (ticks - t.lastSeen > FORGET_AFTER_TICKS) trackedIter.remove()
                continue
            }
            t.lastSeen = ticks

            val stand = level.getEntity(id + 1) as? ArmorStand ?: continue
            val raw = stand.customName?.string ?: continue
            if (raw == t.raw) continue
            t.raw = raw
            val tag = MobNametag.parse(raw) ?: continue
            val previous = t.tag.health
            t.tag = tag
            if (tag.health == previous) continue

            EventBus.post(MobHealthEvent(mob, tag, previous))
            if (tag.health == 0L && !t.dead) {
                t.dead = true
                EventBus.post(MobDeathEvent(mob, tag))
            }
        }
    }

    private fun onNametagFound(mob: LivingEntity, stand: ArmorStand) {
        val raw = stand.customName!!.string
        val tag = MobNametag.parse(raw) ?: return
        if (tracked.containsKey(mob.id)) return
        tracked[mob.id] = Tracked(raw, tag, ticks)
        EventBus.post(MobSpawnEvent(mob, tag))
    }

    private fun nametagStand(level: Level, mob: LivingEntity): ArmorStand? {
        val stand = level.getEntity(mob.id + 1) as? ArmorStand ?: return null
        if (stand.customName == null) return null
        if (abs(stand.x - mob.x) > 2.0 || abs(stand.z - mob.z) > 2.0) return null
        return stand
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