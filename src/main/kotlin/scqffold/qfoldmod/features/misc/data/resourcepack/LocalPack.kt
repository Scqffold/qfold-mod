package scqffold.qfoldmod.features.misc.data.resourcepack

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier
import org.slf4j.LoggerFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStreamReader
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.concurrent.Executors
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

const val PACK_NS = "hypixel_skyblock"

class LocalPack {
    private class Stamp(val hash: String, val version: Int)

    private val httpClient = HttpClient.newHttpClient()
    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "qfoldmod-resourcepack-download").apply { isDaemon = true }
    }

    fun isUpToDate(newHash: String, redownloadOnUpdate: Boolean): Boolean {
        val newest = ownFiles().maxByOrNull { Files.getLastModifiedTime(it) } ?: return false
        val stamp = readStamp(newest) ?: return false
        if (stamp.version != PACK_PROCESSING_VERSION) return false
        return !redownloadOnUpdate || stamp.hash == newHash
    }

    private fun readStamp(file: Path): Stamp? {
        return try {
            ZipFile(file.toFile()).use { zip ->
                val entry = zip.getEntry(STAMP_ENTRY) ?: return null
                val json = JsonParser.parseReader(
                    InputStreamReader(zip.getInputStream(entry), Charsets.UTF_8)
                ).asJsonObject
                Stamp(json["hash"].asString, json["processingVersion"].asInt)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun download(url: String, hash: String, fileName: String, onDone: (Boolean) -> Unit) {
        executor.execute {
            val ok = try {
                fetch(url, fileName, hash)
                LOGGER.info("Pack downloaded and saved, hash={}", hash)
                true
            } catch (e: Exception) {
                LOGGER.error("Failed to download Skyblock resource pack", e)
                false
            }
            onDone(ok)
        }
    }

    private fun fetch(url: String, fileName: String, hash: String) {
        val request = HttpRequest.newBuilder(URI.create(url)).GET().build()
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray())
        if (response.statusCode() != 200) throw IOException("HTTP ${response.statusCode()}")

        val target = packFile(fileName)
        Files.createDirectories(target.parent)
        val tmp = target.resolveSibling(target.fileName.toString() + ".tmp")
        Files.write(tmp, relocatePackAssets(response.body(), hash))
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING)
    }

    private fun relocatePackAssets(zipBytes: ByteArray, hash: String): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    val newName = if (!entry.isDirectory && name.startsWith(TOOLTIP_DIR))
                        RELOCATED_TOOLTIP_PREFIX + name.removePrefix(TOOLTIP_DIR) else name
                    zos.putNextEntry(ZipEntry(newName))
                    if (name == "pack.mcmeta") zos.write(rewriteMcmeta(zis.readBytes())) else zis.copyTo(zos)
                    zos.closeEntry()
                    entry = zis.nextEntry
                }
            }
            val stamp = JsonObject().apply {
                addProperty("hash", hash)
                addProperty("processingVersion", PACK_PROCESSING_VERSION)
            }
            zos.putNextEntry(ZipEntry(STAMP_ENTRY))
            zos.write(stamp.toString().toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }
        return out.toByteArray()
    }

    private fun rewriteMcmeta(bytes: ByteArray): ByteArray = try {
        val root = JsonParser.parseString(String(bytes, Charsets.UTF_8)).asJsonObject
        val pack = root.getAsJsonObject("pack") ?: JsonObject().also { root.add("pack", it) }
        pack.addProperty("description", PACK_DESCRIPTION)
        root.toString().toByteArray(Charsets.UTF_8)
    } catch (e: Exception) {
        LOGGER.warn("Could not rewrite pack.mcmeta, leaving it unchanged", e)
        bytes
    }

    fun deleteOthers(keep: String, onDone: () -> Unit) {
        executor.execute {
            var remaining = ownFiles().filter { it.fileName.toString() != keep }
            repeat(60) {
                if (remaining.isNotEmpty()) {
                    remaining = remaining.filter { file ->
                        try { Files.deleteIfExists(file); false } catch (_: IOException) { true }
                    }
                    if (remaining.isNotEmpty()) Thread.sleep(500)
                }
            }
            remaining.forEach { LOGGER.warn("Could not delete old pack file {}", it.fileName) }
            onDone()
        }
    }

    companion object {
        private val LOGGER = LoggerFactory.getLogger("QFoldMod/ResourcePack/LocalPack")

        private const val STAMP_ENTRY = "qfoldmod.json"

        private const val PACK_PROCESSING_VERSION = 4 // bump when the zip rewrite changes
        private const val PACK_DESCRIPTION = "QFoldMod"
        private const val TOOLTIP_DIR = "assets/minecraft/textures/gui/sprites/tooltip/"
        private const val RELOCATED_TOOLTIP_PREFIX = "assets/$PACK_NS/textures/gui/sprites/tooltip/default_"

        val OWN_FILE = Regex("""SkyBlock Resource Pack \((?:[0-9A-Za-z]{5}|QFoldMod)\)(?: 2)?\.zip""")

        private fun packDir(): Path = FabricLoader.getInstance().gameDir.resolve("resourcepacks")
        private fun packFile(fileName: String): Path = packDir().resolve(fileName)

        private fun ownFiles(): List<Path> {
            val dir = packDir()
            if (!Files.isDirectory(dir)) return emptyList()
            return Files.list(dir).use { stream ->
                stream.filter { OWN_FILE.matches(it.fileName.toString()) }.toList()
            }
        }

        fun targetName(hash: String, current: String?): String {
            val base = "SkyBlock Resource Pack (${hash.take(5)}).zip"
            return if (base != current) base else "SkyBlock Resource Pack (${hash.take(5)}) 2.zip"
        }

        fun relocatedTooltipSprite(kind: String): Identifier = Identifier.parse("$PACK_NS:tooltip/default_$kind")

        fun relocatedTooltipExists(kind: String): Boolean {
            val path = Identifier.parse("$PACK_NS:textures/gui/sprites/tooltip/default_$kind.png")
            return Minecraft.getInstance().resourceManager.getResource(path).isPresent
        }
    }
}