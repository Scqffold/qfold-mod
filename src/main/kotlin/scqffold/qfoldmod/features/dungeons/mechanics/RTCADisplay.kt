package scqffold.qfoldmod.features.dungeons.mechanics

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.core.utils.MenuScraperUtils
import scqffold.qfoldmod.core.utils.HudTextRendererUtils
import scqffold.qfoldmod.features.dungeons.data.DungeonsClass
import scqffold.qfoldmod.features.dungeons.data.DungeonsClassData
import scqffold.qfoldmod.features.dungeons.data.DungeonsXP
import scqffold.qfoldmod.features.dungeons.data.DungeonsOptimizationSolver
import scqffold.qfoldmod.hud.HudAnchor
import scqffold.qfoldmod.hud.HudRegistry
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

    private const val LINE_COUNT = 9
    private const val LINE_HEIGHT = 11
    private const val DIVIDER_RUNS = "§8-----------------"
    private const val DIVIDER_XP = "§8---------------------"

    private val cfg get() = DungeonsConfig.currentConfig.rtcaDisplay
    private val scale get() = cfg.scale
    private val baseWidth get() = (if (DungeonsConfig.currentConfig.rtcaDisplayAsRuns)
        HudTextRendererUtils.textRenderer.width(DIVIDER_RUNS)
    else
        HudTextRendererUtils.textRenderer.width(DIVIDER_XP))

    private fun screenX() = cfg.x
    private fun screenY() = cfg.y

    fun init() {
        HudRegistry.register(HudRegistry.HudEntry(
            id = "rtca_display",
            name = "RTCA Display",
            anchor = HudAnchor.TOP_LEFT,
            isEnabled = { ConfigManager.mainConfig.runtimeToggles.dungeons.rtcaDisplay },
            getX = { screenX() },
            getY = { screenY() },
            getScale = { scale },
            setPosition = { x, y, s ->
                DungeonsConfig.saveGuiPosition(x, y, s)
            },
            getWidth = { (baseWidth * scale).toInt() },
            getHeight = { (LINE_COUNT * LINE_HEIGHT * scale).toInt() }
        ))
    }

    fun register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", "rtca_display")) { graphics, _ ->
            if (!ConfigManager.mainConfig.runtimeToggles.dungeons.rtcaDisplay) return@addLast
            if (HudRegistry.isEditing) {
                drawPlaceholder(graphics)
                return@addLast
            }
            if (!shouldRender || displayLines.isEmpty()) return@addLast
            draw(graphics)
        }

        MenuScraperUtils.registerMenuHook("Dungeoneering", TARGET_SLOTS) { rawSnapshots ->
            val xpLeftMap = mutableMapOf<DungeonsClass, Long>()
            for (snapshot in rawSnapshots) {
                val cleanName = snapshot.displayName.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()
                val baseClassName = cleanName.split(" ")[0]
                val verifiedClass = DungeonsClass.fromRawName(baseClassName) ?: continue
                val extractedData = DungeonsClassData.fromLore(verifiedClass, snapshot.displayName, snapshot.loreLines)
                val currentLevel = extractedData.currentLevel
                val remainingXp = if (currentLevel >= 50) 0L else DungeonsXP.getXpLeftToMax(currentLevel, extractedData.currentXp)
                xpLeftMap[verifiedClass] = remainingXp
            }
            if (xpLeftMap.size == 5) {
                val optimalPlan = DungeonsOptimizationSolver.calculateOptimalPlan(xpLeftMap)
                updateDisplayLinesCache(optimalPlan)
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

    private fun draw(graphics: GuiGraphicsExtractor) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(screenX().toFloat(), screenY().toFloat())
        pose.scale(scale, scale)
        var y = 0
        for (line in displayLines) {
            HudTextRendererUtils.drawText(graphics, line, 0, y)
            y += LINE_HEIGHT
        }
        pose.popMatrix()
    }

    private fun drawPlaceholder(graphics: GuiGraphicsExtractor) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(screenX().toFloat(), screenY().toFloat())
        pose.scale(scale, scale)

        val displayAsRuns = DungeonsConfig.currentConfig.rtcaDisplayAsRuns
        val divider = if (displayAsRuns) DIVIDER_RUNS else DIVIDER_XP
        val placeholderLines = if (displayAsRuns) {
            listOf(
                "§c§lClass Average:",
                divider,
                " §5Healer§8: §b120 Runs",
                " §9Mage§8: §b0 Runs",
                " §6Berserk§8: §b210 Runs",
                " §cArcher§8: §b0 Runs",
                " §aTank§8: §b95 Runs",
                divider,
                "§f§lTotal§r§8: §b425 Runs"
            )
        } else {
            listOf(
                "§c§lClass Average:",
                divider,
                " §5Healer§8: §b123,456,789 XP",
                " §9Mage§8: §b0 XP",
                " §6Berserk§8: §b456,789,012 XP",
                " §cArcher§8: §b0 XP",
                " §aTank§8: §b987,654,321 XP",
                divider,
                "§f§lTotal§b§r§8: §b1,567,900,122 XP"
            )
        }

        var y = 0
        for (line in placeholderLines) {
            HudTextRendererUtils.drawText(graphics, line, 0, y)
            y += LINE_HEIGHT
        }
        pose.popMatrix()
    }

    private fun updateDisplayLinesCache(optimalGrindPlan: Map<DungeonsClass, Long>) {
        val newLines = mutableListOf<String>()
        var totalActiveGrind = 0L
        val displayAsRuns = DungeonsConfig.currentConfig.rtcaDisplayAsRuns
        val divider = if (displayAsRuns) DIVIDER_RUNS else DIVIDER_XP
        val xpPerRun = DungeonsConfig.currentConfig.classXpPerRun.toDouble().coerceAtLeast(1.0)

        newLines.add("§c§lClass Average:")
        newLines.add(divider)
        for (clazz in DungeonsClass.entries.sortedBy { it.ordinal }) {
            val neededActiveXp = optimalGrindPlan[clazz] ?: 0L
            totalActiveGrind += neededActiveXp

            val valueStr = if (displayAsRuns) {
                "${formatter.format(ceil(neededActiveXp.toDouble() / xpPerRun).toLong())} Runs"
            } else {
                "${formatter.format(neededActiveXp)} XP"
            }

            newLines.add(" §${clazz.color}${clazz.displayName}§8: §b$valueStr")
        }
        newLines.add(divider)
        if (displayAsRuns) {
            val totalRuns = ceil(totalActiveGrind.toDouble() / xpPerRun).toLong()
            newLines.add("§f§lTotal§r§8: §b${formatter.format(totalRuns)} Runs")
        } else {
            newLines.add("§f§lTotal§r§8: §b${formatter.format(totalActiveGrind)} XP")
        }
        displayLines = newLines
    }
}