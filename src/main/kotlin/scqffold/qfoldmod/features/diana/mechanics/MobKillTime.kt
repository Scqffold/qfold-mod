package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import scqffold.qfoldmod.config.diana.DianaPbs
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.events.onHypixelPacket
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils.sendPartyChat
import scqffold.qfoldmod.core.utils.skyblock.MobCocoonEvent
import scqffold.qfoldmod.core.utils.skyblock.MobDeathEvent
import scqffold.qfoldmod.core.utils.skyblock.MobSpawnEvent
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.data.DianaMobSpawnEvent
import scqffold.qfoldmod.features.diana.data.DianaMobs
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.SubSetting

object MobKillTime : Feature() {
    private const val MAX_TRACK_MS = 60_000L
    private const val TICK_WINDOW = 5
    private const val COCOON_DELAY_TICKS = 128
    private const val COCOON_WINDOW_TICKS = 40
    private val sphinxAnswer = Regex("""^(?:Right|Wrong) answer!(?: The)? Sphinx is in(?:trigu|furiat)ed by your (?:sup|inf)erior intellect[.!]$""")

    private val scope = DianaFeatures.scope.child("mobKillTime")

    val sendToParty = BoolSetting(
        name = "Send in party chat",
        description = "Sends rare mob kill times in party chat",
        scope = scope,
        key = "sendToParty"
    )

    val showPbs = BoolSetting(
        name = "Show PBs",
        description = "Shows your personal best",
        scope = scope,
        key = "showPbs",
        default = true
    )

    private val trackedMobToggles: Map<String, BoolSetting> = DianaMobs.rareMobs.associateWith { mob ->
        BoolSetting(
            name = mob,
            scope = scope.child("trackedMobs"),
            key = mob,
            default = true
        )
    }

    val trackedMobs = SubSetting(
        name = "Tracked mobs:",
        description = "Choose which rare mobs to time",
        dropdown = trackedMobToggles.values.toList()
    )

    override val setting = MainSetting(
        name = "Rare Mob Kill Time",
        description = "Displays time to kill rare mobs in chat",
        scope = scope,
        dropdown = listOf(
            trackedMobs,
            showPbs,
            sendToParty
        )
    )

    private class Spawn(val name: String, val startMs: Long)
    private val spawns = HashMap<Int, Spawn>()

    private class Claim(val opensAt: Long, val expiresAt: Long)
    private val claims = HashMap<String, MutableList<Claim>>()
    private var sphinxStart: Long? = null
    private var ticks = 0L

    override fun onStart() {
        reset()
        track(onEvent<DianaMobSpawnEvent> { event -> if (active) onDianaSpawn(event) })
        track(onEvent<MobSpawnEvent> { event -> if (active) onMobSpawn(event) })
        track(onEvent<MobDeathEvent> { event -> if (active) onMobDeath(event) })
        track(onEvent<MobCocoonEvent> { event -> if (active) DianaMobs.parseDianaMob(event.name)?.let { cocooned(it) } })
        track(onHypixelPacket<ClientboundLocationPacket> { if (active) reset() })
        track(ServerTickEvent.register { if (active) tick() })
        track(onEvent<ChatMessageEvent> { event ->
            if (active && sphinxAnswer.containsMatchIn(event.message)) answer()
        })
    }

    override fun onStop() {
        reset()
    }

    private fun onDianaSpawn(event: DianaMobSpawnEvent) {
        if (event.mob == "Sphinx") {
            sphinxStart = System.currentTimeMillis()
        } else {
            addClaim(event.mob)
        }
    }

    @Synchronized
    private fun addClaim(mob: String, delay: Int = 0, window: Int = TICK_WINDOW) {
        claims.getOrPut(mob) { ArrayList() } += Claim(ticks + delay, ticks + delay + window)
    }


    @Synchronized
    private fun claim(mob: String): Boolean {
        val list = claims[mob] ?: return false
        val hit = list.firstOrNull { ticks in it.opensAt..it.expiresAt } ?: return false
        list.remove(hit)
        return true
    }

    @Synchronized
    private fun tick() {
        ticks++
        claims.values.forEach { list -> list.removeIf { ticks > it.expiresAt } }
        claims.values.removeIf { it.isEmpty() }
    }

    private fun onMobSpawn(event: MobSpawnEvent) {
        val now = System.currentTimeMillis()
        prune(now)
        if (!active) return

        val name = DianaMobs.parseDianaMob(event.name) ?: return
        if (trackedMobToggles[name]?.value != true) return

        val health = event.health
        val maxHealth = event.maxHealth
        if (health == null || maxHealth == null || health < maxHealth) return

        if (!claim(name)) return

        val startMs = if (name == "Sphinx") {
            val start = sphinxStart ?: now
            sphinxStart = null
            start
        } else {
            now
        }

        spawns[event.id] = Spawn(name, startMs)
    }

    private fun onMobDeath(event: MobDeathEvent) {
        val now = System.currentTimeMillis()
        prune(now)
        val spawn = spawns.remove(event.id) ?: return

        val killTime = now - spawn.startMs
        val formattedKillTime = NumberFormatUtils.formatMs(killTime)
        val runicPrefix = if (event.tag.runic) "§5Runic " else ""

        val pbs = DianaPbs.pbData
        val killTimes = if (event.tag.runic) pbs.runicKillTimes else pbs.killTimes
        val currentPb = killTimes[spawn.name] ?: -1L
        val isNewPb = currentPb == -1L || killTime < currentPb
        if (isNewPb) {
            val updated = killTimes + (spawn.name to killTime)
            DianaPbs.savePbs(if (event.tag.runic) pbs.copy(runicKillTimes = updated) else pbs.copy(killTimes = updated))
        }

        val baseMessage = "$runicPrefix§2${spawn.name} §7killed in §e${formattedKillTime}s"
        val pbSuffix = when {
            !showPbs.value -> ""
            isNewPb -> " §7(§d§lPB!§7)"
            else -> " §7(${NumberFormatUtils.formatMs(currentPb)}s)"
        }
        ChatUtils.sendMessage("$baseMessage$pbSuffix")
        if (sendToParty.value) sendPartyChat("$baseMessage§7.")
    }

    private fun cocooned(mob: String) {
        if (mob == "Sphinx") return
        addClaim(mob, COCOON_DELAY_TICKS, COCOON_WINDOW_TICKS)
    }

    private fun answer() {
        if (sphinxStart != null) addClaim("Sphinx")
    }

    private fun prune(now: Long) {
        spawns.values.removeIf { now - it.startMs > MAX_TRACK_MS }
        val sphinxSpawnMs = sphinxStart ?: return
        if (now - sphinxSpawnMs > MAX_TRACK_MS) sphinxStart = null
    }

    @Synchronized
    fun reset() {
        ticks = 0
        spawns.clear()
        claims.clear()
        sphinxStart = null
    }
}