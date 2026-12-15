package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import scqffold.qfoldmod.core.events.ScreenInitEvent
import scqffold.qfoldmod.core.events.onEvent
import net.minecraft.client.gui.GuiGraphicsExtractor
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.dungeons.data.ClassXpTracker
import scqffold.qfoldmod.features.dungeons.data.DungeonsClass
import scqffold.qfoldmod.features.dungeons.data.DungeonsOptimizationSolver
import scqffold.qfoldmod.features.dungeons.data.DungeonsXP
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.NumberSetting
import scqffold.qfoldmod.hud.HudRegistry
import java.text.NumberFormat
import java.util.*
import kotlin.math.ceil

object RTCADisplay : Feature() {
    private val scope = DungeonsFeatures.scope.child("rtcaDisplay")

    @Volatile
    var config: Config = Config()
        private set

    data class Config(
        val position: ConfigManager.GuiItem = ConfigManager.GuiItem()
    )

    private const val DEFAULT_CLASS_XP_PER_RUN = "420000"

    private val persistFeature = BoolSetting(
        name = "Persist on menu close",
        description = "(WIP) Numbers may be inaccurate",
        scope = scope,
        key = "persist"
    )

    private val classXpPerRunFeature = NumberSetting(
        name = "XP per run:",
        scope = scope,
        key = "classXpPerRun",
        default = DEFAULT_CLASS_XP_PER_RUN
    )

    val classXpPerRun: Long
        get() = classXpPerRunFeature.value.toLongOrNull() ?: DEFAULT_CLASS_XP_PER_RUN.toLong()

    private val displayAsRunsFeature = BoolSetting(
        name = "Show as runs",
        description = "Display as number of runs",
        scope = scope,
        key = "displayAsRuns",
        dropdown = listOf(classXpPerRunFeature)
    )

    private val displayAsRuns: Boolean get() = displayAsRunsFeature.value

    override val setting = MainSetting(
        name = "RTCA Display",
        description = "Displays optimal XP gain for class average in the Dungeoneering skill menu",
        scope = scope,
        dropdown = listOf(persistFeature, displayAsRunsFeature)
    )

    private val formatter = NumberFormat.getInstance(Locale.US)

    private var menuOpen = false
    private var displayLines = listOf<String>()
    private var linesKey: Triple<Map<DungeonsClass, Double>, Boolean, Long>? = null

    private const val LINE_COUNT = 9
    private const val LINE_HEIGHT = 11
    private const val DIVIDER_RUNS = "§8-----------------"
    private const val DIVIDER_XP = "§8---------------------"

    private val scale get() = config.position.scale
    private val baseWidth get() = if (displayAsRuns)
        HudTextRendererUtils.textRenderer.width(DIVIDER_RUNS)
    else
        HudTextRendererUtils.textRenderer.width(DIVIDER_XP)

    private fun screenX() = config.position.x
    private fun screenY() = config.position.y

    fun saveGuiPosition(x: Int, y: Int, s: Float) {
        val current = scope.load(Config(), Config::class.java)
        val updated = current.copy(position = ConfigManager.GuiItem(x, y, s))
        scope.save(updated)
        config = updated
    }

    override fun onStart() {
        config = scope.load(Config(), Config::class.java)

        track(HudRegistry.registerElement(
            id = "rtca_display",
            name = "RTCA Display",
            feature = setting,
            getX = { screenX() },
            getY = { screenY() },
            getScale = { scale },
            setPosition = { x, y, s -> saveGuiPosition(x, y, s) },
            getWidth = { (baseWidth * scale).toInt() },
            getHeight = { (LINE_COUNT * LINE_HEIGHT * scale).toInt() },
            draw = { graphics ->
                if (HudRegistry.isEditing) {
                    drawPlaceholder(graphics)
                } else if (menuOpen || (persistFeature.value && LocationUtils.isOnSkyblock)) {
                    val totals = ClassXpTracker.totalXp
                    if (totals != null) {
                        updateLines(totals)
                        draw(graphics)
                    }
                }
            }
        ))

        track(onEvent<ScreenInitEvent> { event ->
            val screen = event.screen
            if (screen.title.string == "Dungeoneering") {
                menuOpen = true
                ScreenEvents.remove(screen).register { menuOpen = false }
            }
        })
    }

    override fun onStop() {
        menuOpen = false
        displayLines = emptyList()
        linesKey = null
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

    private fun updateLines(totals: Map<DungeonsClass, Double>) {
        val key = Triple(totals, displayAsRuns, classXpPerRun)
        if (key == linesKey) return
        linesKey = key
        val xpLeft = totals.mapValues { (_, xp) -> ceil(DungeonsXP.MAX_CATA_XP - xp).toLong().coerceAtLeast(0L) }
        val optimalGrindPlan = DungeonsOptimizationSolver.calculateOptimalPlan(xpLeft)
        val newLines = mutableListOf<String>()
        var totalActiveGrind = 0L
        val divider = if (displayAsRuns) DIVIDER_RUNS else DIVIDER_XP
        val xpPerRun = classXpPerRun.toDouble().coerceAtLeast(1.0)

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