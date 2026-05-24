package scqffold.qfoldmod.api

import scqffold.qfoldmod.features.diana.data.ProfitData
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

object PriceSyncManager {
    private val scheduler = Executors.newSingleThreadScheduledExecutor()

    fun startSyncLoop() {
        ProfitData.updateNpcPrices(NpcPrices.prices)
        scheduler.scheduleAtFixedRate({
            syncApi()
        }, 0, 5, TimeUnit.MINUTES)
    }

    private fun syncApi() {
        HypixelApi.fetchLowestBins(ItemCategories.auctionItems) { cleanPrices ->
            ProfitData.updateAuctionPrices(cleanPrices)
        }
        HypixelApi.fetchBazaarPrices(ItemCategories.bazaarItems) { cleanPrices ->
            ProfitData.updateBazaarPrices(cleanPrices)
        }
    }
}