package scqffold.qfoldmod.core.utils

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import kotlin.math.roundToLong

sealed class MobEvent(val id: Int, val tag: MobNametag) : Event {
    val name get() = tag.name
    val health get() = tag.health
    val maxHealth get() = tag.maxHealth
}

class MobSpawnEvent(id: Int, tag: MobNametag) : MobEvent(id, tag)
class MobHealthEvent(id: Int, tag: MobNametag, val previousHealth: Long?) : MobEvent(id, tag)
class MobDeathEvent(id: Int, tag: MobNametag) : MobEvent(id, tag)
class MobCocoonEvent(val name: String) : Event

object SkyblockMobUtils {
    private const val FORGET_AFTER_TICKS = 20 * 60

    private class Tracked(var tag: MobNametag, var goneAt: Long = -1L, var dead: Boolean = false)

    private val tracked = HashMap<Int, Tracked>()
    private var ticks = 0L

    private val cocoonRegex = Regex("""^CAUGHT! You cocooned an? (.+?)!$""")

    fun init() {
        onEvent<NametagEvent> { event -> onNametag(event.id, event.name) }
        onEvent<NametagRemovedEvent> { event -> tracked[event.id]?.goneAt = ticks }
        onEvent<NametagResetEvent> { tracked.clear() }
        onEvent<ChatMessageEvent> { event -> parseCocoon(event.message) }

        ClientTickEvents.END_CLIENT_TICK.register {
            ticks++
            if (ticks % 20 == 0L) prune()
        }
    }

    private fun onNametag(id: Int, component: Component) {
        val tag = MobNametag.parse(component) ?: return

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

    private fun parseCocoon(message: String) {
        val name = cocoonRegex.find(message)?.groupValues?.get(1) ?: return
        Minecraft.getInstance().execute { EventBus.post(MobCocoonEvent(name)) }
    }
}

data class MobNametag(
    val level: Int,
    val typeIcons: List<String>,
    val name: String,
    val health: Long?,
    val maxHealth: Long?,
    val runic: Boolean
) {
    companion object {
        private const val NUM = """[\d,]+(?:\.\d+)?[kKmMbB]?"""

        private val PATTERN = Regex("""^\[Lv(\d+)]\s*((?:\p{Co}\s*)+)(.+?)(?:\s+($NUM)(?:/($NUM))?\u2764)?\s*$""")
        private val ICON = Regex("""\p{Co}""")
        private val DARK_PURPLE = net.minecraft.network.chat.TextColor.fromLegacyFormat(net.minecraft.ChatFormatting.DARK_PURPLE)

        //WUMPA DEBUG---
        private var doWumpa = true
        //WUMPA DEBUG END---

        fun parse(component: Component): MobNametag? {
            val raw = component.string
            if (doWumpa) {
                if (Regex("""Wumpa""").find(raw) != null) {
                    doWumpa = false
                    var sparkleText = "(not sparkling)"
                    if (Regex("""SPARKLING""").find(raw) != null) sparkleText = "(SPARKLING!)"
                    HypixelPartyUtils.notifyParty("$raw $sparkleText")
                    DelayUtils.runAfterMs(10000L) {
                        doWumpa = true
                    }
                }
            }
            val m = PATTERN.find(raw) ?: return null
            return MobNametag(
                level = m.groupValues[1].toInt(),
                typeIcons = ICON.findAll(m.groupValues[2]).map { it.value }.toList(),
                name = m.groupValues[3],
                health = parseAmount(m.groupValues[4]),
                maxHealth = parseAmount(m.groupValues[5]),
                runic = isRunic(component),
            )
        }

        private fun isRunic(component: Component): Boolean {
            var runic = false
            component.visit(
                { style, str ->
                    if (str.isEmpty()) {
                        java.util.Optional.empty()
                    } else {
                        runic = str.startsWith("[") && style.color == DARK_PURPLE
                        java.util.Optional.of(Unit)
                    }
                },
                net.minecraft.network.chat.Style.EMPTY
            )
            return runic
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