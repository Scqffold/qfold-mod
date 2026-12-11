package scqffold.qfoldmod.features.diana.data

import scqffold.qfoldmod.core.events.ClientStoppingEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.PriceApi
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

object PriceSyncManager : Util() {
    private const val SYNC_INTERVAL_MS = 5 * 60 * 1000L

    private val scheduler = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "qfold-price-sync").apply { isDaemon = true }
    }

    private var syncTask: ScheduledFuture<*>? = null

    @Volatile
    private var lastSyncMs = 0L

    init {
        onEvent<ClientStoppingEvent> { scheduler.shutdownNow() }
    }

    override fun onStart() {
        ProfitData.updateNpcPrices(DianaDrops.npcPrices)
        // Checked often so prices refresh soon after joining SkyBlock; fetched at most every SYNC_INTERVAL_MS.
        syncTask = scheduler.scheduleWithFixedDelay({
            try {
                syncIfDue()
            } catch (_: Throwable) {
            }
        }, 0, 10, TimeUnit.SECONDS)
    }

    override fun onStop() {
        syncTask?.cancel(false)
        syncTask = null
    }

    private fun syncIfDue() {
        if (!LocationUtils.isOnSkyblock) return
        val now = System.currentTimeMillis()
        if (now - lastSyncMs < SYNC_INTERVAL_MS) return
        lastSyncMs = now

        PriceApi.fetchLowestBins(DianaDrops.auctionItems) { cleanPrices ->
            ProfitData.updateAuctionPrices(cleanPrices)
        }
        PriceApi.fetchBazaarPrices(DianaDrops.bazaarItems) { cleanPrices ->
            ProfitData.updateBazaarPrices(cleanPrices)
        }
    }
}
