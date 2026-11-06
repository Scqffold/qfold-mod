package scqffold.qfoldmod.features.dungeons.mechanics

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.client.Minecraft
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.world.entity.EntityTypes
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.MainFeature

object LastBreathTracker {
    private val scope = DungeonsFeatures.scope.child("lastBreathTracker")

    val feature = MainFeature(
        name = "Last Breath Timer",
        description = "Shows last breath release time in phase 2",
        scope = scope
    )

    private var expectingLastBreathArrow = false

    fun init() {
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> reset() }
    }

    fun onBowRelease() {
        if (!feature.value) return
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
        if (packet.type == EntityTypes.ARROW) {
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