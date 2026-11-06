package scqffold.qfoldmod.commands

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType.getString
import com.mojang.brigadier.arguments.StringArgumentType.string
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder.argument
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft
import net.minecraft.core.registries.BuiltInRegistries
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockId
import scqffold.qfoldmod.features.misc.data.resourcepack.ItemRemaps
import scqffold.qfoldmod.features.misc.data.resourcepack.ItemWhitelist
import java.util.concurrent.CompletableFuture

object ResourcePackCommands {

    fun registerResourcePackCommands(qfNode: LiteralArgumentBuilder<FabricClientCommandSource>): LiteralArgumentBuilder<FabricClientCommandSource> {
        return qfNode
            .then(whitelistBranch())
            .then(remapBranch())
    }

    private fun whitelistBranch(): LiteralArgumentBuilder<FabricClientCommandSource> {
        return literal("whitelist")
            .then(literal("add")
                .executes { whitelistAdd(null) }
                .then(argument<FabricClientCommandSource, String>("id", string())
                    .executes { ctx -> whitelistAdd(getString(ctx, "id")) }
                )
            )
            .then(literal("remove")
                .executes { whitelistRemove(null) }
                .then(argument<FabricClientCommandSource, String>("id", string())
                    .executes { ctx -> whitelistRemove(getString(ctx, "id")) }
                )
            )
    }

    private fun remapBranch(): LiteralArgumentBuilder<FabricClientCommandSource> {
        return literal("remap")
            .then(literal("remove")
                .executes { remapRemove(null) }
                .then(argument<FabricClientCommandSource, String>("id", string())
                    .executes { ctx -> remapRemove(getString(ctx, "id")) }
                )
            )
            .then(argument<FabricClientCommandSource, String>("item", ItemIdArgument)
                .executes { ctx -> remapSet(getString(ctx, "item"), null) }
                .then(argument<FabricClientCommandSource, String>("id", string())
                    .executes { ctx -> remapSet(getString(ctx, "item"), getString(ctx, "id")) }
                )
            )
    }

    private fun heldSkyblockId(): String =
        Minecraft.getInstance().player?.mainHandItem?.skyblockId.orEmpty()

    private fun noHeldId(): Int {
        ChatUtils.sendMessage("§cHeld item has no SkyBlock ID")
        return 0
    }

    private fun whitelistAdd(explicitId: String?): Int {
        val id = explicitId ?: heldSkyblockId()
        if (id.isBlank()) return noHeldId()
        ChatUtils.sendMessage(
            if (ItemWhitelist.add(id)) "§aAdded $id to resource pack whitelist"
            else "§e$id is already whitelisted"
        )
        return 1
    }

    private fun whitelistRemove(explicitId: String?): Int {
        val id = explicitId ?: heldSkyblockId()
        if (id.isBlank()) return noHeldId()
        ChatUtils.sendMessage(
            if (ItemWhitelist.remove(id)) "§aRemoved $id from resource pack whitelist"
            else "§e$id was not on the whitelist"
        )
        return 1
    }

    private fun remapSet(rawItem: String, explicitId: String?): Int {
        val sbId = explicitId ?: heldSkyblockId()
        if (sbId.isBlank()) return noHeldId()
        val result = ItemRemaps.set(sbId, rawItem)
        if (result == null) {
            ChatUtils.sendMessage("§c'$rawItem' is not a valid item id")
            return 0
        }
        val change = result.previousItem?.let { "$it -> ${result.newItem}" } ?: result.newItem
        ChatUtils.sendMessage("§aRemapped $sbId: $change")
        return 1
    }

    private fun remapRemove(explicitId: String?): Int {
        val sbId = explicitId ?: heldSkyblockId()
        if (sbId.isBlank()) return noHeldId()
        val removed = ItemRemaps.remove(sbId)
        ChatUtils.sendMessage(
            if (removed != null) "§aRemoved remap for $sbId (was $removed)"
            else "§e$sbId has no remap"
        )
        return 1
    }

    private object ItemIdArgument : ArgumentType<String> {
        override fun parse(reader: StringReader): String {
            val start = reader.cursor
            while (reader.canRead() && reader.peek() != ' ') reader.skip()
            return reader.string.substring(start, reader.cursor)
        }

        override fun <S> listSuggestions(context: CommandContext<S>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
            val typed = builder.remaining.lowercase()
            BuiltInRegistries.ITEM.keySet().forEach { id ->
                val short = if (id.namespace == "minecraft") id.path else id.toString()
                if (short.startsWith(typed) || id.toString().startsWith(typed)) {
                    builder.suggest(if (':' in typed) id.toString() else short)
                }
            }
            return builder.buildFuture()
        }
    }
}