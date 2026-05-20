package scqffold.qfoldmod.api

import com.google.gson.JsonParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

object BazaarApi {

    private val client = HttpClient.newHttpClient()
    private val scope = CoroutineScope(Dispatchers.IO)
    private const val URL = "https://api.hypixel.net/skyblock/bazaar"

    fun fetchPrices(productIds: List<String>, onComplete: (Map<String, Double>) -> Unit) {
        scope.launch {
            try {
                val request = HttpRequest.newBuilder()
                    .uri(URI.create(URL))
                    .GET()
                    .build()

                val response = client.send(request, HttpResponse.BodyHandlers.ofString())
                val json = JsonParser.parseString(response.body()).asJsonObject
                val products = json.getAsJsonObject("products")

                val prices = mutableMapOf<String, Double>()
                for (id in productIds) {
                    val product = products.getAsJsonObject(id) ?: continue
                    val quickStatus = product.getAsJsonObject("quick_status")
                    prices[id] = quickStatus.get("sellPrice").asDouble
                }

                onComplete(prices)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}