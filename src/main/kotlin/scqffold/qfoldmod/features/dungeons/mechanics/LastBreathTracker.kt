package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.minecraft.client.Minecraft
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.world.entity.EntityTypes
import scqffold.qfoldmod.core.events.DisconnectEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.mixinhelpers.ClientPacketListenerHooks
import scqffold.qfoldmod.core.mixinhelpers.MinecraftHooks
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.MainSetting

object LastBreathTracker : Feature() {
    private val scope = DungeonsFeatures.scope.child("lastBreathTracker")

    override val setting = MainSetting(
        name = "Last Breath Timer",
        description = "Shows last breath release time in phase 2",
        scope = scope
    )

    private var expectingLastBreathArrow = false

    override fun onStart() {
        track(onEvent<DisconnectEvent> { reset() })
        track(MinecraftHooks.bowRelease.add(::onBowRelease))
        track(ClientPacketListenerHooks.addEntity.add(::handleIncomingEntity))
    }

    override fun onStop() {
        reset()
    }

    private fun onBowRelease() {
        if (!active) return
        if (DungeonUtils.phase != 2) return
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val id = player.mainHandItem.skyblockId
        if (id == "LAST_BREATH" || id == "STARRED_LAST_BREATH") {
            expectingLastBreathArrow = true
        }
    }

    private fun handleIncomingEntity(packet: ClientboundAddEntityPacket) {
        if (!active || !expectingLastBreathArrow) return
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