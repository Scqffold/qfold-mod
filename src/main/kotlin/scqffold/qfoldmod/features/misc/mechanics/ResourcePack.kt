package scqffold.qfoldmod.features.misc.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket.Action
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.slf4j.LoggerFactory
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.features.misc.data.resourcepack.ItemRemaps
import scqffold.qfoldmod.features.misc.data.resourcepack.ItemWhitelist
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.ClientCommonPacketListenerHooks
import scqffold.qfoldmod.core.mixinhelpers.ItemModelResolverHooks
import scqffold.qfoldmod.core.mixinhelpers.TooltipRenderHooks
import scqffold.qfoldmod.features.misc.data.resourcepack.LocalPack
import scqffold.qfoldmod.features.misc.data.resourcepack.PACK_NS
import scqffold.qfoldmod.features.misc.data.resourcepack.PackSelection
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.DropdownSetting

object ResourcePack : Feature() {
    private val LOGGER = LoggerFactory.getLogger("QFoldMod/ResourcePack")

    private const val MODE_NEVER = "Never"
    private const val MODE_NOT_IN_SKYBLOCK = "Not in Skyblock"
    private const val MODE_ALWAYS = "Always"
    private val BLOCK_MODE_OPTIONS = listOf(MODE_NEVER, MODE_NOT_IN_SKYBLOCK, MODE_ALWAYS)

    private val scope = MiscFeatures.scope.child("resourcePack")
    private val localPack = LocalPack()

    private val redownloadOnUpdate = BoolSetting(
        name = "Redownload when pack updates",
        description = "Re-downloads the pack when Hypixel pushes a new version. When off, the pack is downloaded once and kept.",
        scope = scope,
        key = "redownloadOnUpdate",
        default = false
    )

    private val blockItemTooltips = DropdownSetting(
        name = "Block tooltips",
        description = "When to block SkyBlock's tooltip texture (requires pack to be downloaded locally)",
        scope = scope,
        key = "blockTooltips",
        options = BLOCK_MODE_OPTIONS,
        default = MODE_NEVER,
        fitWidthToOptions = true
    )

    private val downloadPack = BoolSetting(
        name = "Download pack locally",
        description = "Downloads the pack once and reuses it instead of re-downloading each join. Required for tooltip and text color blocking.",
        scope = scope,
        key = "downloadPack",
        default = false,
        dropdown = listOf(redownloadOnUpdate, blockItemTooltips)
    )

    private val neverBlockPaper = BoolSetting(
        name = "Never block paper textures",
        description = "Overrides texture blocking for paper items",
        scope = scope,
        key = "neverBlockPaper",
        default = false
    )

    private val whitelistEnabled = BoolSetting(
        name = "Enable whitelist",
        description = "Overrides texture blocking for whitelisted items (/qf whitelist)",
        scope = scope,
        key = "whitelistEnabled",
        default = false
    )

    private val blockItemTextures = BoolSetting(
        name = "Block item textures",
        description = "Blocks custom SkyBlock item textures",
        scope = scope,
        key = "blockItemTextures",
        dropdown = listOf(neverBlockPaper,  whitelistEnabled)
    )

    private val applyRemaps = BoolSetting(
        name = "Apply item remaps",
        description = "Change the vanilla texture of SkyBlock items (/qf remap)",
        scope = scope,
        key = "applyRemaps",
        default = true
    )

    override val setting: MainSetting by lazy {
        MainSetting(
            name = "Resource Pack",
            description = "Various tweaks for the SkyBlock custom resource pack",
            scope = scope,
            key = "enabled",
            default = false,
            dropdown = listOf(
                downloadPack,
                blockItemTextures,
                applyRemaps
            )
        )
    }

    override fun onStart() {
        track(ClientCommonPacketListenerHooks.resourcePackPush.add { packet, listener ->
            if (!shouldHandle(packet)) return@add false
            handlePush(packet, listener)
            true
        })
        track(ItemModelResolverHooks.itemModel.add(::resolveItemModel))
        track(TooltipRenderHooks.tooltipSprite.add(::tooltipSprite))
    }

    private fun shouldHandle(packet: ClientboundResourcePackPushPacket): Boolean {
        if (!active) return false
        val url = packet.url()
        return url.contains("resourcepacks.hypixel.net") && url.contains("/SkyBlock/")
    }

    private fun handlePush(packet: ClientboundResourcePackPushPacket, listener: ClientCommonPacketListenerImpl) {
        LOGGER.info("Skyblock resource pack push received, hash={}", packet.hash())
        listener.send(ServerboundResourcePackPacket(packet.id(), Action.ACCEPTED))

        if (!downloadPack.value || localPack.isUpToDate(packet.hash(), redownloadOnUpdate.value)) {
            listener.send(ServerboundResourcePackPacket(packet.id(), Action.SUCCESSFULLY_LOADED))
            return
        }

        val mc = Minecraft.getInstance()
        fun reply(success: Boolean) {
            listener.send(
                ServerboundResourcePackPacket(packet.id(), if (success) Action.SUCCESSFULLY_LOADED else Action.FAILED_DOWNLOAD)
            )
        }

        mc.execute {
            val current = PackSelection.current()
            val target = LocalPack.targetName(packet.hash(), current)

            localPack.download(packet.url(), packet.hash(), target) { success ->
                mc.execute {
                    if (!success) {
                        reply(false)
                        return@execute
                    }
                    DelayUtils.runAfterMs(100) {
                        ChatUtils.sendMessage("§aSkyBlock resource pack downloaded due to being missing or outdated")
                    }
                    if (current != null) PackSelection.swap(current, target)
                    localPack.deleteOthers(target) { reply(true) }
                }
            }
        }
    }

    private fun isBlocked(mode: String): Boolean = when (mode) {
        MODE_ALWAYS -> true
        MODE_NOT_IN_SKYBLOCK -> !LocationUtils.isOnSkyblock
        else -> false
    }

    private fun isPackActive(): Boolean =
        Minecraft.getInstance().resourceManager.namespaces.contains(PACK_NS)

    private fun vanillaModel(stack: ItemStack): Identifier = BuiltInRegistries.ITEM.getKey(stack.item)

    private fun remapsLive(): Boolean = applyRemaps.value && !ItemRemaps.isEmpty()

    private fun isTextureBlocked(sbId: String): Boolean =
        blockItemTextures.value && !(whitelistEnabled.value && sbId.isNotEmpty() && sbId in ItemWhitelist)

    private fun remapFor(sbId: String, hasTexture: Boolean): Identifier? =
        if (sbId.isNotEmpty() && (!hasTexture || isTextureBlocked(sbId))) ItemRemaps.modelFor(sbId) else null

    fun visibleRemap(stack: ItemStack): Identifier? {
        if (!active || !remapsLive()) return null
        val modelId = stack.get(DataComponents.ITEM_MODEL) ?: return null
        return remapFor(stack.skyblockId, modelId.namespace == PACK_NS && isPackActive())
    }

    private fun resolveItemModel(itemStack: ItemStack, modelId: Identifier): Identifier? {
        if (!active) return null

        val isPackModel = modelId.namespace == PACK_NS
        val remapsLive = remapsLive()
        if (!isPackModel && !remapsLive) return null

        val sbId = if (remapsLive || whitelistEnabled.value) itemStack.skyblockId else ""
        val hasTexture = isPackModel && isPackActive()
        val blocked = isTextureBlocked(sbId)

        if (remapsLive) remapFor(sbId, hasTexture)?.let { return it }

        if (!hasTexture) return if (isPackModel) vanillaModel(itemStack) else null
        if (!blocked) return null
        if (itemStack.item == Items.PAPER && neverBlockPaper.value) return null
        return vanillaModel(itemStack)
    }

    private fun tooltipSprite(computed: Identifier?, kind: String): Identifier? {
        if (computed == null || !active) return null
        val packActive = isPackActive()
        val canBlock = packActive && LocalPack.relocatedTooltipExists(kind)

        if (computed.namespace == PACK_NS) {
            return if (!packActive || (canBlock && isBlocked(blockItemTooltips.value)))
                Identifier.withDefaultNamespace("tooltip/$kind") else null
        }
        if (computed.namespace == "minecraft" && computed.path == "tooltip/$kind") {
            return if (canBlock && !isBlocked(blockItemTooltips.value))
                LocalPack.relocatedTooltipSprite(kind) else null
        }
        return null
    }
}