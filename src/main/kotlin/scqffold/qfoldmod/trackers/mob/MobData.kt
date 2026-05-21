package scqffold.qfoldmod.trackers.mob

import scqffold.qfoldmod.tracker.TrackerState

object MobData {

    fun getCount(mobName: String): Long = TrackerState.getSession().mobs[mobName] ?: 0L

    fun getTotalMobs(): Long = TrackerState.getSession().mobs.values.sum()

    fun incrementMob(mobName: String) {
        val session = TrackerState.getSession()
        val updated = session.mobs.toMutableMap().apply {
            this[mobName] = (this[mobName] ?: 0L) + 1L
        }
        TrackerState.updateSession(session.copy(mobs = updated))
        TrackerState.save()
    }

    fun reset() {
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
}