package scqffold.qfoldmod.trackers.profit

import scqffold.qfoldmod.config.ConfigManager

object ProfitData {

    private val counts = mutableMapOf<String, Long>()
    private val prices = mutableMapOf<String, Double>()

    var totalProfit: Double = 0.0
        private set

    fun load() {
        counts.clear()
        prices.clear()
        counts.putAll(ConfigManager.loadProfitCounts())
        prices.putAll(ConfigManager.loadPrices())
        recalculateTotal()
    }

    fun getCount(skyblockId: String): Long = counts[skyblockId] ?: 0L
    fun getPrice(skyblockId: String): Double = prices[skyblockId] ?: 0.0
    fun getCrownCoins(): Long = counts["CROWN_COINS"] ?: 0L
    fun getLineValue(skyblockId: String): Double = getCount(skyblockId) * getPrice(skyblockId)

    fun updateCount(skyblockId: String, count: Long) {
        counts[skyblockId] = count
        recalculateTotal()
        ConfigManager.saveProfitCounts(counts)
    }

    fun updatePrices(newPrices: Map<String, Double>) {
        prices.putAll(newPrices)
        ConfigManager.savePrices(prices)
        recalculateTotal()
    }

    fun updateCrownCoins(coins: Long) {
        val current = counts["CROWN_COINS"] ?: 0L
        counts["CROWN_COINS"] = current + coins
        recalculateTotal()
        ConfigManager.saveProfitCounts(counts)
    }

    private fun recalculateTotal() {
        totalProfit = counts.keys.sumOf { getLineValue(it) }
    }

    fun getBurrows(): Long = counts["BURROWS"] ?: 0L
}