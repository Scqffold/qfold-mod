package scqffold.qfoldmod

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.api.AuctionApi
import scqffold.qfoldmod.api.BazaarApi
import scqffold.qfoldmod.api.ItemCategories.auctionItems
import scqffold.qfoldmod.api.ItemCategories.bazaarItems
import scqffold.qfoldmod.api.NpcPrices
import scqffold.qfoldmod.commands.QFoldCommands
import scqffold.qfoldmod.events.ChatListener
import scqffold.qfoldmod.events.HelmetListener

import scqffold.qfoldmod.features.TrackerFeature
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.trackers.profit.CrownTracker
import scqffold.qfoldmod.trackers.profit.ProfitData

object QFoldMod : ClientModInitializer {
    val logger = LoggerFactory.getLogger("qfold-mod")
	val mc: Minecraft by lazy { Minecraft.getInstance() }

	override fun onInitializeClient() {
		logger.info("QFoldMod initialized for 1.21.11!")
		TrackerState.init()
		TrackerFeature.init()
		TrackerFeature.register()

		ChatListener.register()
		HelmetListener.register()

		CrownTracker.init()

		QFoldCommands.register()

		ClientTickEvents.END_CLIENT_TICK.register {
			TrackerState.tick()
		}

		AuctionApi.fetchLowestBins(auctionItems) { prices ->
			ProfitData.updatePrices(prices)
		}
		BazaarApi.fetchPrices(bazaarItems.toList()) { prices ->
			ProfitData.updatePrices(prices)
		}
		ProfitData.updatePrices(NpcPrices.prices)
	}
}