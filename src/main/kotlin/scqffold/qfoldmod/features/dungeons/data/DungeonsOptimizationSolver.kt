package scqffold.qfoldmod.features.dungeons.data

import kotlin.math.max

object DungeonsOptimizationSolver {

    fun calculateOptimalPlan(xpLeftToMax: Map<DungeonsClass, Long>): Map<DungeonsClass, Long> {
        val finalPlan = DungeonsClass.entries.associateWith { 0L }.toMutableMap()

        val activePool = xpLeftToMax.filter { it.value > 0 }
            .map { (clazz, xp) -> Pair(clazz, xp.toDouble()) }
            .sortedBy { it.second }
            .toMutableList()

        while (activePool.isNotEmpty()) {
            val n = activePool.size
            val sPool = activePool.sumOf { it.second }

            val (_, smallestXp) = activePool.first()

            val smallestClassActive = when (n) {
                5 -> (8.0 * smallestXp - sPool) / 6.0
                4 -> (7.0 * smallestXp - sPool) / 5.25
                3 -> (6.0 * smallestXp - sPool) / 4.5
                2 -> (5.0 * smallestXp - sPool) / 3.75
                else -> smallestXp
            }

            if (smallestClassActive <= 0.0) {
                val (passiveClass, _) = activePool.removeAt(0)
                finalPlan[passiveClass] = 0L
            } else {
                for ((clazz, xp) in activePool) {
                    val activeGrind = when (n) {
                        5 -> (8.0 * xp - sPool) / 6.0
                        4 -> (7.0 * xp - sPool) / 5.25
                        3 -> (6.0 * xp - sPool) / 4.5
                        2 -> (5.0 * xp - sPool) / 3.75
                        else -> xp
                    }
                    finalPlan[clazz] = max(0L, activeGrind.toLong())
                }
                break
            }
        }
        return finalPlan
    }
}