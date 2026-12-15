package scqffold.qfoldmod.features.dungeons.data

import scqffold.qfoldmod.QFoldMod.mc
import scqffold.qfoldmod.config.dungeons.DungeonsClassXp
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.core.utils.minecraft.MenuScraperUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils

object ClassXpTracker : Util() {
    private val CLASS_SLOTS = listOf(29, 30, 31, 32, 33)

    private var inSummary = false

    val totalXp: Map<DungeonsClass, Double>?
        get() = DungeonsClassXp.data.totalXp.takeIf { it.size == DungeonsClass.entries.size }

    override fun onStart() {
        track(MenuScraperUtils.registerMenuHook("Dungeoneering", CLASS_SLOTS) { snapshots ->
            if (!active) return@registerMenuHook
            val totals = mutableMapOf<DungeonsClass, Double>()
            for ((_, displayName, loreLines) in snapshots) {
                val name = TextFormatUtils.strip(displayName).trim().split(" ")[0]
                val clazz = DungeonsClass.fromRawName(name) ?: continue
                val classData = DungeonsClassData.fromLore(clazz, displayName, loreLines)
                totals[clazz] = DungeonsXP.getCumulativeXpForLevel(classData.currentLevel, classData.currentXp).toDouble()
            }
            if (totals.size == DungeonsClass.entries.size && totals != DungeonsClassXp.data.totalXp) {
                DungeonsClassXp.save(DungeonsClassXp.ClassXpData(totals))
            }
        })

        track(onEvent<ChatMessageEvent> { event ->
            if (!active || LocationUtils.mode != "dungeon") return@onEvent
            val line = TextFormatUtils.strip(event.message).trim()
            when {
                DungeonUtils.runSummaryTitleRegex.matches(line) -> inSummary = true
                !inSummary -> Unit
                DungeonUtils.runSeparatorRegex.matches(line) -> inSummary = false
                else -> DungeonUtils.runClassExperienceRegex.matchEntire(line)?.let { match ->
                    val xp = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return@let
                    val clazz = DungeonsClass.fromRawName(match.groupValues[2]) ?: return@let
                    mc.execute { if (active) addXp(clazz, xp) }
                }
            }
        })
    }

    override fun onStop() {
        inSummary = false
    }

    private fun addXp(clazz: DungeonsClass, xp: Double) {
        val totals = totalXp ?: return
        DungeonsClassXp.save(DungeonsClassXp.ClassXpData(totals + (clazz to totals.getValue(clazz) + xp)))
    }
}
