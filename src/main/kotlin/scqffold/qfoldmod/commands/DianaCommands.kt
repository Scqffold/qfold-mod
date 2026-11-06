package scqffold.qfoldmod.commands

import com.mojang.brigadier.arguments.StringArgumentType.getString
import com.mojang.brigadier.arguments.StringArgumentType.string
import com.mojang.brigadier.builder.RequiredArgumentBuilder.argument
import com.mojang.brigadier.context.CommandContext
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.gui.FeatureRegistry

object DianaCommands {

    internal const val DISABLED_MESSAGE = "§cThis command is currently disabled. Enable the master toggle for Diana features to use this command."

    private inline fun dianaExecute(crossinline block: () -> Int): (CommandContext<FabricClientCommandSource>) -> Int {
        return { _ ->
            if (!FeatureRegistry.isCategoryEnabled(DianaFeatures.category)) {
                ChatUtils.sendMessage(DISABLED_MESSAGE)
                0
            } else {
                block()
            }
        }
    }

    fun registerDianaBranch(dianaNode: LiteralArgumentBuilder<FabricClientCommandSource>): LiteralArgumentBuilder<FabricClientCommandSource> {
        return dianaNode
            .then(literal("pause").executes(dianaExecute { pause() }))
            .then(literal("reset").executes(dianaExecute { reset() }))
            .then(literal("crown")
                .executes {
                    if (!FeatureRegistry.isCategoryEnabled(DianaFeatures.category)) {
                        ChatUtils.sendMessage(DISABLED_MESSAGE)
                    } else {
                        ChatUtils.sendMessage("§7Usage: §e/qf diana crown <0CoinPrice> <1BCoinPrice>")
                    }
                    1
                }
                .then(argument<FabricClientCommandSource, String>("emptyPrice", string())
                    .executes {
                        if (!FeatureRegistry.isCategoryEnabled(DianaFeatures.category)) {
                            ChatUtils.sendMessage(DISABLED_MESSAGE)
                        } else {
                            ChatUtils.sendMessage("§7Usage: §e/qf diana crown <0CoinPrice> <1BCoinPrice>")
                        }
                        1
                    }
                    .then(argument<FabricClientCommandSource, String>("fullPrice", string())
                        .executes { ctx ->
                            if (!FeatureRegistry.isCategoryEnabled(DianaFeatures.category)) {
                                ChatUtils.sendMessage(DISABLED_MESSAGE)
                                return@executes 0
                            }
                            val empty = getString(ctx, "emptyPrice").toLongOrNull()
                            val full = getString(ctx, "fullPrice").toLongOrNull()
                            if (empty == null || full == null) {
                                ChatUtils.sendMessage("§cInvalid values. Usage: /qf diana crown <0CoinPrice> <1BCoinPrice>")
                                0
                            } else {
                                crown(empty, full)
                            }
                        }
                    )
                )
            )
    }

    private fun pause(): Int {
        if (!DianaTrackerState.isRunning) {
            ChatUtils.sendMessage("§cTracker is not running.")
            return 0
        }
        DianaTrackerState.pause()
        ChatUtils.sendMessage("§eTracker paused.")
        return 1
    }

    private fun reset(): Int {
        DianaTrackerState.reset()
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