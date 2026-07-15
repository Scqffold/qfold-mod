package scqffold.qfoldmod.features.dungeons.mechanics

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

    private var expectingLastBreathArrow = false

    fun init() {
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun onBowRelease() {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.lastBreathTracker) return
        if (DungeonUtils.phase != 2) return
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val id = player.mainHandItem.skyblockId
        if (id == "LAST_BREATH" || id == "STARRED_LAST_BREATH") {
            expectingLastBreathArrow = true
        }
    }

    fun handleIncomingEntity(packet: ClientboundAddEntityPacket) {
        if (!expectingLastBreathArrow) return
        if (DungeonUtils.phase != 2) {
            expectingLastBreathArrow = false
            return
        }
        if (packet.type == EntityType.ARROW) {
            val mc = Minecraft.getInstance()
            val localPlayer = mc.player ?: return
            if (packet.data == localPlayer.id) {
                val relativePhase2Tick = DungeonUtils.getPhaseTick(2)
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