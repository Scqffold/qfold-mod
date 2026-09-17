package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils.sendPartyChat
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.data.DianaBurrowEvent
import scqffold.qfoldmod.features.diana.data.DianaMobSpawnEvent
import scqffold.qfoldmod.features.diana.data.DianaMobs
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature

object MobKillTime {
    private val scope = DianaFeatures.scope.child("mobKillTime")

    @Volatile
    var config: Config = Config()

    data class Config(
        val sendToParty: Boolean = false
    )

    val feature = MainFeature(
        name = "Rare Mob Kill Time",
        description = "Displays time to kill rare mobs in chat",
        scope = scope,
        dropdown = listOf(
            BoolSubfeature(
                name = "Send in party chat",
                description = "Sends inquisitor and king kill times in party chat",
                scope = scope,
                key = "sendToParty"
            )
        )
    )


    var startTime: Long = -1L
    var currentMob: String? = null

    fun init() {
        config = scope.load(Config(), Config::class.java)
        reset()
        onEvent<DianaBurrowEvent> { endKill() }
        onEvent<DianaMobSpawnEvent> { event -> startKill(event.mob) }
    }

    fun startKill(mob: String) {
        if (!feature.value) return
        reset()
        if (mob in DianaMobs.rareMobs) {
            currentMob = mob
            startTime = System.currentTimeMillis()
        }
    }

    fun endKill() {
        if (startTime != -1L) {
            val killTime = System.currentTimeMillis() - startTime
            val formattedKillTime = NumberFormatUtils.formatMs(killTime)
            ChatUtils.sendMessage("§2${currentMob} §7killed in §e${formattedKillTime}s§7.")
            if (config.sendToParty) {
                if (currentMob == "Minos Inquisitor" || currentMob == "King Minos") sendPartyChat("${currentMob} killed in ${formattedKillTime}s.")
            }
        }
        reset()
    }

    fun reset() {
        startTime = -1L
        currentMob = null
    }
}