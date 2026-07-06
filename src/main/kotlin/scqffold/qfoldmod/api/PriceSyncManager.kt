package scqffold.qfoldmod.api

import scqffold.qfoldmod.features.diana.data.DianaDrops
import scqffold.qfoldmod.features.diana.data.ProfitData
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

object PriceSyncManager {
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

    fun startSyncLoop() {
        ProfitData.updateNpcPrices(DianaDrops.npcPrices)
        scheduler.scheduleAtFixedRate({
            syncApi()
        }, 0, 5, TimeUnit.MINUTES)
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