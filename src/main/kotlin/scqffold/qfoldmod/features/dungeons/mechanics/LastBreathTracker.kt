package scqffold.qfoldmod.features.dungeons.mechanics

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.client.Minecraft
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.world.entity.EntityType
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.NumberFormatUtils

object LastBreathTracker {

    @JvmStatic
    var currentServerWorldTick: Long = 0L
        private set

    private var expectingLastBreathArrow = false

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { mc ->
            if (mc.level != null && !mc.isPaused) {
                currentServerWorldTick++
            }
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun updateServerTime(gameTime: Long) {
        currentServerWorldTick = gameTime
    }

    fun onBowRelease() {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.lastBreathTracker) return
        if (DungeonUtils.phase2StartTick == -1L) return
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val id = player.mainHandItem.skyblockId
        if (id == "LAST_BREATH" || id == "STARRED_LAST_BREATH") {
            expectingLastBreathArrow = true
        }
    }

    fun handleIncomingEntity(packet: ClientboundAddEntityPacket) {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.lastBreathTracker) return
        if (!expectingLastBreathArrow || DungeonUtils.phase2StartTick == -1L) {
            expectingLastBreathArrow = false
            return
        }
        if (packet.type == EntityType.ARROW) {
            val mc = Minecraft.getInstance()
            val localPlayer = mc.player ?: return
            if (packet.data == localPlayer.id) {
                val absoluteTick = currentServerWorldTick
                val relativePhase2Tick = absoluteTick - DungeonUtils.phase2StartTick
                val formattedTime = NumberFormatUtils.formatTicks(relativePhase2Tick)
                ChatUtils.sendMessage("§aLast Breath released at §e${formattedTime}s§a.")
                expectingLastBreathArrow = false
            }
        }
    }

    private fun reset() {
        expectingLastBreathArrow = false
    }
}