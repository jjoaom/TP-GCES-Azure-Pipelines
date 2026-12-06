package br.puc.gces.taskapi.web

import br.puc.gces.taskapi.repository.TaskRepository
import br.puc.gces.taskapi.testsupport.idOf
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiIntegrationTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var repository: TaskRepository

    @BeforeEach
    fun clearRepository() {
        repository.listAll().forEach { repository.delete(it.id) }
    }

    @Test
    fun `health endpoint reports ok`() {
        mockMvc.perform(get("/health"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("ok"))
    }

    @Test
    fun `list returns an empty array when there are no tasks`() {
        mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk)
            .andExpect(content().json("[]"))
    }

    @Test
    fun `create returns the new task with 201`() {
        mockMvc.perform(
            post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"  estudar GCES  "}"""),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").isNotEmpty)
            .andExpect(jsonPath("$.title").value("estudar GCES"))
            .andExpect(jsonPath("$.completed").value(false))
            .andExpect(jsonPath("$.createdAt").isNotEmpty)
    }

    @Test
    fun `created task appears in the list`() {
        val id = createTask("publicar pipeline")

        mockMvc.perform(get("/tasks"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].id").value(id))
            .andExpect(jsonPath("$[0].title").value("publicar pipeline"))
    }

    @Test
    fun `complete marks the task as completed`() {
        val id = createTask("concluir tarefa")

        mockMvc.perform(post("/tasks/$id/complete"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.completed").value(true))
    }

    @Test
    fun `complete returns 404 for an unknown task`() {
        mockMvc.perform(post("/tasks/missing/complete"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("Task not found"))
    }

    @Test
    fun `create returns 400 for a blank title`() {
        mockMvc.perform(
            post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"   "}"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("Title cannot be empty"))
    }

    @Test
    fun `create returns 400 when the title is missing`() {
        mockMvc.perform(
            post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("Title must be a string"))
    }

    @Test
    fun `create returns 400 for malformed JSON`() {
        mockMvc.perform(
            post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title": }"""),
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("Invalid JSON body"))
    }

    @Test
    fun `unknown route returns 404`() {
        mockMvc.perform(get("/desconhecido"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("Not found"))
    }

    @Test
    fun `unsupported method returns 405`() {
        mockMvc.perform(get("/tasks/abc/complete"))
            .andExpect(status().isMethodNotAllowed)
            .andExpect(jsonPath("$.error").value("Method not allowed"))
    }

    private fun createTask(title: String): String {
        val body = mockMvc.perform(
            post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title":"$title"}"""),
        )
            .andExpect(status().isCreated)
            .andReturn()
            .response
            .contentAsString

        return idOf(body)
    }
}
