package br.puc.gces.taskapi.service

import br.puc.gces.taskapi.domain.Task
import br.puc.gces.taskapi.errors.InvalidTitleException
import br.puc.gces.taskapi.errors.TaskNotFoundException
import br.puc.gces.taskapi.repository.InMemoryTaskRepository
import br.puc.gces.taskapi.repository.TaskRepository
import java.time.Instant
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TaskServiceTest {
    private lateinit var service: TaskService

    @BeforeEach
    fun setUp() {
        service = TaskService(InMemoryTaskRepository())
    }

    @Test
    fun `createTask trims the title and generates id and createdAt`() {
        val task = service.createTask("  estudar  ")

        assertTrue(task.id.isNotBlank())
        assertTrue(task.createdAt.isNotBlank())
        Instant.parse(task.createdAt)
        assertFalse(task.completed)
    }

    @Test
    fun `createTask generates unique ids`() {
        val first = service.createTask("primeira")
        val second = service.createTask("segunda")

        assertNotEquals(first.id, second.id)
    }

    @Test
    fun `createTask rejects an invalid title`() {
        assertThrows(InvalidTitleException::class.java) {
            service.createTask(" ")
        }
    }

    @Test
    fun `listTasks starts empty`() {
        assertTrue(service.listTasks().isEmpty())
    }

    @Test
    fun `listTasks returns created tasks`() {
        val created = service.createTask("listar")

        val tasks = service.listTasks()

        assertTrue(tasks.any { it.id == created.id })
    }

    @Test
    fun `completeTask marks the task as completed`() {
        val task = service.createTask("entregar trabalho")

        val completed = service.completeTask(task.id)

        assertTrue(completed.completed)
        assertTrue(service.listTasks().first { it.id == task.id }.completed)
    }

    @Test
    fun `completeTask can be called twice`() {
        val task = service.createTask("repetir")

        service.completeTask(task.id)
        val completed = service.completeTask(task.id)

        assertTrue(completed.completed)
    }

    @Test
    fun `completeTask throws when the task does not exist`() {
        assertThrows(TaskNotFoundException::class.java) {
            service.completeTask("missing")
        }
    }

    @Test
    fun `completeTask throws when the repository does not update`() {
        val repository = object : TaskRepository by InMemoryTaskRepository() {
            override fun update(task: Task): Boolean = false
        }
        val service = TaskService(repository)
        val task = service.createTask("corrida")

        assertThrows(TaskNotFoundException::class.java) {
            service.completeTask(task.id)
        }
    }
}
