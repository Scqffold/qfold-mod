package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.diana.DianaFeatures
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils.sendPartyChat
import scqffold.qfoldmod.core.utils.NumberFormatUtils
import scqffold.qfoldmod.features.diana.data.DianaBurrowEvent
import scqffold.qfoldmod.features.diana.data.DianaMobSpawnEvent
import scqffold.qfoldmod.features.diana.data.DianaMobs

object MobKillTime {
    var startTime: Long = -1L
    var currentMob: String? = null

    fun init() {
        reset()
        onEvent<DianaBurrowEvent> { endKill() }
        onEvent<DianaMobSpawnEvent> { event -> startKill(event.mob) }
    }

    fun startKill(mob: String) {
        if (!ConfigManager.mainConfig.runtimeToggles.diana.mobKillTime) return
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
            if (DianaFeatures.currentConfig.mobKillToParty) {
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