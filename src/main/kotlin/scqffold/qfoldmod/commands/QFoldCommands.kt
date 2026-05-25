package scqffold.qfoldmod.commands

import com.mojang.brigadier.CommandDispatcher
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import scqffold.qfoldmod.core.utils.ChatUtils

object QFoldCommands {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            registerCommands(dispatcher)
        }
    }

    private fun registerCommands(dispatcher: CommandDispatcher<FabricClientCommandSource>) {
        // Build the base command hub
        val root = literal("qf")
            .then(
                literal("diana")
                    .then(DianaCommands.createDianaBranch())
                    .executes {
                        ChatUtils.sendMessage("§6QFoldMod §7- Use §e/qf diana <start|stop|reset|crown>§7 for options.")
                        1
                    }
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