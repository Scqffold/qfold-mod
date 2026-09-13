package scqffold.qfoldmod.features.dungeons

import org.slf4j.LoggerFactory
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.dungeons.DungeonsConfig
import scqffold.qfoldmod.core.utils.DungeonUtils
import scqffold.qfoldmod.features.dungeons.mechanics.ExplosiveShot
import scqffold.qfoldmod.features.dungeons.mechanics.I4IncompleteWarning
import scqffold.qfoldmod.features.dungeons.mechanics.I4Timer
import scqffold.qfoldmod.features.dungeons.mechanics.LastBreathTracker
import scqffold.qfoldmod.features.dungeons.mechanics.RTCADisplay
import scqffold.qfoldmod.features.dungeons.mechanics.SSTimer
import scqffold.qfoldmod.gui.BoolFeature
import scqffold.qfoldmod.gui.Category
import scqffold.qfoldmod.gui.FEATURE_HEIGHT
import scqffold.qfoldmod.gui.FEATURE_HEIGHT_SUB

object DungeonsFeatures {
    private val logger = LoggerFactory.getLogger("qfold-dungeons")
    private var isEnabled = false

    val category = Category(
        "Dungeons", listOf(
            BoolFeature(
                name = "Last Breath Timer",
                description = "Shows last breath release time in phase 2",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.lastBreathTracker },
                configPath = "runtimeToggles.dungeons.lastBreathTracker"
            ),
            BoolFeature(
                name = "RTCA Display",
                description = "Displays optimal XP gain for class average in the Dungeoneering skill menu",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.rtcaDisplay },
                configPath = "runtimeToggles.dungeons.rtcaDisplay",
                dropdown = listOf(
                    BoolFeature(
                        name = "Show as runs",
                        description = "Display as number of runs",
                        contentHeight = FEATURE_HEIGHT_SUB,
                        getter = { DungeonsConfig.currentConfig.rtcaDisplayAsRuns },
                        configPath = "rtcaDisplayAsRuns",
                        writer = { path, value -> DungeonsConfig.setConfigValue(path, value) }
                    )
                )
            ),
            BoolFeature(
                name = "Terminal Title Filter",
                description = "Hides titles from other players in phase 3",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.terminalTitleFilter },
                configPath = "runtimeToggles.dungeons.terminalTitleFilter"
            ),
            BoolFeature(
                name = "Simon Says Time",
                description = "Displays simon says completion time in chat",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.ssTimer },
                configPath = "runtimeToggles.dungeons.ssTimer",
                dropdown = listOf(
                    BoolFeature(
                        name = "Send to party chat",
                        description = "",
                        contentHeight = FEATURE_HEIGHT_SUB,
                        getter = { DungeonsConfig.currentConfig.ssTimeToParty },
                        configPath = "ssTimeToParty",
                        writer = { path, value -> DungeonsConfig.setConfigValue(path, value) }
                    )
                )
            ),
            BoolFeature(
                name = "I4 Time",
                description = "Displays I4 completion time in chat",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.i4Timer },
                configPath = "runtimeToggles.dungeons.i4Timer",
                dropdown = listOf(
                    BoolFeature(
                        name = "Send to party chat",
                        description = "",
                        contentHeight = FEATURE_HEIGHT_SUB,
                        getter = { DungeonsConfig.currentConfig.i4TimeToParty },
                        configPath = "i4TimeToParty",
                        writer = { path, value -> DungeonsConfig.setConfigValue(path, value) }
                    )
                )
            ),
            BoolFeature(
                name = "I4 Incomplete Warning",
                description = "Sends a warning if i4 is not complete in the last section",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.i4Warning },
                configPath = "runtimeToggles.dungeons.i4Warning",
                dropdown = listOf(
                    BoolFeature(
                        name = "Send to party chat",
                        description = "",
                        contentHeight = FEATURE_HEIGHT_SUB,
                        getter = { DungeonsConfig.currentConfig.i4WarningToParty },
                        configPath = "i4WarningToParty",
                        writer = { path, value -> DungeonsConfig.setConfigValue(path, value) }
                    )
                )
            ),
            BoolFeature(
                name = "Announce Explosive Shot",
                description = "Announces damage dealt per enemy in party chat",
                contentHeight = FEATURE_HEIGHT,
                getter = { ConfigManager.mainConfig.runtimeToggles.dungeons.announceExploShot },
                configPath = "runtimeToggles.dungeons.announceExploShot",
                dropdown = listOf(
                    BoolFeature(
                        name = "Only in boss",
                        description = "",
                        contentHeight = FEATURE_HEIGHT_SUB,
                        getter = { DungeonsConfig.currentConfig.exploShotInBoss },
                        configPath = "exploShotInBoss",
                        writer = { path, value -> DungeonsConfig.setConfigValue(path, value) }
                    )
                )
            )
        )
    )

    fun enable() {
        if (isEnabled) return
        logger.info("Initializing Dungeons features...")

        DungeonUtils.init()

        ExplosiveShot.init()
        I4IncompleteWarning.init()
        I4Timer.init()
        LastBreathTracker.init()
        RTCADisplay.init()
        RTCADisplay.register()
        SSTimer.init()

        isEnabled = true
    }
}