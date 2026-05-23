package scqffold.qfoldmod.trackers.profit

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.tracker.TrackerState

object ProfitData {
    data class CategoryTotals(val count: Long, val totalValue: Double)

    private val counts get() = TrackerState.getSession().profit.toMutableMap()
    private val prices = mutableMapOf<String, Double>()

    var totalProfit: Double = 0.0
        private set

    fun load() {
        prices.clear()
        prices.putAll(ConfigManager.loadPrices())
        recalculateTotal()
    }

    fun getCount(skyblockId: String): Long = counts[skyblockId] ?: 0L
    fun getPrice(skyblockId: String): Double = prices[skyblockId] ?: 0.0
    fun getCrownCoins(): Long = getCount("CROWN_COINS")
    fun getBurrows(): Long = TrackerState.getSession().burrows
    fun getLineValue(skyblockId: String): Double = getCount(skyblockId) * getPrice(skyblockId)

    fun updateCount(skyblockId: String, count: Long) {
        val updated = counts.apply { this[skyblockId] = count }
        TrackerState.updateSession(TrackerState.getSession().copy(profit = updated))
        TrackerState.save()
        recalculateTotal()
    }

    fun updatePrices(newPrices: Map<String, Double>) {
        prices.putAll(newPrices)
        ConfigManager.savePrices(prices)
        recalculateTotal()
    }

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
        val zeroed = ConfigManager.defaultProfitCounts.toMutableMap()
        TrackerState.updateSession(TrackerState.getSession().copy(profit = zeroed))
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