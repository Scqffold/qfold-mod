package scqffold.qfoldmod

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.commands.QFoldCommands
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.events.HelmetListener
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.initServerChat
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.NametagUtils
import scqffold.qfoldmod.core.utils.minecraft.ScoreboardUtils
import scqffold.qfoldmod.core.utils.skyblock.ForagingContestUtils
import scqffold.qfoldmod.core.utils.skyblock.ForagingUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.SafariUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockDateUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockMobUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.features.general.GeneralFeatures
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.features.safari.SafariFeatures
import scqffold.qfoldmod.gui.FeatureRegistry

object QFoldMod : ClientModInitializer {
    val logger = LoggerFactory.getLogger("qfold-mod")
	val mc: Minecraft by lazy { Minecraft.getInstance() }

	override fun onInitializeClient() {
		logger.info("QFoldMod initializing...")

		ConfigManager.init()

		initServerChat()
		ServerTickEvent.init()

		ForagingContestUtils.init()
		ForagingUtils.init()
		HypixelPartyUtils.init()
		LocationUtils.init()
		NametagUtils.init()
		SafariUtils.init()
		ScoreboardUtils.init()
		SkyblockDateUtils.init()
		SkyblockMobUtils.init()

		DianaTrackerState.init()
		HelmetListener.register()

		QFoldCommands.register()
		FeatureRegistry.ensureAllDefaults()

		ClientTickEvents.END_CLIENT_TICK.register {
			if (MasterFeatures.dianaFeature.value) {
				DianaTrackerState.tick()
			}
		}

		GeneralFeatures.enable()
		if (MasterFeatures.dianaFeature.value) DianaFeatures.enable()
		if (MasterFeatures.dungeonsFeature.value) DungeonsFeatures.enable()
		if (MasterFeatures.foragingFeature.value) ForagingFeatures.enable()
		if (MasterFeatures.safariFeature.value) SafariFeatures.enable()
		MiscFeatures.enable()
	}
}