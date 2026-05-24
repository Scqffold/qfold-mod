package scqffold.qfoldmod.trackers.profit

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.hud.TrackerState

object ProfitData {
    data class CategoryTotals(val count: Long, val totalValue: Double)

    private val counts = mutableMapOf<String, Long>()
    private val prices = mutableMapOf<String, Double>()

    var totalProfit: Double = 0.0
        private set

    fun load() {
        prices.clear()
        prices.putAll(ConfigManager.loadPrices())
        counts.clear()
        counts.putAll(TrackerState.getSession().profit)
        recalculateTotal()
    }

    fun getCount(skyblockId: String): Long = counts[skyblockId] ?: 0L
    fun getPrice(skyblockId: String): Double = prices[skyblockId] ?: 0.0
    fun getCrownCoins(): Long = getCount("CROWN_COINS")
    fun getBurrows(): Long = TrackerState.getSession().burrows
    fun getLineValue(skyblockId: String): Double = getCount(skyblockId) * getPrice(skyblockId)

    fun updateCount(skyblockId: String, count: Long) {
        counts[skyblockId] = count
        TrackerState.updateSession(TrackerState.getSession().copy(profit = counts.toMap()))
        TrackerState.save()
        recalculateTotal()
    }

    fun updatePrices(newPrices: Map<String, Double>) {
        prices.putAll(newPrices)
        ConfigManager.savePrices(prices)
        recalculateTotal()
    }

    fun updateNpcPrices(npcPrices: Map<String, Double>) = updatePrices(npcPrices)
    fun updateBazaarPrices(bazaarPrices: Map<String, Double>) = updatePrices(bazaarPrices)
    fun updateAuctionPrices(auctionPrices: Map<String, Double>) = updatePrices(auctionPrices)

    fun updateCrownCoins(delta: Long) {
        val current = getCount("CROWN_COINS")
        updateCount("CROWN_COINS", current + delta)
    }

    fun incrementBurrows() {
        val session = TrackerState.getSession()
        TrackerState.updateSession(session.copy(burrows = session.burrows + 1))
        TrackerState.save()
    }

    fun reset() {
        counts.clear()
        counts.putAll(ConfigManager.defaultProfitCounts)
        TrackerState.updateSession(TrackerState.getSession().copy(profit = counts.toMap()))
        TrackerState.save()
        recalculateTotal()
    }

    fun getTotals(category: Collection<String>): CategoryTotals {
        val count = category.sumOf { getCount(it) }
        val value = category.sumOf { getLineValue(it) }
        return CategoryTotals(count, value)
    }

    private fun recalculateTotal() {
        totalProfit = counts.keys.sumOf { getLineValue(it) }
    }
}