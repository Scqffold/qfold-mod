package scqffold.qfoldmod

import net.fabricmc.api.ClientModInitializer
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.api.BazaarApi
import scqffold.qfoldmod.commands.QFoldCommands
import scqffold.qfoldmod.events.ChatListener

import scqffold.qfoldmod.features.TrackerFeature
import scqffold.qfoldmod.trackers.profit.ProfitData

object QFoldMod : ClientModInitializer {
    private val logger = LoggerFactory.getLogger("qfold-mod")
	val mc: Minecraft by lazy { Minecraft.getInstance() }

	override fun onInitializeClient() {
		logger.info("QFoldMod initialized for 1.21.11!")
		TrackerFeature.init()
		TrackerFeature.register()
		ChatListener.register()
		QFoldCommands.register()

		BazaarApi.fetchPrices(listOf("GRIFFIN_FEATHER", "ENCHANTED_IRON")) { prices ->
			ProfitData.updatePrices(prices)
			logger.info("Bazaar prices updated: $prices")
		}
	}
}