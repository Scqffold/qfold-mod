package scqffold.qfoldmod.commands

import com.mojang.brigadier.CommandDispatcher
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.trackers.profit.ProfitData
import scqffold.qfoldmod.utils.ChatUtils

object QFoldCommands {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            registerCommands(dispatcher)
        }
    }

    private fun registerCommands(dispatcher: CommandDispatcher<FabricClientCommandSource>) {
        val root = literal("qf")
            .then(literal("start").executes { start() })
            .then(literal("stop").executes { stop() })
            .then(literal("reset").executes { reset() })
            .build()

        val alias = literal("qfold")
            .then(literal("start").executes { start() })
            .then(literal("stop").executes { stop() })
            .then(literal("reset").executes { reset() })
            .build()

        dispatcher.root.addChild(root)
        dispatcher.root.addChild(alias)
    }

    private fun start(): Int {
        TrackerState.start()
        ChatUtils.sendMessage("§aTimer started.")
        return 1
    }

    private fun stop(): Int {
        TrackerState.stop()
        ChatUtils.sendMessage("§cTimer stopped.")
        return 1
    }

    private fun reset(): Int {
        TrackerState.reset()
        ProfitData.load()
        ChatUtils.sendMessage("§eTracker reset.")
        return 1
    }
}