package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils.sendPartyChat
import scqffold.qfoldmod.core.utils.MobDeathEvent
import scqffold.qfoldmod.core.utils.MobSpawnEvent
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.data.DianaMobs
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature
import scqffold.qfoldmod.gui.Subfeature

object MobKillTime {
    private const val MAX_TRACK_MS = 60_000L

    private val scope = DianaFeatures.scope.child("mobKillTime")

    val sendToParty = BoolSubfeature(
        name = "Send in party chat",
        description = "Sends rare mob kill times in party chat",
        scope = scope,
        key = "sendToParty"
    )

    private val trackedMobToggles: Map<String, BoolSubfeature> = DianaMobs.rareMobs.associateWith { mob ->
        BoolSubfeature(
            name = mob,
            scope = scope.child("trackedMobs"),
            key = mob,
            default = true
        )
    }

    val trackedMobs = Subfeature(
        name = "Tracked mobs:",
        description = "Choose which rare mobs to time",
        dropdown = trackedMobToggles.values.toList()
    )

    val feature = MainFeature(
        name = "Rare Mob Kill Time",
        description = "Displays time to kill rare mobs in chat",
        scope = scope,
        dropdown = listOf(
            trackedMobs,
            sendToParty
        )
    )

    private class Spawn(val name: String, val startMs: Long, val runic: Boolean)
    private val spawns = HashMap<Int, Spawn>()

    fun init() {
        reset()
        onEvent<MobSpawnEvent> { event -> onMobSpawn(event) }
        onEvent<MobDeathEvent> { event -> onMobDeath(event) }
    }

    private fun onMobSpawn(event: MobSpawnEvent) {
        val now = System.currentTimeMillis()
        prune(now)
        if (!feature.value) return

        val name = DianaMobs.parseDianaMob(event.name) ?: return
        if (trackedMobToggles[name]?.value != true) return

        val health = event.health
        val maxHealth = event.maxHealth
        if (health == null || maxHealth == null || health < maxHealth) return

        val isRunic = event.name.startsWith("Runic ")

        spawns[event.id] = Spawn(name, now, isRunic)
    }

    private fun onMobDeath(event: MobDeathEvent) {
        val now = System.currentTimeMillis()
        prune(now)
        val spawn = spawns.remove(event.id) ?: return

        val formattedKillTime = NumberFormatUtils.formatMs(now - spawn.startMs)
        val runicPrefix = if (spawn.runic) "§5Runic " else ""

        val killTimeMessage = "$runicPrefix§2${spawn.name} §7killed in §e${formattedKillTime}s§7."
        ChatUtils.sendMessage(killTimeMessage)
        if (sendToParty.value) sendPartyChat(killTimeMessage)
    }

    private fun prune(now: Long) {
        spawns.values.removeIf { now - it.startMs > MAX_TRACK_MS }
    }

    fun reset() {
        spawns.clear()
    }
}