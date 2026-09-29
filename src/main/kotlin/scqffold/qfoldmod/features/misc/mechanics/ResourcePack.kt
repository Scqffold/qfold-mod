package scqffold.qfoldmod.features.misc.mechanics

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import scqffold.qfoldmod.QFoldMod.logger
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.core.utils.DelayUtils
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.LocationUtils
import scqffold.qfoldmod.features.misc.MiscFeatures
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.DropdownSubfeature
import scqffold.qfoldmod.gui.MainFeature
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ResourcePack {
    private val LOGGER = logger
    private val httpClient = HttpClient.newHttpClient()
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "qfoldmod-resourcepack-download").apply { isDaemon = true }
    }

    private const val PACK_FILE_NAME = "SkyBlock Resource Pack (QFoldMod).zip"

    private const val MODE_NEVER = "Never"
    private const val MODE_NOT_IN_SKYBLOCK = "Not in Skyblock"
    private const val MODE_ALWAYS = "Always"
    private val BLOCK_MODE_OPTIONS = listOf(MODE_NEVER, MODE_NOT_IN_SKYBLOCK, MODE_ALWAYS)

    private const val PACK_NS = "hypixel_skyblock"
    private const val PACK_PROCESSING_VERSION = 2
    private const val TOOLTIP_DIR = "assets/minecraft/textures/gui/sprites/tooltip/"
    private const val RELOCATED_TOOLTIP_PREFIX = "assets/$PACK_NS/textures/gui/sprites/tooltip/default_"

    private val scope = MiscFeatures.scope.child("resourcePack")

    private val redownloadOnUpdate = BoolSubfeature(
        name = "Redownload when pack updates",
        description = "Re-downloads the pack when Hypixel pushes a new version. When off, the pack is downloaded once and kept.",
        scope = scope,
        key = "redownloadOnUpdate",
        default = false
    )

    private val blockItemTooltips = DropdownSubfeature(
        name = "Block tooltips",
        description = "When to block SkyBlock's tooltip texture (requires pack to be downloaded locally)",
        scope = scope,
        key = "blockTooltips",
        options = BLOCK_MODE_OPTIONS,
        default = MODE_NEVER,
        fitWidthToOptions = true
    )

    private val downloadPack = BoolSubfeature(
        name = "Download pack locally",
        description = "Downloads the pack once and reuses it instead of re-downloading each join. Required for tooltip and text color blocking.",
        scope = scope,
        key = "downloadPack",
        default = false,
        dropdown = listOf(redownloadOnUpdate, blockItemTooltips)
    )

    private val neverBlockPaper = BoolSubfeature(
        name = "Never block paper textures",
        description = "Overrides texture blocking for paper items",
        scope = scope,
        key = "neverBlockPaper",
        default = false
    )

    private val whitelistEnabled = BoolSubfeature(
        name = "Enable whitelist",
        description = "Overrides texture blocking for whitelisted items (edit with /qf whitelist)",
        scope = scope,
        key = "whitelistEnabled",
        default = false
    )

    private val blockItemTextures = BoolSubfeature(
        name = "Block item textures",
        description = "Blocks custom SkyBlock item textures",
        scope = scope,
        key = "blockItemTextures",
        dropdown = listOf(neverBlockPaper,  whitelistEnabled)
    )

    val feature: MainFeature by lazy {
        MainFeature(
            name = "Resource Pack",
            description = "Various tweaks for the SkyBlock custom resource pack",
            scope = scope,
            key = "enabled",
            default = false,
            dropdown = listOf(
                downloadPack,
                blockItemTextures
            )
        )
    }

    fun shouldHandle(packet: ClientboundResourcePackPushPacket): Boolean {
        if (!feature.value) return false
        val url = packet.url()
        return url.contains("resourcepacks.hypixel.net") && url.contains("/SkyBlock/")
    }

    fun handlePush(packet: ClientboundResourcePackPushPacket, listener: ClientCommonPacketListenerImpl) {
        val newHash = packet.hash()
        LOGGER.info("Skyblock resource pack push received, hash={}", newHash)

        listener.send(ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.ACCEPTED))

        if (!downloadPack.value) {
            listener.send(ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED))
            return
        }

        val versionedHash = "$newHash#$PACK_PROCESSING_VERSION"
        val fileExists = Files.exists(getPackFile())
        val stored = scope.getValue("lastHash", "")
        val storedHash = stored.substringBefore("#")
        val storedVersion = stored.substringAfter("#", "0").toIntOrNull() ?: 0

        val needsReprocess = storedVersion != PACK_PROCESSING_VERSION
        val contentChanged = redownloadOnUpdate.value && storedHash != newHash

        val upToDate = fileExists && !needsReprocess && !contentChanged

        if (upToDate) {
            LOGGER.info("Pack already present locally, skipping download")
            listener.send(ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED))
            return
        }

        executor.execute {
            try {
                fetchPack(packet.url())
                scope.setValue("lastHash", versionedHash)
                LOGGER.info("Pack downloaded and saved, hash={}", newHash)
                DelayUtils.runAfterMs(100) {
                    ChatUtils.sendMessage("§aSkyBlock resource pack downloaded due to being missing or outdated. Select the pack using the resource packs menu.")
                }
                listener.send(ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED))
            } catch (e: Exception) {
                LOGGER.error("Failed to download SkyBlock resource pack", e)
                listener.send(ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD))
            }
        }
    }

    private fun fetchPack(url: String) {
        val request = HttpRequest.newBuilder(URI.create(url)).GET().build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray())
        if (response.statusCode() != 200) throw IOException("HTTP ${response.statusCode()}")

        val target = getPackFile()
        val tmp = target.resolveSibling(target.fileName.toString() + ".tmp")
        Files.write(tmp, relocatePackAssets(response.body()))
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
    }

    private fun getPackFile(): Path =
        FabricLoader.getInstance().gameDir.resolve("resourcepacks").resolve(PACK_FILE_NAME)

    private fun isBlocked(mode: String): Boolean = when (mode) {
        MODE_ALWAYS -> true
        MODE_NOT_IN_SKYBLOCK -> !LocationUtils.isOnSkyblock
        else -> false
    }

    private fun isNamespaceActive(namespace: String): Boolean =
        Minecraft.getInstance().resourceManager.namespaces.contains(namespace)

    fun shouldReplaceModel(itemStack: ItemStack, modelId: Identifier): Boolean {
        if (!feature.value) return false
        if (!isNamespaceActive(modelId.namespace)) return true
        if (!blockItemTextures.value) return false
        if (neverBlockPaper.value && itemStack.item == Items.PAPER) return false
        if (whitelistEnabled.value && whitelistedIds.contains(itemStack.skyblockId)) return false
        return true
    }

    fun tooltipSprite(computed: Identifier?, kind: String): Identifier? {
        if (computed == null || !feature.value) return null
        val packActive = isNamespaceActive(PACK_NS)
        val blocked = isBlocked(blockItemTooltips.value)

        if (computed.namespace == PACK_NS) {
            return if (!packActive || blocked) Identifier.withDefaultNamespace("tooltip/$kind") else null
        }
        if (computed.namespace == "minecraft" && computed.path == "tooltip/$kind") {
            return if (packActive && !blocked) Identifier.parse("$PACK_NS:tooltip/default_$kind") else null
        }
        return null
    }


    private fun relocatePackAssets(zipBytes: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val newName = relocatedName(entry.name) ?: entry.name
                    zos.putNextEntry(ZipEntry(newName))
                    zis.copyTo(zos)
                    zos.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }
        return out.toByteArray()
    }

    private fun relocatedName(entryName: String): String? {
        if (entryName.startsWith(TOOLTIP_DIR)) {
            return RELOCATED_TOOLTIP_PREFIX + entryName.removePrefix(TOOLTIP_DIR)
        }
        return null
    }

    private val whitelistFile: Path = FabricLoader.getInstance().configDir
        .resolve("qfoldmod").resolve("resources").resolve("item_whitelist.txt")

    private val whitelistedIds: MutableSet<String> = java.util.concurrent.CopyOnWriteArraySet(loadWhitelist())

    private fun loadWhitelist(): Set<String> {
        if (!Files.exists(whitelistFile)) return emptySet()
        return Files.readAllLines(whitelistFile).map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    private fun saveWhitelist() {
        Files.createDirectories(whitelistFile.parent)
        Files.write(whitelistFile, whitelistedIds.sorted())
    }

    fun addToWhitelist(skyblockId: String): Boolean {
        if (skyblockId.isBlank()) return false
        val added = whitelistedIds.add(skyblockId)
        if (added) saveWhitelist()
        return added
    }

    fun removeFromWhitelist(skyblockId: String): Boolean {
        val removed = whitelistedIds.remove(skyblockId)
        if (removed) saveWhitelist()
        return removed
    }
}