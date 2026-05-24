package scqffold.qfoldmod.features.dungeons.data

import kotlin.math.max

object DungeonsXP {

    const val MAX_CATA_XP = 569809640L
    private const val POST_50_XP_PER_LEVEL = 200000000L

    private val CATA_CUMULATIVE_XP = longArrayOf(
        0L,
        50L, 125L, 235L, 395L, 625L, 955L, 1425L, 2095L, 3045L, 4385L,
        6275L, 8940L, 12700L, 17960L, 25340L, 35640L, 50040L, 70040L, 97640L, 135640L,
        188140L, 259640L, 356640L, 488640L, 668640L, 911640L, 1239640L, 1684640L, 2284640L, 3084640L,
        4149640L, 5559640L, 7459640L, 9959640L, 13259640L, 17559640L, 23159640L, 30359640L, 39559640L, 51559640L,
        66559640L, 85559640L, 109559640L, 139559640L, 177559640L, 225559640L, 285559640L, 360559640L, 453559640L,
        MAX_CATA_XP
    )

    fun getCumulativeXpForLevel(level: Int, progressXp: Long = 0L): Long {
        if (level <= 50) {
            val boundedLevel = level.coerceIn(0, 50)
            val baseLevelXp = CATA_CUMULATIVE_XP[boundedLevel]
            return baseLevelXp + progressXp
        }
        val extraLevels = level - 50
        val baseOverflowXp = MAX_CATA_XP + (extraLevels * POST_50_XP_PER_LEVEL)
        return baseOverflowXp + progressXp
    }

    fun getXpRequiredForNextLevel(currentLevel: Int, progressXp: Long = 0L): Long {
        val totalLevelRequirement = if (currentLevel >= 50) {
            POST_50_XP_PER_LEVEL
        } else {
            val boundedLevel = currentLevel.coerceIn(0, 49)
            CATA_CUMULATIVE_XP[boundedLevel + 1] - CATA_CUMULATIVE_XP[boundedLevel]
        }

        return max(0L, totalLevelRequirement - progressXp)
    }

    fun getXpLeftToMax(currentLevel: Int, progressXp: Long = 0L): Long {
        val total = getCumulativeXpForLevel(currentLevel, progressXp)
        if (total >= MAX_CATA_XP) return 0L
        return MAX_CATA_XP - total
    }
}