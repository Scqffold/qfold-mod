package scqffold.qfoldmod.api

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import scqffold.qfoldmod.features.diana.data.DianaDrops
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.core.lifecycle.Util
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit

object PriceSyncManager : Util() {
    private val scheduler = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "qfold-price-sync").apply { isDaemon = true }
    }

    private var syncTask: ScheduledFuture<*>? = null

    init {
        ClientLifecycleEvents.CLIENT_STOPPING.register { scheduler.shutdownNow() }
    }

    override fun onStart() {
        ProfitData.updateNpcPrices(DianaDrops.npcPrices)
        syncTask = scheduler.scheduleAtFixedRate({
            try {
                syncApi()
            } catch (_: Throwable) {
            }
        }, 0, 5, TimeUnit.MINUTES)
    }

    override fun onStop() {
        syncTask?.cancel(false)
        syncTask = null
    }

    private fun syncApi() {
        HypixelApi.fetchLowestBins(DianaDrops.auctionItems) { cleanPrices ->
            ProfitData.updateAuctionPrices(cleanPrices)
        }
        HypixelApi.fetchBazaarPrices(DianaDrops.bazaarItems) { cleanPrices ->
            ProfitData.updateBazaarPrices(cleanPrices)
        }
    }
}