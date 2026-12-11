package scqffold.qfoldmod.core.utils.minecraft

import com.google.gson.Gson
import com.google.gson.JsonObject
import net.minecraft.client.Minecraft
import org.slf4j.LoggerFactory
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object UuidUtils {
    private val cache = ConcurrentHashMap<UUID, String>()
    private val httpClient = HttpClient.newHttpClient()
    private val gson = Gson()
    private val logger = LoggerFactory.getLogger("qfold-uuid")

    fun cachedUsername(uuid: UUID): String? = cache[uuid]

    private fun tabListUsername(uuid: UUID): String? {
        val connection = Minecraft.getInstance().player?.connection
        return connection?.getPlayerInfo(uuid)?.profile?.name
    }

    fun resolveUsername(uuid: UUID, onResolved: (String) -> Unit) {
        cache[uuid]?.let { onResolved(it); return }

        tabListUsername(uuid)?.let { name ->
            cache[uuid] = name
            onResolved(name)
            return
        }

        val trimmedId = uuid.toString().replace("-", "")
        val request = HttpRequest.newBuilder()
            .uri(URI.create("https://sessionserver.mojang.com/session/minecraft/profile/$trimmedId"))
            .GET()
            .build()

        httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
            .thenAccept { response ->
                if (response.statusCode() != 200) return@thenAccept
                val json = gson.fromJson(response.body(), JsonObject::class.java) ?: return@thenAccept
                val name = json.get("name")?.asString ?: return@thenAccept
                cache[uuid] = name
                Minecraft.getInstance().execute { onResolved(name) }
            }
            .exceptionally { e ->
                logger.warn("Failed to resolve username for {}: {}", uuid, e.toString())
                null
            }
    }
}