package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.hud.MobTrackerLine
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.FEATURE_HEIGHT_TRACKERLINE
import scqffold.qfoldmod.gui.TrackerHeaderSetting
import scqffold.qfoldmod.gui.TrackerLineSetting
import scqffold.qfoldmod.hud.HudRegistry
import scqffold.qfoldmod.hud.Tracker
import scqffold.qfoldmod.hud.TrackerLine

object MobTracker {
    private val scope = DianaFeatures.scope.child("mobTracker")

    data class Config(
        val position: ConfigManager.TrackerItem = ConfigManager.TrackerItem()
    )

    @Volatile
    var config: Config = scope.load(Config(), Config::class.java)
        private set

    fun saveGuiPosition(x: Int, y: Int, s: Float) {
        val current = scope.load(Config(), Config::class.java)
        val updated = current.copy(position = current.position.copy(x = x, y = y, scale = s))
        scope.save(updated)
        config = updated
        tracker.x = x
        tracker.y = y
        tracker.scale = s
    }

    fun toggleLineVisibility(lineId: String, hidden: Boolean) {
        val current = scope.load(Config(), Config::class.java)
        val hiddenLines = current.position.hiddenLines
        val updatedHidden = if (hidden) hiddenLines + lineId else hiddenLines - lineId
        val updated = current.copy(position = current.position.copy(hiddenLines = updatedHidden))
        scope.save(updated)
        config = updated
    }

    val feature: BoolSetting by lazy {
        val header = TrackerHeaderSetting(
            name = tracker.header,
            contentHeight = FEATURE_HEIGHT_TRACKERLINE
        )
        val lines = tracker.trackerLines.map { line ->
            TrackerLineSetting(
                lineId = line.id,
                trackerLine = line,
                contentHeight = FEATURE_HEIGHT_TRACKERLINE,
                isHidden = { line.id in config.position.hiddenLines },
                onToggle = { toggleLineVisibility(line.id, line.id !in config.position.hiddenLines) }
            )
        }
        BoolSetting(
            name = "Mob Tracker",
            description = "Tracks mythological mob kills",
            scope = scope,
            dropdown = listOf(header) + lines
        )
    }

    val tracker = Tracker(
        header = "§e§lMobs",
        trackerLines = arrayOf(
            MobTrackerLine("Minos Inquisitor", "Minos Inquisitor"),
            MobTrackerLine("King Minos", "King Minos"),
            MobTrackerLine("Manticore", "Manticore"),
            MobTrackerLine("Sphinx", "Sphinx"),
            MobTrackerLine("Minos Champion", "Minos Champion"),
            MobTrackerLine("Minotaur", "Minotaur"),
            MobTrackerLine("Gaia Construct", "Gaia Construct"),
            MobTrackerLine("Harpy", "Harpy"),
            MobTrackerLine("Cretan Bull", "Cretan Bull"),
            MobTrackerLine("Stranded Nymph", "Stranded Nymph"),
            MobTrackerLine("Siamese Lynxes", "Siamese Lynxes"),
            MobTrackerLine("Minos Hunter", "Minos Hunter"),
            TrackerLine(
                id = "Total Mobs", label = "Total Mobs", labelColor = "§e", valueColor = "§r",
                getValue = {
                    val total = MobData.getTotalMobs()
                    val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
                    val perHour = if (elapsedHours > 0) total / elapsedHours else 0.0
                    val totalStr = "§a${NumberFormatUtils.formatItemCount(total)}"
                    val rateStr = "§7(§b${NumberFormatUtils.formatItemRate(perHour)}§7/hr)"
                    "$totalStr $rateStr"
                }
            )
        ),
        getHiddenLines = { config.position.hiddenLines },
        x = config.position.x,
        y = config.position.y,
        scale = config.position.scale,
        baseWidth = 115
    )

    fun registerHud(): Subscription =
        HudRegistry.registerElement(
            id = "mob_tracker",
            name = "Mob Tracker",
            feature = feature,
            getX = { config.position.x },
            getY = { config.position.y },
            getScale = { config.position.scale },
            setPosition = { x, y, s -> saveGuiPosition(x, y, s) },
            getWidth = { tracker.width },
            getHeight = { tracker.height },
            draw = { graphics -> tracker.draw(graphics) }
        )
}