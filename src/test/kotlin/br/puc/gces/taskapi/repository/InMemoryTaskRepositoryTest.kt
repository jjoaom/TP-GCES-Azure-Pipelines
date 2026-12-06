package br.puc.gces.taskapi.repository

import br.puc.gces.taskapi.domain.Task
import java.util.UUID
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class InMemoryTaskRepositoryTest {
    private lateinit var repository: InMemoryTaskRepository

    @BeforeEach
    fun setUp() {
        repository = InMemoryTaskRepository()
    }

    private fun task(title: String = "tarefa") = Task(
        id = UUID.randomUUID().toString(),
        title = title,
        createdAt = "2026-01-01T00:00:00Z",
    )

    @Test
    fun `add stores and returns the task`() {
        val task = task()

        val stored = repository.add(task)

        assertSame(task, stored)
        assertSame(task, repository.get(task.id))
    }

    @Test
    fun `get returns null for an unknown id`() {
        assertNull(repository.get("missing"))
    }

    @Test
    fun `listAll returns stored tasks`() {
        val first = repository.add(task("primeira"))
        val second = repository.add(task("segunda"))

        val tasks = repository.listAll()

        assertEquals(2, tasks.size)
        assertEquals(setOf(first.id, second.id), tasks.map { it.id }.toSet())
    }

    @Test
    fun `listAll returns a copy`() {
        repository.add(task())

        val tasks = repository.listAll().toMutableList()
        tasks.clear()

        assertEquals(1, repository.listAll().size)
    }

    @Test
    fun `update replaces an existing task`() {
        val task = repository.add(task())

        assertTrue(repository.update(task.complete()))
        assertTrue(repository.get(task.id)!!.completed)
    }

    @Test
    fun `update returns false for an unknown task`() {
        assertFalse(repository.update(task()))
    }

    @Test
    fun `delete removes a task`() {
        val task = repository.add(task())

        assertTrue(repository.delete(task.id))
        assertNull(repository.get(task.id))
    }

    @Test
    fun `delete returns false for an unknown task`() {
        assertFalse(repository.delete("missing"))
    }
}
