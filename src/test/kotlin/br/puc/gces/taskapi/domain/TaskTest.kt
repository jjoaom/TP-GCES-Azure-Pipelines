package br.puc.gces.taskapi.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TaskTest {
    private fun task() = Task(
        id = "task-1",
        title = "estudar",
        createdAt = "2026-01-01T00:00:00Z",
    )

    @Test
    fun `new task starts incomplete`() {
        assertFalse(task().completed)
    }

    @Test
    fun `complete returns a new completed task`() {
        val original = task()

        val completed = original.complete()

        assertNotSame(original, completed)
        assertTrue(completed.completed)
        assertFalse(original.completed)
    }

    @Test
    fun `complete preserves id title and createdAt`() {
        val original = task()

        val completed = original.complete()

        assertEquals(original.id, completed.id)
        assertEquals(original.title, completed.title)
        assertEquals(original.createdAt, completed.createdAt)
    }
}
