package scqffold.qfoldmod.core.utils

import scqffold.qfoldmod.QFoldMod

object LocationUtils {

    val isInSkyblock: Boolean
        get() {
            val mc = QFoldMod.mc
            val scoreboard = mc.level?.scoreboard
            return scoreboard?.getObjective("SBScoreboard") != null
        }

    val currentArea: String
        get() {
            if (!isInSkyblock) return ""

            val mc = QFoldMod.mc
            val areaEntry = mc.connection?.onlinePlayers?.find {
                val name = it.tabListDisplayName?.string ?: ""
                name.startsWith("Area: ") || name.startsWith("Dungeon: ")
            }?.tabListDisplayName?.string ?: return ""

            return areaEntry.removePrefix("Area: ").removePrefix("Dungeon: ")
        }

    fun inArea(area: String): Boolean = isInSkyblock && currentArea == area
}