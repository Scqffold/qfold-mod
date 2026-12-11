package scqffold.qfoldmod

import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.commands.QFoldCommands
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.addons.AddonLoader
import scqffold.qfoldmod.core.addons.AddonRegistry
import scqffold.qfoldmod.core.events.ClientEvents
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.initServerChat
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.NametagUtils
import scqffold.qfoldmod.core.utils.minecraft.ScoreboardUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockDateUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockMobUtils
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.gui.FeatureRegistry

object QFoldMod : ClientModInitializer {
    val logger = LoggerFactory.getLogger("qfold-mod")
	val mc: Minecraft by lazy { Minecraft.getInstance() }

	override fun onInitializeClient() {
		logger.info("QFoldMod initializing...")

		ConfigManager.init()

		ClientEvents.init()
		initServerChat()
		ServerTickEvent.init()

		HypixelPartyUtils.init()
		LocationUtils.init()
		NametagUtils.init()
		ScoreboardUtils.init()
		SkyblockDateUtils.init()
		SkyblockMobUtils.init()

		DianaTrackerState.loadSession()

		QFoldCommands.register()
		AddonLoader.load()
		FeatureRegistry.ensureAllDefaults()

		FeatureRegistry.featureCategories.forEach { (_, category) -> if (category.masterOn) category.enable() }
		FeatureRegistry.watchToggles()
		AddonRegistry.close()
	}
}
