package scqffold.qfoldmod.features.diana.data

import scqffold.qfoldmod.config.diana.DianaPrices
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.mechanics.ProfitTracker
import java.util.concurrent.ConcurrentHashMap

object ProfitData {
    data class CategoryTotals(val count: Long, val totalValue: Double)

    private val counts = ConcurrentHashMap<String, Long>()
    private val prices = ConcurrentHashMap<String, Double>()

    @Volatile
    var totalProfit: Double = 0.0
        private set

    @Synchronized
    fun load() {
        prices.clear()
        prices.putAll(DianaPrices.loadPrices())
        counts.clear()
        counts.putAll(DianaTrackerState.getSession().profit)
        recalculateTotal()
    }

    fun getCount(skyblockId: String): Long = counts[skyblockId] ?: 0L
    fun getPrice(skyblockId: String): Double = prices[skyblockId] ?: 0.0
    fun getCrownCoins(): Long = getCount("CROWN_COINS")
    fun getBurrows(): Long = DianaTrackerState.getSession().burrows
    fun getLineValue(skyblockId: String): Double = getCount(skyblockId) * getPrice(skyblockId)

    @Synchronized
    fun updateCount(skyblockId: String, count: Long) {
        if (DianaTrackerState.isStopped) return
        counts[skyblockId] = count
        DianaTrackerState.updateSession(DianaTrackerState.getSession().copy(profit = counts.toMap()))
        DianaTrackerState.save()
        recalculateTotal()
    }

    @Synchronized
    fun incrementItem(skyblockId: String, amount: Long = 1L) {
        val current = getCount(skyblockId)
        ProfitTracker.updateLine(skyblockId, current + amount)
    }

    @Synchronized
    fun updatePrices(newPrices: Map<String, Double>) {
        prices.putAll(newPrices)
        DianaPrices.savePrices(prices)
        recalculateTotal()
    }

    fun updateNpcPrices(npcPrices: Map<String, Double>) = updatePrices(npcPrices)
    fun updateBazaarPrices(bazaarPrices: Map<String, Double>) = updatePrices(bazaarPrices)
    fun updateAuctionPrices(auctionPrices: Map<String, Double>) = updatePrices(auctionPrices)

    @Synchronized
    fun updateCrownCoins(delta: Long) {
        val current = getCount("CROWN_COINS")
        updateCount("CROWN_COINS", current + delta)
    }

    @Synchronized
    fun incrementBurrows() {
        if (DianaTrackerState.isStopped) return
        val session = DianaTrackerState.getSession()
        DianaTrackerState.updateSession(session.copy(burrows = session.burrows + 1))
        DianaTrackerState.save()
    }

    @Synchronized
    fun reset() {
        counts.clear()
        counts.putAll(DianaDefaults.profitCounts)
        DianaTrackerState.updateSession(DianaTrackerState.getSession().copy(profit = counts.toMap()))
        DianaTrackerState.save()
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