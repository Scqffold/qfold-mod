package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.*

object ExplosiveShot : Feature() {
    private val scope = DungeonsFeatures.scope.child("exploShot")

    private val onlyInBoss = BoolSetting(
        name = "Only in boss",
        scope = scope,
        key = "onlyInBoss"
    )

    private val sendToParty = BoolSetting(
        name = "Send to to party chat",
        scope = scope,
        key = "sendToParty"
    )

    override val setting = MainSetting(
        name = "Explosive Shot",
        description = "Calculates explosive shot damage per mob",
        scope = scope,
        dropdown = listOf(onlyInBoss, sendToParty)
    )

    private val formatter = DecimalFormat("#,###.#", DecimalFormatSymbols(Locale.US))

    private val ExplosiveShotRegex = Regex("^Your Explosive Shot hit (\\d+) (?:enemies|enemy) for ([0-9,.]+) damage\\.$")

    override fun onStart() {
        track(onEvent<ChatMessageEvent> { event ->
            if (!active) return@onEvent
            val match = ExplosiveShotRegex.find(event.message.trim()) ?: return@onEvent
            val (enemyCountText, totalDamageText) = match.destructured
            val enemyCount = enemyCountText.toIntOrNull() ?: 1
            val totalDamage = totalDamageText.replace(",", "").toDoubleOrNull() ?: 0.0
            handleExplosiveShot(enemyCount, totalDamage)
        })
    }

    fun handleExplosiveShot(enemyCount: Int, totalDamage: Double) {
        if (!active) return
        if (onlyInBoss.value && DungeonUtils.phase == 0) return
        if (enemyCount <= 0) return
        val perEnemy = formatter.format(totalDamage / enemyCount)
        val exploMessage = "§aExplosive Shot did §e$perEnemy §adamage per enemy."
        if (sendToParty.value) {
            HypixelPartyUtils.sendPartyChat(exploMessage)
        } else {
            ChatUtils.sendMessage(exploMessage)
        }
    }
}