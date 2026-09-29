package scqffold.qfoldmod.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.arguments.StringArgumentType.string
import com.mojang.brigadier.builder.RequiredArgumentBuilder.argument
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockId
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.misc.mechanics.ResourcePack
import scqffold.qfoldmod.gui.FeatureRegistry

object QFoldCommands {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            registerCommands(dispatcher)
        }
    }

    private fun registerCommands(dispatcher: CommandDispatcher<FabricClientCommandSource>) {
        val root = literal("qf")
            .then(
                DianaCommands.registerDianaBranch(
                    literal("diana").executes {
                        if (!FeatureRegistry.isCategoryEnabled(DianaFeatures.category)) {
                            ChatUtils.sendMessage(DianaCommands.DISABLED_MESSAGE)
                        } else {
                            ChatUtils.sendMessage("§6QFoldMod §7- Use §e/qf diana <pause|reset|crown>§7 for options.")
                        }
                        1
                    }
                )
            )
            .then(
                literal("whitelist")
                    .then(
                        literal("add")
                            .executes {
                                val stack = net.minecraft.client.Minecraft.getInstance().player?.mainHandItem
                                val id = stack?.skyblockId.orEmpty()
                                if (id.isBlank()) {
                                    ChatUtils.sendMessage("§cHeld item has no Skyblock ID.")
                                } else if (ResourcePack.addToWhitelist(id)) {
                                    ChatUtils.sendMessage("§aAdded $id to the resource pack whitelist.")
                                } else {
                                    ChatUtils.sendMessage("§e$id is already whitelisted.")
                                }
                                1
                            }
                            .then(argument<FabricClientCommandSource, String>("id", string())
                                    .executes { ctx ->
                                        val id = StringArgumentType.getString(ctx, "id")
                                        if (ResourcePack.addToWhitelist(id)) {
                                            ChatUtils.sendMessage("§aAdded $id to the resource pack whitelist.")
                                        } else {
                                            ChatUtils.sendMessage("§e$id is already whitelisted.")
                                        }
                                        1
                                    }
                            )
                    )
                    .then(
                        literal("remove")
                            .executes {
                                val stack = net.minecraft.client.Minecraft.getInstance().player?.mainHandItem
                                val id = stack?.skyblockId.orEmpty()
                                if (id.isBlank()) {
                                    ChatUtils.sendMessage("§cHeld item has no Skyblock ID.")
                                } else if (ResourcePack.removeFromWhitelist(id)) {
                                    ChatUtils.sendMessage("§aRemoved $id from the resource pack whitelist.")
                                } else {
                                    ChatUtils.sendMessage("§e$id was not on the whitelist.")
                                }
                                1
                            }
                            .then(argument<FabricClientCommandSource, String>("id", StringArgumentType.word())
                                    .executes { ctx ->
                                        val id = StringArgumentType.getString(ctx, "id")
                                        if (ResourcePack.removeFromWhitelist(id)) {
                                            ChatUtils.sendMessage("§aRemoved $id from the resource pack whitelist.")
                                        } else {
                                            ChatUtils.sendMessage("§e$id was not on the whitelist.")
                                        }
                                        1
                                    }
                            )
                    )
            )
            .executes {
                val mc = net.minecraft.client.Minecraft.getInstance()
                mc.execute { mc.setScreen(scqffold.qfoldmod.gui.QFoldScreen()) }
                1
            }
            .build()
        val alias = literal("qfold")
            .redirect(root)
            .build()
        dispatcher.root.addChild(root)
        dispatcher.root.addChild(alias)
    }
}