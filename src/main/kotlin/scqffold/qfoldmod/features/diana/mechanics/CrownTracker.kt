package scqffold.qfoldmod.features.diana.mechanics

import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.core.utils.ChatUtils.sendMessage
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockData
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockUuid
import scqffold.qfoldmod.features.diana.data.ProfitData

object CrownTracker {

    private const val CROWN_CAP = 1_000_000_000L

    private var trackedUuid: String? = null
    private var lastTrackedCoins: Long = -1L

    fun init() {
        reset()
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
            sendMessage("New crown detected. UUID: $uuid")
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