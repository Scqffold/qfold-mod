package scqffold.qfoldmod.features.misc.mechanics

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.QFoldMod
import scqffold.qfoldmod.core.utils.LocationUtils
import scqffold.qfoldmod.features.misc.MiscFeatures
import java.io.IOException
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.Executors
import kotlin.io.path.exists
import kotlin.io.path.name

enum class PackBlockMode {
    NEVER,
    OUTSIDE_SKYBLOCK,
    ALWAYS
}

object ResourcePack {
    private val LOGGER = QFoldMod.logger
    private val httpClient = HttpClient.newHttpClient()
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "qfoldmod-resourcepack-download").apply { isDaemon = true }
    }

    private val config = MiscFeatures.scope.child("resourcePack")
    private const val PACK_FILE_NAME = "SkyBlock Resource Pack (QFoldMod).zip"

    fun shouldHandle(packet: ClientboundResourcePackPushPacket): Boolean {
        return packet.url().contains("resourcepacks.hypixel.net") && packet.url().contains("/SkyBlock/")
    }

    fun handlePush(packet: ClientboundResourcePackPushPacket, listener: ClientCommonPacketListenerImpl) {
        val newHash = packet.hash()
        LOGGER.info("Skyblock resource pack push received, hash={}", newHash)

        val storedHash = config.getValue("lastHash", "")

        listener.send(ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.ACCEPTED))

        if (storedHash == newHash && getPackFile().exists()) {
            LOGGER.info("Hash unchanged and file present, skipping download")
            listener.send(
                ServerboundResourcePackPacket(
                    packet.id(),
                    ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED
                )
            )
            return
        }

        executor.execute {
            try {
                downloadPack(packet.url())
                config.setValue("lastHash", newHash)
                LOGGER.info("Pack downloaded and saved, hash={}", newHash)
                listener.send(
                    ServerboundResourcePackPacket(
                        packet.id(),
                        ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED
                    )
                )
            } catch (e: Exception) {
                LOGGER.error("Failed to download Skyblock resource pack", e)
                listener.send(
                    ServerboundResourcePackPacket(
                        packet.id(),
                        ServerboundResourcePackPacket.Action.FAILED_DOWNLOAD
                    )
                )
            }
        }
    }

    private fun downloadPack(url: String) {
        val request = HttpRequest.newBuilder(URI.create(url)).GET().build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray())
        if (response.statusCode() != 200) throw IOException("HTTP ${response.statusCode()}")

        val target = getPackFile()
        val tmp = target.resolveSibling(target.name + ".tmp")
        Files.write(tmp, response.body())
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
    }

    private fun getPackFile(): Path =
        FabricLoader.getInstance().gameDir.resolve("resourcepacks").resolve(PACK_FILE_NAME)

    fun getBlockMode(): PackBlockMode {
        val stored = config.getValue("blockMode", PackBlockMode.NEVER.name)
        return runCatching { PackBlockMode.valueOf(stored) }.getOrDefault(PackBlockMode.NEVER)
    }

    fun setBlockMode(mode: PackBlockMode) {
        config.setValue("blockMode", mode.name)
    }

    fun isBlockedInCurrentContext(): Boolean {
        return when (getBlockMode()) {
            PackBlockMode.NEVER -> false
            PackBlockMode.ALWAYS -> true
            PackBlockMode.OUTSIDE_SKYBLOCK -> !LocationUtils.isOnSkyblock
        }
    }

    private fun isNamespaceActive(namespace: String): Boolean {
        return Minecraft.getInstance().resourceManager.namespaces.contains(namespace)
    }

    fun shouldReplaceModel(itemStack: ItemStack, modelId: Identifier): Boolean {
        if (isBlockedInCurrentContext()) return true
        return !isNamespaceActive(modelId.namespace)
    }

    fun shouldBlockTooltip(spriteId: Identifier): Boolean {
        if (isBlockedInCurrentContext()) return true
        return !isNamespaceActive(spriteId.namespace)
    }
}