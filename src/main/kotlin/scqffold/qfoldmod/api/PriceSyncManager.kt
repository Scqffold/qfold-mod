package scqffold.qfoldmod.api

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import scqffold.qfoldmod.features.diana.data.DianaDrops
import scqffold.qfoldmod.features.diana.data.ProfitData
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

object PriceSyncManager {
    private val scheduler = Executors.newSingleThreadScheduledExecutor { r ->
        Thread(r, "qfold-price-sync").apply { isDaemon = true }
    }

    fun startSyncLoop() {
        ProfitData.updateNpcPrices(DianaDrops.npcPrices)
        scheduler.scheduleAtFixedRate({
            try {
                syncApi()
            } catch (_: Throwable) {
            }
        }, 0, 5, TimeUnit.MINUTES)

        ClientLifecycleEvents.CLIENT_STOPPING.register { scheduler.shutdownNow() }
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