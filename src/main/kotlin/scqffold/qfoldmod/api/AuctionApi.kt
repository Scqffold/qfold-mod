package scqffold.qfoldmod.api

import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

object AuctionApi {

    private val client = HttpClient.newHttpClient()
    private val scope = CoroutineScope(Dispatchers.IO)
    private const val BASE_URL = "https://sky.coflnet.com/api/auctions/tag"

    fun fetchLowestBins(
        itemIds: Collection<String>,
        onComplete: (Map<String, Double>) -> Unit
    ) {
        scope.launch {
            try {
                val prices = mutableMapOf<String, Double>()

                for (id in itemIds) {
                    val price = fetchLowestBin(id) ?: continue
                    prices[id] = price
                }

                onComplete(prices)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun fetchLowestBin(itemId: String): Double? {
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$BASE_URL/$itemId/active/bin"))
                .GET()
                .build()

            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            val array = JsonParser.parseString(response.body()).asJsonArray

            if (array.isEmpty) return null

            array.minOfOrNull { it.asJsonObject.get("startingBid").asDouble }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}