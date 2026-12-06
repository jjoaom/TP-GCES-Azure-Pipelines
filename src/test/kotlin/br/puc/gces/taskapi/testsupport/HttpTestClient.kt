package br.puc.gces.taskapi.testsupport

import com.jayway.jsonpath.JsonPath
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

class HttpTestClient(private val baseUrl: String) {
    private val client = HttpClient.newHttpClient()

    fun get(path: String): HttpResponse<String> =
        client.send(request(path).GET().build(), HttpResponse.BodyHandlers.ofString())

    fun post(path: String, body: String? = null): HttpResponse<String> =
        client.send(
            request(path)
                .POST(body?.let(HttpRequest.BodyPublishers::ofString) ?: HttpRequest.BodyPublishers.noBody())
                .build(),
            HttpResponse.BodyHandlers.ofString(),
        )

    private fun request(path: String): HttpRequest.Builder =
        HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + path))
            .header("Content-Type", "application/json")
}

fun idOf(json: String): String = JsonPath.read(json, "$.id")
