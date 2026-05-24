package scqffold.qfoldmod.trackers.mob

import scqffold.qfoldmod.hud.TrackerState

object MobData {
    private val mobCounts = mutableMapOf<String, Long>()
    private var totalMobs: Long = 0L

    fun load() {
        mobCounts.clear()
        mobCounts.putAll(TrackerState.getSession().mobs)
        recalculateTotal()
    }

    fun getCount(mobName: String): Long = mobCounts[mobName] ?: 0L

    fun getTotalMobs(): Long = totalMobs

    fun incrementMob(mobName: String) {
        val current = mobCounts[mobName] ?: 0L
        mobCounts[mobName] = current + 1L
        totalMobs++
        val session = TrackerState.getSession()
        TrackerState.updateSession(session.copy(mobs = mobCounts.toMap()))
        TrackerState.save()
    }

    fun reset() {
        mobCounts.clear()
        totalMobs = 0L
        val session = TrackerState.getSession()
        TrackerState.updateSession(session.copy(mobs = emptyMap()))
        TrackerState.save()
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