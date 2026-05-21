package scqffold.qfoldmod.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType.getString
import com.mojang.brigadier.arguments.StringArgumentType.string
import com.mojang.brigadier.builder.RequiredArgumentBuilder.argument
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import scqffold.qfoldmod.tracker.TrackerState
import scqffold.qfoldmod.trackers.mob.MobData
import scqffold.qfoldmod.trackers.profit.CrownTracker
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
            .then(literal("start")
                .executes { start(-1L) }
                .then(argument<FabricClientCommandSource, String>("seconds", string())
                    .executes { ctx ->
                        val seconds = getString(ctx, "seconds").toLongOrNull()
                        if (seconds == null || seconds <= 0) {
                            ChatUtils.sendMessage("§cInvalid duration. Usage: /qf start <seconds>")
                            0
                        } else {
                            start(seconds)
                        }
                    }
                )
            )
            .then(literal("stop").executes { stop() })
            .then(literal("reset").executes { reset() })
            .then(literal("crown")
                .then(argument<FabricClientCommandSource, String>("emptyPrice", string())
                    .then(argument<FabricClientCommandSource, String>("fullPrice", string())
                        .executes { ctx ->
                            val empty = getString(ctx, "emptyPrice").toLongOrNull()
                            val full = getString(ctx, "fullPrice").toLongOrNull()
                            if (empty == null || full == null) {
                                ChatUtils.sendMessage("§cInvalid values. Usage: /qf crown <emptyPrice> <fullPrice>")
                                0
                            } else {
                                crown(empty, full)
                            }
                        }
                    )
                )
            )
            .build()

        val alias = literal("qfold")
            .redirect(root)
            .build()

        dispatcher.root.addChild(root)
        dispatcher.root.addChild(alias)
    }

    private fun start(autoStopSeconds: Long): Int {
        if (TrackerState.isRunning) {
            ChatUtils.sendMessage("§cTracker is already running.")
            return 0
        }
        TrackerState.start(autoStopSeconds)
        val msg = if (autoStopSeconds > 0)
            "§aTimer started for §f${autoStopSeconds}s§a."
        else
            "§aTimer started."
        ChatUtils.sendMessage(msg)
        return 1
    }

    private fun stop(): Int {
        if (!TrackerState.isRunning) {
            ChatUtils.sendMessage("§cTracker is not running.")
            return 0
        }
        TrackerState.stop()
        CrownTracker.stopTracking()
        ChatUtils.sendMessage("§cTimer stopped.")
        return 1
    }

    private fun reset(): Int {
        TrackerState.reset()
        ProfitData.reset()
        MobData.reset()
        ChatUtils.sendMessage("§eTracker reset.")
        return 1
    }

    private fun crown(emptyPrice: Long, fullPrice: Long): Int {
        val unitPrice = (fullPrice - emptyPrice) / 1_000_000_000.0
        ProfitData.updatePrices(mapOf("CROWN_COINS" to unitPrice))
        ChatUtils.sendMessage("§aCrown price updated. §7Unit price: §6${"%.2f".format(unitPrice)}§7/coin")
        return 1
    }
}