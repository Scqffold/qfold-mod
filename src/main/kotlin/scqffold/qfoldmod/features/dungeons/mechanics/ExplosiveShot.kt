package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object ExplosiveShot {
    private val formatter = DecimalFormat("#,###.#", DecimalFormatSymbols(Locale.US))

    fun handleExplosiveShot(enemyCount: Int, totalDamage: Double) {
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.announceExploShot) return
        if (DungeonsConfig.currentConfig.exploShotInBoss && DungeonUtils.phase == 0) return
        if (enemyCount <= 0) return
        val perEnemy = formatter.format(totalDamage / enemyCount)
        HypixelPartyUtils.sendPartyChat("Explosive Shot did $perEnemy damage per enemy.")
    }
}