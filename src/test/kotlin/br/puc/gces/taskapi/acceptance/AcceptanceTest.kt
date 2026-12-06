package br.puc.gces.taskapi.acceptance

import br.puc.gces.taskapi.testsupport.HttpTestClient
import br.puc.gces.taskapi.testsupport.idOf
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("acceptance")
class AcceptanceTest {
    private val baseUrl: String =
        System.getenv("TASK_API_BASE_URL")?.takeIf { it.isNotBlank() } ?: "http://127.0.0.1:8080"

    private val client = HttpTestClient(baseUrl)

    @Test
    fun `the deployed service answers the health check`() {
        val response = client.get("/health")

        assertEquals(200, response.statusCode())
        assertTrue(response.body().contains("\"ok\""), response.body())
    }

    @Test
    fun `the deployed service serves the web interface`() {
        val response = client.get("/")

        assertEquals(200, response.statusCode())
        assertTrue(response.body().contains("Task API"), response.body())
    }

    @Test
    fun `a user can create list and complete a task`() {
        val created = client.post("/tasks", """{"title":"validar entrega"}""")
        assertEquals(201, created.statusCode(), created.body())
        val id = idOf(created.body())

        val listed = client.get("/tasks")
        assertEquals(200, listed.statusCode())
        assertTrue(listed.body().contains(id), listed.body())

        val completed = client.post("/tasks/$id/complete")
        assertEquals(200, completed.statusCode(), completed.body())
        assertTrue(completed.body().contains("\"completed\":true"), completed.body())

        val afterCompletion = client.get("/tasks")
        assertTrue(afterCompletion.body().contains("\"completed\":true"), afterCompletion.body())
    }

    @Test
    fun `the service rejects an empty title`() {
        val response = client.post("/tasks", """{"title":"   "}""")

        assertEquals(400, response.statusCode(), response.body())
        assertTrue(response.body().contains("Title cannot be empty"), response.body())
    }

    @Test
    fun `the service returns not found for an unknown task`() {
        val response = client.post("/tasks/tarefa-inexistente/complete")

        assertEquals(404, response.statusCode(), response.body())
    }
}
