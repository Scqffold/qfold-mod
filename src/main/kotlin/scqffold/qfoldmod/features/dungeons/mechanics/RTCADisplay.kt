package scqffold.qfoldmod.features.dungeons.mechanics

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.MenuScraperUtils
import scqffold.qfoldmod.core.utils.HudTextRendererUtils
import scqffold.qfoldmod.features.dungeons.data.DungeonsClass
import scqffold.qfoldmod.features.dungeons.data.DungeonsClassData
import scqffold.qfoldmod.features.dungeons.data.DungeonsXP
import scqffold.qfoldmod.features.dungeons.data.DungeonsOptimizationSolver
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

object RTCADisplay {

    private val TARGET_SLOTS = listOf(29, 30, 31, 32, 33)
    private val formatter = NumberFormat.getInstance(Locale.US)

    @Volatile
    private var displayLines = listOf<String>()

    @Volatile
    private var shouldRender = false

    fun register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "rtca_display")) { graphics, _ ->
            if (!ConfigManager.mainConfig.runtimeToggles.dungeons.rtcaDisplay || !shouldRender || displayLines.isEmpty()) {
                return@addLast
            }
            val xAnchor = 5
            var yAnchor = 5
            for (line in displayLines) {
                HudTextRendererUtils.drawText(graphics, line, xAnchor, yAnchor)
                yAnchor += 11
            }
        }

        MenuScraperUtils.registerMenuHook("Dungeoneering", TARGET_SLOTS) { rawSnapshots ->
            val xpLeftMap = mutableMapOf<DungeonsClass, Long>()

            for (snapshot in rawSnapshots) {
                val cleanName = snapshot.displayName.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()
                val baseClassName = cleanName.split(" ")[0]
                val verifiedClass = DungeonsClass.fromRawName(baseClassName) ?: continue

                val extractedData = DungeonsClassData.fromLore(verifiedClass, snapshot.displayName, snapshot.loreLines)

                if (extractedData != null) {
                    val currentLevel = extractedData.currentLevel
                    val remainingXp = if (currentLevel >= 50) 0L else DungeonsXP.getXpLeftToMax(currentLevel, extractedData.currentXp)

                    xpLeftMap[verifiedClass] = remainingXp
                }
            }

            if (xpLeftMap.size == 5) {
                val optimalPlan = DungeonsOptimizationSolver.calculateOptimalPlan(xpLeftMap)
                updateDisplayLinesCache(xpLeftMap, optimalPlan)
                shouldRender = true
            }
        }

        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen.title.string == "Dungeoneering") {
                ScreenEvents.remove(screen).register {
                    shouldRender = false
                    displayLines = emptyList()
                }
            }
        }
    }

    private fun updateDisplayLinesCache(xpLeftMap: Map<DungeonsClass, Long>, optimalGrindPlan: Map<DungeonsClass, Long>) {
        val newLines = mutableListOf<String>()
        var totalActiveGrind = 0L

        val displayAsRuns = scqffold.qfoldmod.config.DungeonsConfig.currentConfig.rtcaDisplayAsRuns
        val xpPerRun = scqffold.qfoldmod.config.DungeonsConfig.currentConfig.classXpPerRun.toDouble().coerceAtLeast(1.0)

        newLines.add("§c§lClass Average:")
        newLines.add("§8§m----------------------------")
        for (clazz in DungeonsClass.entries.sortedBy { it.ordinal }) {
            val neededActiveXp = optimalGrindPlan[clazz] ?: 0L
            val leftToFifty = xpLeftMap[clazz] ?: 0L
            totalActiveGrind += neededActiveXp

            val formattedValue = if (displayAsRuns) {
                val runsNeeded = ceil(neededActiveXp.toDouble() / xpPerRun).toLong()
                "${formatter.format(runsNeeded)} Runs"
            } else {
                "${formatter.format(neededActiveXp)} XP"
            }

            val line = when {
                leftToFifty == 0L -> if (displayAsRuns) " §a${clazz.displayName}: §b0 Runs" else " §a${clazz.displayName}: §b0 XP"
                neededActiveXp == 0L -> if (displayAsRuns) " §d${clazz.displayName}: §b0 Runs" else " §d${clazz.displayName}: §b0 XP"
                else -> " §e${clazz.displayName}: §b$formattedValue"
            }
            newLines.add(line)
        }
        newLines.add("§8§m----------------------------")
        if (displayAsRuns) {
            val totalRuns = ceil(totalActiveGrind.toDouble() / xpPerRun).toLong()
            newLines.add("§fTotal Runs: §b${formatter.format(totalRuns)}")
        } else {
            newLines.add("§fTotal XP: §b${formatter.format(totalActiveGrind)}")
        }
        displayLines = newLines
    }
}