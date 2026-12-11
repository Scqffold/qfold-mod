package scqffold.qfoldmod.features.diana.data

import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.QFoldMod.mc
import scqffold.qfoldmod.core.events.ClientTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockData
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockUuid
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState

object CrownTracker : Util() {

    private const val CROWN_CAP = 1_000_000_000L

    private var trackedUuid: String? = null
    private var lastTrackedCoins: Long = -1L

    private var lastHelmet: ItemStack = ItemStack.EMPTY

    override fun onStart() {
        reset()
        track(onEvent<ClientTickEvent> {
            if (!active) return@onEvent
            val player = mc.player ?: return@onEvent
            val currentHelmet = player.getItemBySlot(EquipmentSlot.HEAD)
            if (currentHelmet != lastHelmet) {
                lastHelmet = currentHelmet
                onHelmetChanged(currentHelmet)
            }
        })
    }

    override fun onStop() {
        lastHelmet = ItemStack.EMPTY
    }

    fun reset() {
        trackedUuid = null
        lastTrackedCoins = -1L
    }

    fun onHelmetChanged(newHelmet: ItemStack) {
        if (!DianaTrackerState.isRunning) {
            if (lastTrackedCoins != -1L || trackedUuid != null) {
                stopTracking()
            }
            return
        }

        if (newHelmet.skyblockId != "CROWN_OF_AVARICE") return
        val uuid = newHelmet.skyblockUuid ?: return
        val coins = newHelmet.skyblockData<Long>("collected_coins") ?: 0L

        if (coins >= CROWN_CAP) return

        if (trackedUuid == null || trackedUuid != uuid) {
            DianaFeatures.logger.info("New crown detected. UUID: $uuid")
            trackedUuid = uuid
            lastTrackedCoins = coins
            return
        } else if (lastTrackedCoins != -1L) {
            ProfitData.updateCrownCoins(coins - lastTrackedCoins)
            lastTrackedCoins = coins
        }
    }

    fun stopTracking() {
        reset()
    }
}