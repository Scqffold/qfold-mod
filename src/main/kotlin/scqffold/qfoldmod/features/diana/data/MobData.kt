package scqffold.qfoldmod.features.diana.data

import scqffold.qfoldmod.features.diana.hud.DianaTrackerState

object MobData {
    private val mobCounts = mutableMapOf<String, Long>()
    private var totalMobs: Long = 0L

    fun load() {
        mobCounts.clear()
        mobCounts.putAll(DianaTrackerState.getSession().mobs)
        recalculateTotal()
    }

    fun getCount(mobName: String): Long = mobCounts[mobName] ?: 0L

    fun getTotalMobs(): Long = totalMobs

    fun incrementMob(mobName: String) {
        if (DianaTrackerState.isStopped) return
        val current = mobCounts[mobName] ?: 0L
        mobCounts[mobName] = current + 1L
        totalMobs++
        val session = DianaTrackerState.getSession()
        DianaTrackerState.updateSession(session.copy(mobs = mobCounts.toMap()))
        DianaTrackerState.save()
    }

    fun reset() {
        mobCounts.clear()
        totalMobs = 0L
        val session = DianaTrackerState.getSession()
        DianaTrackerState.updateSession(session.copy(mobs = emptyMap()))
        DianaTrackerState.save()
    }

    fun getDropChance(itemCount: Long, mobCount: Long): String {
        if (mobCount == 0L) return "N/A"
        return "%.2f%%".format(itemCount.toDouble() / mobCount.toDouble() * 100.0)
    }

    fun getMobChance(mobName: String): String {
        val total = getTotalMobs()
        if (total == 0L) return "N/A"
        return "%.2f%%".format(getCount(mobName).toDouble() / total.toDouble() * 100.0)
    }

    private fun recalculateTotal() {
        totalMobs = mobCounts.values.sum()
    }
}