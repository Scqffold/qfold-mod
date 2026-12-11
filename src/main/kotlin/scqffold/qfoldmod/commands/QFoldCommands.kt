package scqffold.qfoldmod.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.gui.FeatureRegistry

object QFoldCommands {

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            registerCommands(dispatcher)
        }
    }

    private fun registerCommands(dispatcher: CommandDispatcher<FabricClientCommandSource>) {
        // Built twice rather than redirected: a redirect node doesn't run the root's executes, so a bare /qfold failed.
        for (name in listOf("qf", "qfold")) dispatcher.register(buildRoot(name))
    }

    private fun buildRoot(name: String): LiteralArgumentBuilder<FabricClientCommandSource> {
        val root = literal(name)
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

        return ResourcePackCommands.registerResourcePackCommands(root)
            .executes {
                val mc = net.minecraft.client.Minecraft.getInstance()
                mc.execute { mc.gui.setScreen(scqffold.qfoldmod.gui.QFoldScreen()) }
                1
            }
    }
}
