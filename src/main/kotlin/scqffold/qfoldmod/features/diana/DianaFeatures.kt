package scqffold.qfoldmod.features.diana

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.api.PriceSyncManager
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.diana.DianaFeatures
import scqffold.qfoldmod.core.utils.HypixelPartyUtils
import scqffold.qfoldmod.features.diana.data.DianaChatHandler
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.hud.MobTracker
import scqffold.qfoldmod.features.diana.hud.ProfitTracker
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.features.diana.mechanics.CrownTracker
import scqffold.qfoldmod.features.diana.mechanics.DianaPartyCommands
import scqffold.qfoldmod.features.diana.mechanics.MobKillTime
import scqffold.qfoldmod.gui.BoolFeature
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.FEATURE_HEIGHT
import scqffold.qfoldmod.gui.FEATURE_HEIGHT_SUB
import scqffold.qfoldmod.gui.FEATURE_HEIGHT_TRACKERLINE
import scqffold.qfoldmod.gui.Feature
import scqffold.qfoldmod.gui.TrackerHeaderFeature
import scqffold.qfoldmod.gui.TrackerLineFeature
import scqffold.qfoldmod.hud.Tracker

object DianaFeatures {
    private val logger = LoggerFactory.getLogger("qfold-diana")
    private var isEnabled = false

    private fun buildLineFeatures(
        tracker: Tracker,
        getTracker: (DianaFeatures.DianaFeaturesConfig) -> DianaFeatures.DianaTrackerItem,
        setTracker: (DianaFeatures.DianaFeaturesConfig, DianaFeatures.DianaTrackerItem) -> DianaFeatures.DianaFeaturesConfig
    ): List<Feature> {
        val header = TrackerHeaderFeature(
            name = tracker.header,
            contentHeight = FEATURE_HEIGHT_TRACKERLINE
        )
        val lines = tracker.trackerLines.map { line ->
            TrackerLineFeature(
                lineId = line.id,
                trackerLine = line,
                contentHeight = FEATURE_HEIGHT_TRACKERLINE,
                isHidden = { line.id in getTracker(DianaFeatures.currentConfig).hiddenLines },
                onToggle = {
                    val currentlyHidden = line.id in getTracker(DianaFeatures.currentConfig).hiddenLines
                    DianaFeatures.toggleLineVisibility(
                        getTracker = getTracker,
                        setTracker = setTracker,
                        lineId = line.id,
                        hidden = !currentlyHidden
                    )
                }
            )
        }
        return listOf(header) + lines
    }

    val profitLineFeatures: List<Feature> = buildLineFeatures(
        tracker = ProfitTracker.tracker,
        getTracker = { it.profitTracker },
        setTracker = { config, tracker -> config.copy(profitTracker = tracker) }
    )
    val mobLineFeatures: List<Feature> = buildLineFeatures(
        tracker = MobTracker.tracker,
        getTracker = { it.mobTracker },
        setTracker = { config, tracker -> config.copy(mobTracker = tracker) }
    )

    val commandToggleFeatures: List<BoolFeature> = DianaPartyCommands.commandNames.map { commandName ->
        BoolFeature(
            name = commandName,
            description = "",
            contentHeight = FEATURE_HEIGHT_SUB,
            getter = { DianaFeatures.currentConfig.commandToggles[commandName] ?: true },
            configPath = "commandToggles.$commandName",
            writer = { path, value -> DianaFeatures.setConfigValue(path, value) }
        )
    }

    val category = Category(
        "Diana", listOf(
            BoolFeature(
                name = "Trackers",
                description = "Enable Diana trackers",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.trackers },
                configPath = "runtimeToggles.diana.trackers"
            ),
            BoolFeature(
                name = "Profit Tracker",
                description = "Tracks Diana session profit",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.profitTracker },
                configPath = "runtimeToggles.diana.profitTracker",
                dropdown = profitLineFeatures
            ),
            BoolFeature(
                name = "Mob Tracker",
                description = "Tracks mythological mob kills",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.mobTracker },
                configPath = "runtimeToggles.diana.mobTracker",
                dropdown = mobLineFeatures
            ),
            BoolFeature(
                name = "Party Commands",
                description = "Enables party commands for Diana",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.dianaPartyCommands },
                configPath = "runtimeToggles.diana.dianaPartyCommands",
                dropdown = commandToggleFeatures
            ),
            BoolFeature(
                name = "Burrow Speed",
                description = "Shows last burrow to average time comparison",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.burrowSpeed },
                configPath = "runtimeToggles.diana.burrowSpeed"
            ),
            BoolFeature(
                name = "Rare Mob Kill Time",
                description = "Displays time to kill rare mobs in chat",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.diana.mobKillTime },
                configPath = "runtimeToggles.diana.mobKillTime",
                dropdown = listOf(
                    BoolFeature(
                        name = "Send in party chat",
                        description = "Sends inquisitor and king kill times in party chat",
                        contentHeight = FEATURE_HEIGHT_SUB,
                        getter = { DianaFeatures.currentConfig.mobKillToParty },
                        configPath = "mobKillToParty",
                        writer = { path, value -> DianaFeatures.setConfigValue(path, value) }
                    )
                )
            )
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Diana features...")

        HypixelPartyUtils.registerHandler(DianaPartyCommands)

        DianaChatHandler.init()
        ProfitData.load()
        MobData.load()
        CrownTracker.init()
        MobKillTime.init()
        PriceSyncManager.startSyncLoop()

        BurrowSpeedFeature.init()
        BurrowSpeedFeature.register()

        isEnabled = true
    }

    fun disable() {
        if (!isEnabled) return
        logger.info("Disabling Diana features...")
        isEnabled = false
    }
}