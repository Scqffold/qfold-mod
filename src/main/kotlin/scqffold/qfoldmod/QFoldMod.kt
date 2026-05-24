package scqffold.qfoldmod

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.commands.QFoldCommands
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.events.ChatListener
import scqffold.qfoldmod.core.events.HelmetListener
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures

import scqffold.qfoldmod.features.general.TrackerFeature
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState

object QFoldMod : ClientModInitializer {
    val logger = LoggerFactory.getLogger("qfold-mod")
	val mc: Minecraft by lazy { Minecraft.getInstance() }

	override fun onInitializeClient() {
		logger.info("QFoldMod initializing...")

		ConfigManager.init()

		DianaTrackerState.init()
		ChatListener.register()
		HelmetListener.register()

		QFoldCommands.register()

		TrackerFeature.init()
		TrackerFeature.register()

		ClientTickEvents.END_CLIENT_TICK.register {
			DianaTrackerState.tick()
		}

		if (ConfigManager.mainConfig.masterToggles.diana) DianaFeatures.enable()
		if (ConfigManager.mainConfig.masterToggles.dungeons) DungeonsFeatures.enable()
	}
}