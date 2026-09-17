package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.MainFeature
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

object ExplosiveShot {
    private val scope = DungeonsFeatures.scope.child("exploShot")

    private val onlyInBossFeature = BoolSubfeature(
        name = "Only in boss",
        description = "",
        scope = scope,
        key = "onlyInBoss"
    )

    private val onlyInBoss: Boolean get() = onlyInBossFeature.value

    val feature = MainFeature(
        name = "Announce Explosive Shot",
        description = "Announces damage dealt per enemy in party chat",
        scope = scope,
        dropdown = listOf(onlyInBossFeature)
    )

    private val formatter = DecimalFormat("#,###.#", DecimalFormatSymbols(Locale.US))

    private val ExplosiveShotRegex = Regex("^Your Explosive Shot hit (\\d+) (?:enemies|enemy) for ([0-9,.]+) damage\\.$")

    fun init() {
        onEvent<ChatMessageEvent> { event ->
            val match = ExplosiveShotRegex.find(event.message.trim()) ?: return@onEvent
            val (enemyCountText, totalDamageText) = match.destructured
            val enemyCount = enemyCountText.toIntOrNull() ?: 1
            val totalDamage = totalDamageText.replace(",", "").toDoubleOrNull() ?: 0.0
            handleExplosiveShot(enemyCount, totalDamage)
        }
    }

    fun handleExplosiveShot(enemyCount: Int, totalDamage: Double) {
        if (!feature.value) return
        if (onlyInBoss && DungeonUtils.phase == 0) return
        if (enemyCount <= 0) return
        val perEnemy = formatter.format(totalDamage / enemyCount)
        HypixelPartyUtils.sendPartyChat("Explosive Shot did $perEnemy damage per enemy.")
    }
}